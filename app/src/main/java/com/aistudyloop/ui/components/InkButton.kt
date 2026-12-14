package com.aistudyloop.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.aistudyloop.ui.theme.NotebookTheme

private val InkShape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp, bottomEnd = 14.dp, bottomStart = 4.dp)
private val ArrowShape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomEnd = 12.dp, bottomStart = 3.dp)

/** The one main action of a screen: full-width ink button with a highlighter arrow tab. */
@Composable
fun InkButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, showArrow: Boolean = true) {
    val colors = NotebookTheme.colors
    val surface = if (enabled) Modifier.background(colors.ink) else Modifier.border(1.5.dp, colors.inkMuted, InkShape)
    Row(
        modifier.fillMaxWidth()
            .heightIn(min = 54.dp)
            .clip(InkShape)
            .then(surface)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(start = 18.dp, end = if (showArrow && enabled) 7.dp else 18.dp, top = 7.dp, bottom = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(text, Modifier.weight(1f), style = NotebookTheme.type.button, color = if (enabled) colors.onInk else colors.inkMuted)
        if (showArrow && enabled) Box(Modifier.size(40.dp).background(colors.marker, ArrowShape), contentAlignment = Alignment.Center) {
            Icon(NotebookIcons.Arrow, contentDescription = null, tint = colors.onMarker, modifier = Modifier.size(20.dp))
        }
    }
}

/** Secondary action: ink text underlined with a highlighter stroke. */
@Composable
fun InkTextButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val colors = NotebookTheme.colors
    Box(
        modifier.heightIn(min = 48.dp)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 4.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text,
            style = NotebookTheme.type.bodyStrong,
            color = if (enabled) colors.ink else colors.inkMuted,
            modifier = Modifier.drawBehind {
                if (enabled) drawRect(colors.highlight, Offset(0f, size.height - 4.dp.toPx()), Size(size.width, 3.dp.toPx()))
            },
        )
    }
}
