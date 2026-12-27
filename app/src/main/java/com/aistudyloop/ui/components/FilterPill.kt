package com.aistudyloop.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.aistudyloop.ui.theme.NotebookTheme

/** One choice in a row of filters; [selected] is announced to TalkBack. */
@Composable
fun FilterPill(label: String, selected: Boolean, onClick: () -> Unit) {
    val colors = NotebookTheme.colors
    val shape = RoundedCornerShape(14.dp)
    Box(
        Modifier.heightIn(min = 48.dp)
            .clip(shape)
            .background(if (selected) colors.accent else colors.paper)
            .border(1.dp, if (selected) colors.accent else colors.outline, shape)
            .clickable(role = Role.Tab, onClick = onClick)
            .semantics { this.selected = selected }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, style = NotebookTheme.type.label, color = if (selected) colors.onAccent else colors.ink)
    }
}
