package com.hungngo.hannomdicts.ui.detail.components

import android.graphics.Matrix
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.outlined.SkipPrevious
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.AndroidPath
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.core.graphics.PathParser
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.hungngo.hannomdicts.data.model.StrokeAnimation
import kotlinx.coroutines.delay
import org.json.JSONArray
import java.io.ByteArrayInputStream
import java.util.zip.GZIPInputStream
import kotlin.math.sqrt

/**
 * StrokeAnimatorCanvas — Proportional stroke order animation using Compose PathMeasure.
 *
 * Animation formula:
 *   durationMs = (220 + pathLength * 0.45) / speedMultiplier
 * followed by a 160ms inter-stroke pause.
 *
 * Visual layers:
 *  1. Dashed Rice-Grid (米字格) background
 *  2. Faint gray ghost silhouette (all strokes)
 *  3. Completed strokes (colored or gray)
 *  4. Currently animating stroke (clipped by PathMeasure)
 */
@Composable
fun StrokeAnimatorCanvas(
    strokeAnimation: StrokeAnimation?,
    radicalColoring: Boolean,
    speedMultiplier: Float,
    modifier: Modifier = Modifier,
) {
    if (strokeAnimation == null) {
        Box(
            modifier
                .aspectRatio(1f)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            Text("Không có dữ liệu nét", style = MaterialTheme.typography.bodySmall)
        }
        return
    }

    // Decompress and parse strokes
    val parsedStrokes = remember(strokeAnimation.codepoint, strokeAnimation.scriptStd) {
        parseStrokes(strokeAnimation.strokesBlob)
    }

    if (parsedStrokes.isEmpty()) {
        Box(
            modifier
                .aspectRatio(1f)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            Text("Không có dữ liệu nét", style = MaterialTheme.typography.bodySmall)
        }
        return
    }

    var currentStrokeIndex by remember { mutableIntStateOf(0) }
    var isPlaying by remember { mutableStateOf(false) }
    var loop by remember { mutableStateOf(false) }
    var animProgress by remember { mutableFloatStateOf(0f) }

    // Stroke colors: a rotating palette for radical coloring
    val strokeColors = remember {
        listOf(
            Color(0xFF4E5B31), Color(0xFF7B4F28), Color(0xFF3B6279),
            Color(0xFF7D4B7E), Color(0xFF2E6B4C), Color(0xFF8B4513),
        )
    }

    // Auto-play animation (re-runs when the user steps or toggles looping)
    LaunchedEffect(isPlaying, currentStrokeIndex, loop) {
        if (!isPlaying) return@LaunchedEffect
        if (currentStrokeIndex >= parsedStrokes.size) {
            isPlaying = false
            return@LaunchedEffect
        }
        val stroke = parsedStrokes[currentStrokeIndex]
        val pathLength = stroke.approxLength()
        val elapsedMs = ((500 + pathLength * 1.2f) / speedMultiplier).toInt().coerceAtLeast(200)
        val started = System.currentTimeMillis()
        animProgress = 0f
        while (isPlaying && currentStrokeIndex < parsedStrokes.size) {
            val elapsed = System.currentTimeMillis() - started
            if (elapsed >= elapsedMs) break
            animProgress = (elapsed.toFloat() / elapsedMs).coerceIn(0f, 1f)
            delay(16)
        }
        animProgress = 1f
        delay(180) // brief pause between strokes

        if (currentStrokeIndex < parsedStrokes.size - 1) {
            currentStrokeIndex++
        } else if (loop) {
            // Brief pause, then write the character again from the first stroke.
            delay(400)
            if (!isPlaying) return@LaunchedEffect
            currentStrokeIndex = 0
            animProgress = 0f
        } else {
            isPlaying = false
        }
    }

    Column(modifier) {
        // Canvas
        val surfaceColor = MaterialTheme.colorScheme.surfaceVariant
        val outlineColor = MaterialTheme.colorScheme.outline
        val onSurface = MaterialTheme.colorScheme.onSurface

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .background(surfaceColor),
        ) {
            val scale = size.width / 1000f

            // 1. Rice Grid
            val gridColor = outlineColor.copy(alpha = 0.15f)
            val w = size.width
            val h = size.height
            drawLine(gridColor, Offset(w / 2, 0f), Offset(w / 2, h))
            drawLine(gridColor, Offset(0f, h / 2), Offset(w, h / 2))
            drawLine(gridColor, Offset(0f, 0f), Offset(w, h))
            drawLine(gridColor, Offset(w, 0f), Offset(0f, h))

            // 2. Ghost silhouette (all strokes faint)
            val ghostPaint = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            parsedStrokes.forEach { stroke ->
                val path = stroke.toComposePath(scale)
                drawPath(path, onSurface.copy(alpha = 0.15f), style = ghostPaint)
            }

            // 3. Completed strokes (fully drawn)
            val strokePaint = Stroke(width = 3.5f.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            for (i in 0 until currentStrokeIndex) {
                val stroke = parsedStrokes[i]
                val path = stroke.toComposePath(scale)
                val color = if (radicalColoring) strokeColors[i % strokeColors.size] else onSurface
                drawPath(path, color, style = strokePaint)
            }

            // 4. Currently animating stroke (clip by PathMeasure progress)
            if (currentStrokeIndex < parsedStrokes.size && isPlaying) {
                val stroke = parsedStrokes[currentStrokeIndex]
                val measure = android.graphics.PathMeasure(stroke.toAndroidPath(scale), false)
                val length = measure.length
                val drawn = (animProgress * length).coerceAtMost(length)
                val partial = android.graphics.Path()
                measure.getSegment(0f, drawn, partial, true)
                val color = if (radicalColoring) strokeColors[currentStrokeIndex % strokeColors.size] else onSurface
                drawPath(AndroidPath(partial), color, style = strokePaint)

                // Pen tip follows the brush so the motion reads as writing, not reveal.
                if (drawn > 0f) {
                    val pos = FloatArray(2)
                    measure.getPosTan(drawn, pos, null)
                    drawCircle(color = color, radius = 3.dp.toPx(), center = Offset(pos[0], pos[1]))
                }
            } else if (currentStrokeIndex < parsedStrokes.size && !isPlaying) {
                // Show current stroke hint (ghost at current position)
                val stroke = parsedStrokes[currentStrokeIndex]
                val path = stroke.toComposePath(scale)
                drawPath(path, onSurface.copy(alpha = 0.5f), style = strokePaint)
            }
        }

        // Controls
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = {
                if (currentStrokeIndex > 0) {
                    isPlaying = false
                    currentStrokeIndex--
                    animProgress = 0f
                }
            }) {
                Icon(Icons.Outlined.SkipPrevious, contentDescription = "Nét trước")
            }
            IconButton(onClick = {
                if (!isPlaying) {
                    if (currentStrokeIndex >= parsedStrokes.size) currentStrokeIndex = 0
                    isPlaying = true
                } else {
                    isPlaying = false
                }
            }) {
                Icon(
                    if (isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                    contentDescription = if (isPlaying) "Dừng" else "Phát",
                )
            }
            IconButton(onClick = {
                if (currentStrokeIndex < parsedStrokes.size - 1) {
                    isPlaying = false
                    currentStrokeIndex++
                    animProgress = 0f
                }
            }) {
                Icon(Icons.Outlined.SkipNext, contentDescription = "Nét sau")
            }
            IconButton(onClick = { loop = !loop }) {
                Icon(
                    Icons.Outlined.Repeat,
                    contentDescription = if (loop) "Tắt lặp lại" else "Lặp lại",
                    tint = if (loop) MaterialTheme.colorScheme.primary
                           else MaterialTheme.colorScheme.onSurface,
                )
            }

            Text(
                "${currentStrokeIndex}/${parsedStrokes.size}",
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(horizontal = 8.dp),
            )
        }
    }
}

// =============================================================================
// Stroke data parsing
// =============================================================================

/**
 * Parsed stroke: list of (x, y) control points in 0..1000 coordinate space.
 * The 'medians' field from MMaH/AnimCJK gives the visual centerline.
 */
data class ParsedStroke(
    /** Normalized SVG path data (0..1000 viewport) from KanjiVG/AnimCJK. */
    val pathData: String? = null,
    /** Visual centerline from Make Me a Hanzi / make-me-a-chunom, when available. */
    val points: List<Pair<Float, Float>> = emptyList(),
)

/** Scaled native path — needed because Compose's PathMeasure cannot segment AndroidPath. */
fun ParsedStroke.toAndroidPath(scale: Float): android.graphics.Path {
    val d = pathData
    if (!d.isNullOrBlank()) {
        val nativePath = PathParser.createPathFromPathData(d)
        nativePath.transform(Matrix().apply { setScale(scale, scale) })
        return nativePath
    }
    val path = android.graphics.Path()
    if (points.isEmpty()) return path
    path.moveTo(points[0].first * scale, points[0].second * scale)
    points.drop(1).forEach { (x, y) -> path.lineTo(x * scale, y * scale) }
    return path
}

fun ParsedStroke.toComposePath(scale: Float): Path = AndroidPath(toAndroidPath(scale))

/** Approximate path length in the 0..1000 coordinate space (used for animation timing). */
fun ParsedStroke.approxLength(): Float {
    val d = pathData
    if (!d.isNullOrBlank()) {
        return runCatching {
            android.graphics.PathMeasure(PathParser.createPathFromPathData(d), false).length
        }.getOrDefault(0f)
    }
    if (points.size < 2) return 0f
    var len = 0f
    for (i in 1 until points.size) {
        val dx = points[i].first - points[i - 1].first
        val dy = points[i].second - points[i - 1].second
        len += sqrt(dx * dx + dy * dy)
    }
    return len
}

/** Decompresses the GZIP blob from stroke_animations and parses the JSON stroke list. */
fun parseStrokes(blob: ByteArray): List<ParsedStroke> {
    return runCatching {
        val json = GZIPInputStream(ByteArrayInputStream(blob)).bufferedReader().readText()
        val arr = JSONArray(json)
        (0 until arr.length()).map { i ->
            val strokeObj = arr.getJSONObject(i)
            // KanjiVG/AnimCJK store normalized SVG path data in `d`; Make Me a Hanzi
            // stores a visual centerline in `median`. Prefer the centerline when present.
            val medianArr = strokeObj.optJSONArray("median")
            val points: List<Pair<Float, Float>> = if (medianArr != null) {
                (0 until medianArr.length()).map { j ->
                    val pt = medianArr.getJSONArray(j)
                    Pair(pt.getDouble(0).toFloat(), pt.getDouble(1).toFloat())
                }
            } else {
                val startArr = strokeObj.optJSONArray("start")
                if (startArr != null && startArr.length() >= 2) {
                    listOf(Pair(startArr.getDouble(0).toFloat(), startArr.getDouble(1).toFloat()))
                } else emptyList()
            }
            val pathData = strokeObj.optString("d").takeIf { it.isNotBlank() }
            ParsedStroke(pathData = if (medianArr != null) null else pathData, points = points)
        }
    }.getOrDefault(emptyList())
}
