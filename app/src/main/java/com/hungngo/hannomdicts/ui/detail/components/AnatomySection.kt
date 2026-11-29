package com.hungngo.hannomdicts.ui.detail.components

import android.graphics.Typeface
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import com.hungngo.hannomdicts.core.font.FontEngine
import com.hungngo.hannomdicts.data.model.Decomposition
import com.hungngo.hannomdicts.ui.detail.CjkGlyphText
import org.json.JSONObject

/**
 * AnatomySection — IDS decomposition tree, phono-semantic breakdown, and mnemonic editor.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AnatomySection(
    decomposition: Decomposition,
    userNote: String,
    onComponentClick: (codepoint: Int) -> Unit,
    onNoteSave: (String) -> Unit,
    fontEngine: FontEngine,
    typeface: Typeface,
    modifier: Modifier = Modifier,
) {
    var editingNote by remember { mutableStateOf(false) }
    var noteText by remember(userNote) { mutableStateOf(userNote) }

    Column(modifier) {
        // IDS raw string
        Text("Cấu tạo chữ", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(4.dp))
        Text(
            text = decomposition.idsRaw,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(8.dp))

        // Component chips
        val componentCps = decomposition.componentsFlat
            .split(" ")
            .mapNotNull { it.toLongOrNull()?.toInt() }
            .distinct()

        if (componentCps.isNotEmpty()) {
            FlowRow(modifier = Modifier.fillMaxWidth()) {
                componentCps.forEach { cp ->
                    val glyph = String(Character.toChars(cp))
                    Card(
                        modifier = Modifier
                            .padding(4.dp)
                            .clickable { onComponentClick(cp) },
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                        ),
                    ) {
                        CjkGlyphText(
                            glyph = glyph,
                            typeface = typeface,
                            modifier = Modifier
                                .size(48.dp)
                                .padding(4.dp),
                        )
                    }
                }
            }
        }

        // Etymology
        decomposition.etymologyType?.let { etype ->
            Spacer(Modifier.height(8.dp))
            val etypeLabel = when (etype) {
                "pictographic" -> "Chữ tượng hình (Tượng hình)"
                "ideographic" -> "Chữ chỉ sự (Chỉ sự)"
                "pictophonetic" -> "Chữ hình thanh (Hài thanh)"
                "compound" -> "Chữ hội ý (Hội ý)"
                else -> etype
            }
            Text(etypeLabel, style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary)
        }

        // Phono-semantic breakdown
        if (decomposition.meaningPartCp != null || decomposition.soundPartCp != null) {
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                decomposition.meaningPartCp?.let { cp ->
                    Text("Ý phù: ", style = MaterialTheme.typography.bodySmall)
                    CjkGlyphText(
                        glyph = String(Character.toChars(cp)),
                        typeface = typeface,
                        modifier = Modifier.size(36.dp).clickable { onComponentClick(cp) },
                    )
                    Spacer(Modifier.width(16.dp))
                }
                decomposition.soundPartCp?.let { cp ->
                    Text("Thanh phù: ", style = MaterialTheme.typography.bodySmall)
                    CjkGlyphText(
                        glyph = String(Character.toChars(cp)),
                        typeface = typeface,
                        modifier = Modifier.size(36.dp).clickable { onComponentClick(cp) },
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Personal mnemonic note
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Ghi chú cách nhớ", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.weight(1f))
            TextButton(onClick = { editingNote = !editingNote }) {
                Icon(Icons.Outlined.Edit, null, Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(if (editingNote) "Lưu" else "Chỉnh sửa")
            }
        }

        if (editingNote) {
            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Ghi chú cách nhớ chữ này…", fontStyle = FontStyle.Italic) },
                minLines = 3,
            )
            TextButton(
                onClick = {
                    onNoteSave(noteText)
                    editingNote = false
                },
                modifier = Modifier.align(Alignment.End),
            ) {
                Text("Lưu ghi chú")
            }
        } else if (noteText.isNotBlank()) {
            Text(
                text = noteText,
                style = MaterialTheme.typography.bodyMedium,
                fontStyle = FontStyle.Italic,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
