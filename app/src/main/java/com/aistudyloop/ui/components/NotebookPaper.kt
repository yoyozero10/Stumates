package com.aistudyloop.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.aistudyloop.ui.theme.NotebookTheme

private const val LARGE_FONT_SCALE = 1.3f

/** Paper background with a 12dp square grid; the grid fades at large font scales so text stays readable. */
@Composable
fun Modifier.notebookGrid(): Modifier {
    val colors = NotebookTheme.colors
    val alpha = if (LocalDensity.current.fontScale >= LARGE_FONT_SCALE) 0.5f else 1f
    return drawWithCache {
        val step = 12.dp.toPx()
        val grid = Path().apply {
            var x = 0f
            while (x <= size.width) { moveTo(x, 0f); lineTo(x, size.height); x += step }
            var y = 0f
            while (y <= size.height) { moveTo(0f, y); lineTo(size.width, y); y += step }
        }
        val stroke = Stroke(width = 1.dp.toPx())
        onDrawBehind {
            drawRect(colors.paper)
            drawPath(grid, colors.gridLine.copy(alpha = alpha), style = stroke)
        }
    }
}

@Composable
fun NotebookPaper(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) =
    Box(modifier.notebookGrid(), content = content)

/** True when the user picked a large system font; layouts then stack instead of sitting side by side. */
@Composable
fun isLargeFontScale(): Boolean = LocalDensity.current.fontScale >= LARGE_FONT_SCALE

