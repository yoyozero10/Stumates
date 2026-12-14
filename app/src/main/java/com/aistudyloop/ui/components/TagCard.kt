package com.aistudyloop.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aistudyloop.ui.theme.NotebookTheme

/** Uneven corners of a hand-cut notebook label. */
val TagShape = RoundedCornerShape(topStart = 6.dp, topEnd = 18.dp, bottomEnd = 6.dp, bottomStart = 18.dp)

/** Notebook label: white card with an ink border and, optionally, a strip of tape on top (decorative). */
@Composable
fun TagCard(
    modifier: Modifier = Modifier,
    tape: Boolean = false,
    borderColor: Color = NotebookTheme.colors.ink,
    contentPadding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = NotebookTheme.colors
    Box(modifier) {
        Column(
            Modifier.fillMaxWidth()
                .background(colors.card, TagShape)
                .border(1.5.dp, borderColor, TagShape)
                .padding(start = contentPadding, end = contentPadding, top = if (tape) contentPadding + 4.dp else contentPadding, bottom = contentPadding),
            content = content,
        )
        if (tape) Box(
            Modifier.align(Alignment.TopCenter)
                .offset(y = (-9).dp)
                .size(64.dp, 18.dp)
                .rotate(-3f)
                .background(colors.marker.copy(alpha = 0.75f))
                .clearAndSetSemantics { },
        )
    }
}
