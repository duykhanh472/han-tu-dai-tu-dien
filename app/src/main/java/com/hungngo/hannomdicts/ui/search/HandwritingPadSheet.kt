package com.hungngo.hannomdicts.ui.search

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Undo
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

/**
 * HandwritingPadSheet — Freehand drawing pad with ML Kit Digital Ink recognition.
 *
 * User draws a character on the canvas; recognition runs live and shows
 * top candidates in a chip row above. Tapping a candidate navigates to its detail screen.
 *
 * Note: ML Kit model download (~15MB/20MB) happens automatically on first use.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HandwritingPadSheet(
    onDismiss: () -> Unit,
    onCharacterClick: (codepoint: Int) -> Unit,
    viewModel: HandwritingViewModel = hiltViewModel(),
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    LaunchedEffect(Unit) { viewModel.prepareModel() }

    // Local stroke state for canvas rendering
    val strokes = remember { mutableStateListOf<List<Offset>>() }
    var currentStroke by remember { mutableStateOf<List<Offset>>(emptyList()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            Text("Viết tay để tra chữ", style = MaterialTheme.typography.headlineSmall)

            // Candidate bar
            if (viewModel.candidates.isNotEmpty()) {
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    viewModel.candidates.forEach { candidate ->
                        FilledTonalButton(onClick = {
                            val cp = candidate.codePointAt(0)
                            onCharacterClick(cp)
                        }) {
                            Text(candidate, style = MaterialTheme.typography.headlineMedium)
                        }
                    }
                }
            } else {
                val error = viewModel.modelError
                if (error != null) {
                    Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Text(
                            text = error,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                        TextButton(onClick = { viewModel.prepareModel() }) {
                            Text("Thử lại")
                        }
                    }
                } else {
                    Spacer(Modifier.height(48.dp))
                }
            }

            // Drawing canvas
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceVariant,
                tonalElevation = 2.dp,
            ) {
                val strokeColor = MaterialTheme.colorScheme.onSurface
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragStart = { offset ->
                                    currentStroke = listOf(offset)
                                    viewModel.startStroke(offset.x, offset.y)
                                },
                                onDrag = { change, _ ->
                                    val pos = change.position
                                    currentStroke = currentStroke + pos
                                    viewModel.addPoint(pos.x, pos.y, change.uptimeMillis)
                                },
                                onDragEnd = {
                                    strokes.add(currentStroke)
                                    currentStroke = emptyList()
                                    viewModel.endStroke()
                                    viewModel.recognize()
                                },
                            )
                        },
                ) {
                    // Draw rice grid (米字格) guide lines
                    val w = size.width
                    val h = size.height
                    val gridColor = Color.Gray.copy(alpha = 0.2f)
                    drawLine(gridColor, Offset(w / 2, 0f), Offset(w / 2, h), strokeWidth = 1.dp.toPx())
                    drawLine(gridColor, Offset(0f, h / 2), Offset(w, h / 2), strokeWidth = 1.dp.toPx())
                    drawLine(gridColor, Offset(0f, 0f), Offset(w, h), strokeWidth = 1.dp.toPx())
                    drawLine(gridColor, Offset(w, 0f), Offset(0f, h), strokeWidth = 1.dp.toPx())

                    // Draw committed strokes
                    val paint = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    strokes.forEach { stroke ->
                        if (stroke.size > 1) {
                            val path = Path().apply {
                                moveTo(stroke[0].x, stroke[0].y)
                                stroke.drop(1).forEach { lineTo(it.x, it.y) }
                            }
                            drawPath(path, strokeColor, style = paint)
                        }
                    }

                    // Draw current in-progress stroke
                    if (currentStroke.size > 1) {
                        val path = Path().apply {
                            moveTo(currentStroke[0].x, currentStroke[0].y)
                            currentStroke.drop(1).forEach { lineTo(it.x, it.y) }
                        }
                        drawPath(path, strokeColor.copy(alpha = 0.7f), style = paint)
                    }
                }
            }

            // Control row
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = {
                    if (strokes.isNotEmpty()) {
                        strokes.removeAt(strokes.lastIndex)
                        viewModel.undoStroke()
                        viewModel.recognize()
                    }
                }) {
                    Icon(Icons.Outlined.Undo, contentDescription = "Xóa nét cuối")
                }
                IconButton(onClick = {
                    strokes.clear()
                    currentStroke = emptyList()
                    viewModel.clearStrokes()
                }) {
                    Icon(Icons.Outlined.Delete, contentDescription = "Xóa tất cả")
                }
                Spacer(Modifier.weight(1f))
                OutlinedButton(onClick = {
                    // Toggle language: JA ↔ ZH
                    viewModel.toggleLang()
                }) {
                    Text(viewModel.langLabel)
                }
            }
        }
    }
}
