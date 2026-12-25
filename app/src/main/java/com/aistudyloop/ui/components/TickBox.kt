package com.aistudyloop.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.aistudyloop.ui.theme.NotebookTheme

enum class TickState { Empty, Checked, CheckedGreen, Letter }

private val BoxShape = RoundedCornerShape(11.dp)

/** Notebook check box. Decorative: the row it sits in carries the readable label. */
@Composable
fun TickBox(state: TickState, letter: Char? = null, color: Color = NotebookTheme.colors.ink, modifier: Modifier = Modifier) {
    val colors = NotebookTheme.colors
    val line = if (state == TickState.CheckedGreen) colors.greenPen else color
    val fill = when (state) {
        TickState.Checked -> color
        TickState.CheckedGreen -> colors.greenPen
        else -> Color.Transparent
    }
    Box(modifier.size(34.dp).clip(BoxShape).background(fill).border(1.5.dp, line, BoxShape), contentAlignment = Alignment.Center) {
        when (state) {
            TickState.Checked, TickState.CheckedGreen ->
                Icon(NotebookIcons.Check, contentDescription = null, tint = colors.paper, modifier = Modifier.size(14.dp))
            TickState.Letter -> letter?.let { Text(it.toString(), style = NotebookTheme.type.label, color = color) }
            TickState.Empty -> Unit
        }
    }
}
