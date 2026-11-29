package com.hungngo.hannomdicts.ui.detail.components

import android.graphics.Typeface
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.hungngo.hannomdicts.core.font.FontEngine
import com.hungngo.hannomdicts.data.model.CharacterMeaning
import com.hungngo.hannomdicts.data.model.Lang
import com.hungngo.hannomdicts.data.model.VocabEntry
import com.hungngo.hannomdicts.ui.detail.CjkGlyphText

/**
 * LanguageContextTabs — 4-tab panel: Hán-Việt | Tiếng Nhật | Tiếng Trung | Chữ Nôm
 *
 * Default selected tab is determined by the user's priorityLang setting.
 */
@Composable
fun LanguageContextTabs(
    meanings: List<CharacterMeaning>,
    vocabJa: List<VocabEntry>,
    vocabZh: List<VocabEntry>,
    vocabNom: List<VocabEntry>,
    priorityLang: String,
    showOnKun: Boolean,
    fontEngine: FontEngine,
    onCharacterClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tabs = listOf("Hán-Việt", "Tiếng Nhật", "Tiếng Trung", "Chữ Nôm")
    val defaultTab = when (priorityLang) {
        Lang.JA -> 1
        Lang.ZH -> 2
        Lang.NOM -> 3
        else -> 0
    }
    var selectedTab by remember { mutableIntStateOf(defaultTab) }

    // Each tab renders its own script: Japanese vocabulary must use the Japanese
    // font even when the priority language (and the detail header) is Chinese.
    val jaTypeface = fontEngine.typefaceFor(Lang.JA)
    val zhTypeface = fontEngine.typefaceFor(Lang.ZH)
    val nomTypeface = fontEngine.typefaceFor(Lang.NOM)

    Column(modifier) {
        ScrollableTabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { i, title ->
                Tab(
                    selected = selectedTab == i,
                    onClick = { selectedTab = i },
                    text = { Text(title) },
                )
            }
        }

        when (selectedTab) {
            0 -> HanVietTab(
                meanings.filter { it.lang == Lang.HAN_VIET },
                modifier = Modifier.fillMaxWidth().padding(16.dp),
            )
            1 -> JapaneseTab(
                meanings.filter { it.lang == Lang.JA },
                vocab = vocabJa,
                showOnKun = showOnKun,
                typeface = jaTypeface,
                onCharacterClick = onCharacterClick,
                modifier = Modifier.fillMaxWidth().padding(16.dp),
            )
            2 -> ChineseTab(
                meanings.filter { it.lang == Lang.ZH },
                vocab = vocabZh,
                typeface = zhTypeface,
                onCharacterClick = onCharacterClick,
                modifier = Modifier.fillMaxWidth().padding(16.dp),
            )
            3 -> NomTab(
                meanings.filter { it.lang == Lang.NOM },
                vocab = vocabNom,
                typeface = nomTypeface,
                onCharacterClick = onCharacterClick,
                modifier = Modifier.fillMaxWidth().padding(16.dp),
            )
        }
    }
}

@Composable
private fun HanVietTab(meanings: List<CharacterMeaning>, modifier: Modifier = Modifier) {
    Column(modifier) {
        if (meanings.isEmpty()) {
            Text("Chưa có dữ liệu Hán-Việt.", style = MaterialTheme.typography.bodyMedium)
            return
        }
        meanings.forEach { m ->
            Text(m.meaningVi, style = MaterialTheme.typography.bodyLarge)
            m.extraNotes?.let { notes ->
                Spacer(Modifier.height(4.dp))
                Text(notes, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun JapaneseTab(
    meanings: List<CharacterMeaning>,
    vocab: List<VocabEntry>,
    showOnKun: Boolean,
    typeface: Typeface,
    onCharacterClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        // On/Kun readings (collapsed by default)
        meanings.firstOrNull()?.let { m ->
            m.readingsJson?.let { rj ->
                // Parse and show readings if showOnKun is enabled
                if (showOnKun) {
                    Text("Âm đọc", style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary)
                    Text(rj, style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(8.dp))
                }
            }
            Text(m.meaningVi, style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(8.dp))
        }

        // Vocabulary examples
        if (vocab.isNotEmpty()) {
            Divider()
            Spacer(Modifier.height(8.dp))
            Text("Từ vựng", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(4.dp))
            vocab.take(15).forEach { entry ->
                VocabCard(entry, typeface, onCharacterClick)
                Spacer(Modifier.height(6.dp))
            }
        }
    }
}

@Composable
private fun ChineseTab(
    meanings: List<CharacterMeaning>,
    vocab: List<VocabEntry>,
    typeface: Typeface,
    onCharacterClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        meanings.firstOrNull()?.let { m ->
            m.readingsJson?.let { rj ->
                Text("Pinyin", style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary)
                Text(rj, style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(8.dp))
            }
            Text(m.meaningVi, style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(8.dp))
        }
        if (vocab.isNotEmpty()) {
            Divider()
            Spacer(Modifier.height(8.dp))
            Text("Từ vựng", style = MaterialTheme.typography.titleSmall)
            vocab.take(15).forEach { entry ->
                VocabCard(entry, typeface, onCharacterClick)
                Spacer(Modifier.height(6.dp))
            }
        }
    }
}

@Composable
private fun NomTab(
    meanings: List<CharacterMeaning>,
    vocab: List<VocabEntry>,
    typeface: Typeface,
    onCharacterClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        if (meanings.isEmpty() && vocab.isEmpty()) {
            Text("Chữ này không có dữ liệu Nôm.", style = MaterialTheme.typography.bodyMedium)
            return
        }
        meanings.firstOrNull()?.let { m ->
            Text(m.meaningVi, style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(8.dp))
        }
        if (vocab.isNotEmpty()) {
            Divider()
            Spacer(Modifier.height(8.dp))
            Text("Từ Nôm", style = MaterialTheme.typography.titleSmall)
            vocab.take(15).forEach { entry ->
                VocabCard(entry, typeface, onCharacterClick)
                Spacer(Modifier.height(6.dp))
            }
        }
    }
}

/**
 * Vocabulary card — displays headword with glyph, reading, Hán-Việt compound, and meaning.
 * Each glyph in the headword is tappable, triggering recursive navigation.
 */
@Composable
private fun VocabCard(
    entry: VocabEntry,
    typeface: Typeface,
    onCharacterClick: (Int) -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(10.dp)) {
            // Headword + reading
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                // Each character in headword is tappable
                Row {
                    var i = 0
                    val headword = entry.headword
                    while (i < headword.length) {
                        val cp = headword.codePointAt(i)
                        val glyph = String(Character.toChars(cp))
                        CjkGlyphText(
                            glyph = glyph,
                            typeface = typeface,
                            modifier = androidx.compose.ui.Modifier
                                .padding(end = 2.dp)
                                .height(32.dp)
                                .width(32.dp)
                                .clickable { onCharacterClick(cp) },
                        )
                        i += Character.charCount(cp)
                    }
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = entry.reading,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            // Hán-Việt compound reading
            entry.compoundHv?.let { hv ->
                Text(
                    text = hv,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }

            // Vietnamese meaning
            Text(
                text = entry.meaningVi.take(120),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}
