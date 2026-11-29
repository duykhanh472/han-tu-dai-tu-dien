package com.hungngo.hannomdicts.ui.detail

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb

/**
 * Renders a CJK glyph with the FontEngine typeface.
 *
 * Uses Canvas.drawText with font-metric-based vertical centering. StaticLayout with
 * setIncludePad(false) clipped CJK glyphs in small component/vocabulary chips; here the
 * glyph is drawn on the full canvas so no part of it is cut off.
 */
@Composable
fun CjkGlyphText(
    glyph: String,
    typeface: Typeface,
    modifier: Modifier = Modifier,
) {
    val glyphColor = MaterialTheme.colorScheme.onSurface.toArgb()
    Canvas(modifier = modifier) {
        drawIntoCanvas { canvas ->
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                this.typeface = typeface
                textSize = size.minDimension * 0.72f
                color = glyphColor
                textAlign = Paint.Align.CENTER
            }
            val metrics = paint.fontMetrics
            val baseline = size.height / 2f - (metrics.ascent + metrics.descent) / 2f
            canvas.nativeCanvas.drawText(glyph, size.width / 2f, baseline, paint)
        }
    }
}
