package com.hungngo.hannomdicts.data.model

/**
 * Domain models — clean, database-agnostic data classes used throughout the app.
 * These are the types returned by repository methods and consumed by ViewModels/UI.
 */

data class CharacterDetail(
    val codepoint: Int,
    val glyph: String,
    val strokeCount: Int,
    val kangxiRadical: Int?,
    val hanViet: String,
    val variants: String?,       // JSON: {"simplified": cp, "traditional": cp, "semantic": [cp…]}
    val jlpt: Int?,              // 1-5 (N5=1, N1=5)
    val hsk: Int?,               // 1-9
    val freqJa: Int?,
    val freqCn: Int?,
    val freqNom: Int?,
    val isInCore: Boolean,
)

data class CharacterSummary(
    val codepoint: Int,
    val glyph: String,
    val hanViet: String,
    val strokeCount: Int,
)

data class Decomposition(
    val codepoint: Int,
    val idsRaw: String,
    val treeJson: String,         // Recursive JSON tree for IDS rendering
    val componentsFlat: String,   // Space-separated codepoints of all constituent components
    val etymologyType: String?,   // "pictographic" | "ideographic" | "pictophonetic" | "compound"
    val meaningPartCp: Int?,      // Semantic component (意符) codepoint
    val soundPartCp: Int?,        // Phonetic component (声符) codepoint
    val confusablesJson: String?, // JSON array of look-alike codepoints
)

data class CharacterMeaning(
    val codepoint: Int,
    val lang: String,             // "han_viet" | "ja" | "zh" | "nom"
    val meaningVi: String,        // Vietnamese definition text
    val readingsJson: String?,    // JSON: {kana: […], onyomi: […], kunyomi: […], pinyin: […]}
    val extraNotes: String?,
)

data class StrokeAnimation(
    val codepoint: Int,
    val scriptStd: String,        // "ja" | "zh_hans" | "zh_hant" | "nom"
    val strokeCount: Int,
    val strokesBlob: ByteArray,   // GZIP-compressed JSON stroke list
)

data class VocabEntry(
    val id: Int,
    val lang: String,
    val headword: String,
    val headwordAlt: String?,     // Simp↔Trad alternative form
    val reading: String,          // Kana / Pinyin / Telex-decoded Nôm
    val compoundHv: String?,      // Sino-Vietnamese compound reading (e.g., "Học hiệu")
    val meaningVi: String,
    val explanationExtra: String?,
    val freqRank: Int,
)

data class FtsResult(
    val entryType: String,        // "character" | "vocab"
    val refId: Int,               // codepoint for character, vocab_id for vocab
    val lang: String,
    val primaryText: String,      // Glyph or headword
    val readingRaw: String,       // Kana/Pinyin
    val readingAscii: String,     // Romaji/Pinyin ASCII
    val meaningAscii: String,     // Accent-stripped Vietnamese (for matching)
    val meaningRaw: String = "",  // Vietnamese with tones (for display)
)

/** Language identifiers used in vocab_entries.lang and char_meanings.lang */
object Lang {
    const val HAN_VIET = "han_viet"
    const val JA = "ja"
    const val ZH = "zh"
    const val NOM = "nom"
}

/** Script identifiers used in stroke_animations.script_std */
object ScriptStd {
    const val JA = "ja"
    const val ZH_HANS = "zh_hans"
    const val ZH_HANT = "zh_hant"
    const val NOM = "nom"
}
