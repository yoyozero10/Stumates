package com.aistudyloop.ui.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.aistudyloop.ui.theme.NotebookTheme

/** Ink text with a highlighter stroke across the lower half of every line, like a marked title. */
@Composable
fun MarkerText(text: String, style: TextStyle, modifier: Modifier = Modifier) {
    val colors = NotebookTheme.colors
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }
    Text(
        text,
        style = style,
        color = colors.ink,
        onTextLayout = { layout = it },
        modifier = modifier.drawBehind {
            val result = layout ?: return@drawBehind
            val pad = 3.dp.toPx()
            for (line in 0 until result.lineCount) {
                val top = result.getLineTop(line)
                val bottom = result.getLineBottom(line)
                val height = bottom - top
                val start = top + height * 0.55f
                val left = result.getLineLeft(line) - pad
                drawRect(colors.highlight, Offset(left, start), Size(result.getLineRight(line) + pad - left, height * 0.33f))
            }
        },
    )
}
