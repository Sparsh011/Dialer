package com.sparsh.dialer.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.compositeOver

/** The same soft header on home and in calls. Scroll changes only the draw pass. */
@Composable
fun Modifier.dialerBackground(
    headerFraction: Float = 0.36f,
    collapse: () -> Float = { 0f },
): Modifier {
    val scheme = MaterialTheme.colorScheme
    val dark = LocalExtra.current.isDark
    val paper = scheme.background
    val peach = if (dark) Color(0xFF6B3E48) else Color(0xFFFFDFC6)
    val petal = scheme.primary.copy(alpha = if (dark) 0.20f else 0.11f).compositeOver(scheme.primaryContainer)
    val lilac = if (dark) Color(0xFF423771) else Color(0xFFDCD6FF)
    return drawWithCache {
        val height = size.height * headerFraction
        val band = Size(size.width, height)
        val colors = Brush.horizontalGradient(listOf(peach, petal, lilac))
        val fade = Brush.verticalGradient(listOf(paper.copy(alpha = 0f), paper), endY = height)
        onDrawBehind {
            drawRect(paper)
            val progress = collapse().coerceIn(0f, 1f)
            if (progress < 1f) translate(top = -height * progress) {
                drawRect(colors, size = band)
                // Overdraw the fractional bottom pixel of the colour band to avoid a visible seam.
                drawRect(fade, size = Size(size.width, height + 1f))
            }
        }
    }
}
