package com.hungngo.hannomdicts.data.repository

import com.hungngo.hannomdicts.core.unicode.UnicodeUtils.buildFtsQuery
import com.hungngo.hannomdicts.core.unicode.UnicodeUtils.stripVietnameseDiacritics
import com.hungngo.hannomdicts.data.db.RareDatabaseProvider
import com.hungngo.hannomdicts.data.db.dict.DictDatabase
import com.hungngo.hannomdicts.data.model.CharacterDetail
import com.hungngo.hannomdicts.data.model.CharacterMeaning
import com.hungngo.hannomdicts.data.model.CharacterSummary
import com.hungngo.hannomdicts.data.model.Decomposition
import com.hungngo.hannomdicts.data.model.FtsResult
import com.hungngo.hannomdicts.data.model.StrokeAnimation
import com.hungngo.hannomdicts.data.model.VocabEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

/**
 * DictionaryRepository — Unified query interface over core + optional rare pack databases.
 *
 * All queries run on Dispatchers.IO. Rare DB is transparently used as a fallback
 * when the core DB returns null — callers never need to know which DB answered.
 */
@Singleton
class DictionaryRepository @Inject constructor(
    @Named("core") private val coreDb: DictDatabase,
    @Named("core_driver") private val coreDriver: app.cash.sqldelight.db.SqlDriver,
    private val rareDbProvider: RareDatabaseProvider,
) {

    companion object {
        /** Codepoints backed by Japanese kanji data (KanjiVG strokes or JA meanings). */
        private const val JAPANESE_CODEPOINT_SQL = """
            ref_id IN (
                SELECT DISTINCT codepoint FROM stroke_animations WHERE script_std = 'ja'
                UNION
                SELECT DISTINCT codepoint FROM char_meanings WHERE lang = 'ja'
            )
        """
    }

    // =========================================================================
    // Character lookup
    // =========================================================================

    suspend fun getCharacter(codepoint: Int): CharacterDetail? = withContext(Dispatchers.IO) {
        val cp = codepoint.toLong()
        val core = coreDb.dictDatabaseQueries.getCharByCodepoint(cp).executeAsOneOrNull()
        val row = core ?: rareDbProvider.get()
            ?.dictDatabaseQueries
            ?.getCharByCodepoint(cp)
            ?.executeAsOneOrNull()
        row?.toCharacterDetail()
    }

    suspend fun getDecomposition(codepoint: Int): Decomposition? = withContext(Dispatchers.IO) {
        val cp = codepoint.toLong()
        val db = dbFor(cp)
        db?.dictDatabaseQueries?.getDecomposition(cp)?.executeAsOneOrNull()?.toDecomposition()
    }

    suspend fun getMeanings(codepoint: Int): List<CharacterMeaning> = withContext(Dispatchers.IO) {
        val cp = codepoint.toLong()
        val db = dbFor(cp)
        db?.dictDatabaseQueries?.getMeanings(cp)?.executeAsList()?.map { it.toMeaning() }
            ?: emptyList()
    }

    suspend fun getStrokeAnimation(codepoint: Int, scriptStd: String): StrokeAnimation? =
        withContext(Dispatchers.IO) {
            val cp = codepoint.toLong()
            val db = dbFor(cp)
            db?.dictDatabaseQueries?.getStrokeAnimation(cp, scriptStd)?.executeAsOneOrNull()
                ?.toStrokeAnimation()
                ?: db?.dictDatabaseQueries?.getStrokeAnimationAny(cp)?.executeAsOneOrNull()
                    ?.toStrokeAnimation()
        }

    suspend fun getVocabForCharacter(
        codepoint: Int,
        lang: String,
        limit: Long = 20,
    ): List<VocabEntry> = withContext(Dispatchers.IO) {
        val cp = codepoint.toLong()
        val db = dbFor(cp)
        db?.dictDatabaseQueries?.getVocabForCharacter(cp, lang, limit)?.executeAsList()
            ?.map { it.toVocabEntry() }
            ?: emptyList()
    }

    // =========================================================================
    // FTS5 Search — queries both DBs and merges results using native SQLite driver
    // =========================================================================

    suspend fun search(
        query: String,
        limit: Long = 50,
        japaneseOnly: Boolean = false,
    ): List<FtsResult> = withContext(Dispatchers.IO) {
            if (query.isBlank()) return@withContext emptyList()

            val stripped = stripVietnameseDiacritics(query)
            // A query written with tones asks for an exact reading; a toneless query
            // asks for all possible matches.
            val hasTones = stripped != query.lowercase()
            val ftsQuery = buildFtsQuery(if (hasTones) query else stripped)
            if (ftsQuery.isBlank()) return@withContext emptyList()

            val coreResults = runCatching {
                queryFts(coreDriver, ftsQuery, limit, japaneseOnly)
            }.getOrDefault(emptyList())

            val rareDriver = rareDbProvider.getDriver()
            val rareResults = if (rareDriver != null) {
                runCatching {
                    queryFts(rareDriver, ftsQuery, limit / 2, japaneseOnly)
                }.getOrDefault(emptyList())
            } else {
                emptyList()
            }

            (coreResults + rareResults)
                .distinctBy { it.refId }
                .sortedWith { a, b ->
                    val byRelevance = relevanceOf(a, query, stripped, hasTones)
                        .compareTo(relevanceOf(b, query, stripped, hasTones))
                    if (byRelevance != 0) byRelevance else a.refId.compareTo(b.refId)
                }
                .take(limit.toInt())
        }

    /** 0 = exact, 1 = same reading without tone, 2 = prefix, 3 = loose meaning match. */
    private fun relevanceOf(
        result: FtsResult,
        query: String,
        stripped: String,
        hasTones: Boolean,
    ): Int {
        val readings = result.readingRaw.split(',').map { it.trim() }
        val asciiReadings = readings.map { stripVietnameseDiacritics(it) }
        if (hasTones) {
            if (readings.any { it.equals(query, ignoreCase = true) }) return 0
            if (asciiReadings.any { it == stripped }) return 1
        } else if (asciiReadings.any { it == stripped }) {
            return 0
        }
        if (stripVietnameseDiacritics(result.primaryText) == stripped) return 0
        if (asciiReadings.any { it.startsWith(stripped) }) return 2
        if (stripVietnameseDiacritics(result.meaningRaw).contains(stripped)) return 3
        return 4
    }

    private fun queryFts(
        driver: app.cash.sqldelight.db.SqlDriver,
        ftsQuery: String,
        limit: Long,
        japaneseOnly: Boolean,
    ): List<FtsResult> {
        // "Exists in Japanese" = has KanjiVG stroke data or a Japanese meaning.
        // Computed from existing tables so imported dictionaries need no migration.
        val japaneseFilter = if (japaneseOnly) " AND $JAPANESE_CODEPOINT_SQL" else ""
        val sql = """
            SELECT entry_type, ref_id, lang, primary_text, reading_raw, reading_ascii, meaning_ascii, meaning_raw
            FROM fts_search
            WHERE fts_search MATCH ? AND entry_type = 'char'$japaneseFilter
            ORDER BY rank
            LIMIT ?
        """.trimIndent()
        return driver.executeQuery(
            identifier = null,
            sql = sql,
            mapper = { cursor ->
                val list = mutableListOf<FtsResult>()
                while (cursor.next().value) {
                    list.add(
                        FtsResult(
                            entryType = cursor.getString(0)!!,
                            refId = cursor.getLong(1)!!.toInt(),
                            lang = cursor.getString(2) ?: "",
                            primaryText = cursor.getString(3)!!,
                            readingRaw = cursor.getString(4) ?: "",
                            readingAscii = cursor.getString(5) ?: "",
                            meaningAscii = cursor.getString(6) ?: "",
                            meaningRaw = cursor.getString(7) ?: "",
                        )
                    )
                }
                app.cash.sqldelight.db.QueryResult.Value(list)
            },
            parameters = 2,
            binders = {
                bindString(0, ftsQuery)
                bindLong(1, limit)
            }
        ).value
    }

    // =========================================================================
    // Component intersection filter
    // =========================================================================

    suspend fun filterByComponents(
        componentCodepoints: List<Long>,
        limit: Long = 100,
        japaneseOnly: Boolean = false,
    ): List<Int> = withContext(Dispatchers.IO) {
        if (componentCodepoints.isEmpty()) return@withContext emptyList()
        val count = componentCodepoints.size.toLong()
        val coreHits = if (japaneseOnly) {
            coreDb.dictDatabaseQueries
                .filterByComponentsJapanese(componentCodepoints, count, limit)
                .executeAsList()
                .map { it.toInt() }
        } else {
            coreDb.dictDatabaseQueries
                .filterByComponents(componentCodepoints, count, limit)
                .executeAsList()
                .map { it.toInt() }
        }
        val rareQueries = rareDbProvider.get()?.dictDatabaseQueries
        val rareHits = if (rareQueries == null) {
            emptyList()
        } else if (japaneseOnly) {
            rareQueries.filterByComponentsJapanese(componentCodepoints, count, limit)
                .executeAsList().map { it.toInt() }
        } else {
            rareQueries.filterByComponents(componentCodepoints, count, limit)
                .executeAsList().map { it.toInt() }
        }
        (coreHits + rareHits).distinct().take(limit.toInt())
    }

    /** Keeps only codepoints that exist in Japanese — used to filter handwriting candidates. */
    suspend fun filterToJapanese(codepoints: List<Int>): Set<Int> = withContext(Dispatchers.IO) {
        if (codepoints.isEmpty()) return@withContext emptySet()
        val placeholders = codepoints.joinToString(",") { "?" }
        val sql = """
            SELECT DISTINCT codepoint FROM characters
            WHERE codepoint IN ($placeholders)
              AND codepoint IN (
                  SELECT DISTINCT codepoint FROM stroke_animations WHERE script_std = 'ja'
                  UNION
                  SELECT DISTINCT codepoint FROM char_meanings WHERE lang = 'ja'
              )
        """.trimIndent()
        val parameters = codepoints.size

        fun query(driver: app.cash.sqldelight.db.SqlDriver): Set<Int> = runCatching {
            driver.executeQuery(
                identifier = null,
                sql = sql,
                mapper = { cursor ->
                    val hits = mutableSetOf<Int>()
                    while (cursor.next().value) hits.add(cursor.getLong(0)!!.toInt())
                    app.cash.sqldelight.db.QueryResult.Value(hits)
                },
                parameters = parameters,
                binders = {
                    codepoints.forEachIndexed { index, cp -> bindLong(index, cp.toLong()) }
                },
            ).value
        }.getOrDefault(emptySet())

        query(coreDriver) + (rareDbProvider.getDriver()?.let(::query) ?: emptySet())
    }

    // =========================================================================
    // Helpers
    // =========================================================================

    /** Returns whichever DB contains this codepoint (checks core first, then rare). */
    private suspend fun dbFor(cp: Long): DictDatabase? {
        val inCore = coreDb.dictDatabaseQueries.getCharByCodepoint(cp).executeAsOneOrNull()
        return if (inCore != null) coreDb else rareDbProvider.get()
    }
}

// =============================================================================
// Row → Domain model mappers
// =============================================================================

private fun com.hungngo.hannomdicts.data.db.dict.Characters.toCharacterDetail() =
    CharacterDetail(
        codepoint = codepoint.toInt(),
        glyph = glyph,
        strokeCount = stroke_count.toInt(),
        kangxiRadical = kangxi_radical?.toInt(),
        hanViet = han_viet,
        variants = variants_json,
        jlpt = jlpt?.toInt(),
        hsk = hsk?.toInt(),
        freqJa = freq_ja?.toInt(),
        freqCn = freq_cn?.toInt(),
        freqNom = freq_nom?.toInt(),
        isInCore = is_in_core != 0L,
    )

private fun com.hungngo.hannomdicts.data.db.dict.Char_decomposition.toDecomposition() =
    Decomposition(
        codepoint = codepoint.toInt(),
        idsRaw = ids_raw,
        treeJson = tree_json,
        componentsFlat = components_flat,
        etymologyType = etymology_type,
        meaningPartCp = meaning_part_cp?.toInt(),
        soundPartCp = sound_part_cp?.toInt(),
        confusablesJson = confusables_json,
    )

private fun com.hungngo.hannomdicts.data.db.dict.Char_meanings.toMeaning() =
    CharacterMeaning(
        codepoint = codepoint.toInt(),
        lang = lang,
        meaningVi = meaning_vi,
        readingsJson = readings_json,
        extraNotes = extra_notes,
    )

private fun com.hungngo.hannomdicts.data.db.dict.Stroke_animations.toStrokeAnimation() =
    StrokeAnimation(
        codepoint = codepoint.toInt(),
        scriptStd = script_std,
        strokeCount = stroke_count.toInt(),
        strokesBlob = strokes_blob,
    )

private fun com.hungngo.hannomdicts.data.db.dict.Vocab_entries.toVocabEntry() =
    VocabEntry(
        id = id.toInt(),
        lang = lang,
        headword = headword,
        headwordAlt = headword_alt,
        reading = reading,
        compoundHv = compound_hv,
        meaningVi = meaning_vi,
        explanationExtra = explanation_extra,
        freqRank = freq_rank.toInt(),
    )


