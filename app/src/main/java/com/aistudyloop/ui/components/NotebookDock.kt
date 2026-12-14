package com.aistudyloop.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.aistudyloop.ui.theme.NotebookTheme

enum class Tab(val label: String, val icon: ImageVector) {
    Today("Hôm nay", NotebookIcons.Home),
    Roadmap("Lộ trình", NotebookIcons.Path),
    Progress("Tiến độ", NotebookIcons.Chart),
}

private val DockShape = RoundedCornerShape(22.dp)

/** Floating bottom navigation; the selected tab is marked with a highlighter blob behind its icon. */
@Composable
fun NotebookDock(selected: Tab, onSelect: (Tab) -> Unit, modifier: Modifier = Modifier) {
    val colors = NotebookTheme.colors
    Row(
        modifier.fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .heightIn(min = 64.dp)
            .background(colors.card, DockShape)
            .border(1.5.dp, colors.ink, DockShape)
            .selectableGroup(),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Tab.entries.forEach { tab ->
            val isSelected = tab == selected
            Column(
                Modifier.weight(1f)
                    .heightIn(min = 56.dp)
                    .selectable(selected = isSelected, role = Role.Tab, onClick = { onSelect(tab) })
                    .padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Box(Modifier.size(52.dp, 30.dp).drawBehind { if (isSelected) drawPath(markerBlob(size.width, size.height), colors.marker) }, contentAlignment = Alignment.Center) {
                    Icon(tab.icon, contentDescription = null, tint = if (isSelected) colors.onMarker else colors.inkMuted, modifier = Modifier.size(22.dp))
                }
                Text(
                    tab.label,
                    style = NotebookTheme.type.label,
                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                    color = if (isSelected) colors.ink else colors.inkMuted,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

/** Uneven highlighter dab, wider than tall. */
private fun markerBlob(w: Float, h: Float) = Path().apply {
    moveTo(0.18f * w, 0.08f * h)
    cubicTo(0.45f * w, -0.02f * h, 0.8f * w, 0f, 0.93f * w, 0.16f * h)
    cubicTo(1.02f * w, 0.36f * h, 1f * w, 0.76f * h, 0.9f * w, 0.9f * h)
    cubicTo(0.7f * w, 1.03f * h, 0.3f * w, 1f * h, 0.1f * w, 0.88f * h)
    cubicTo(-0.02f * w, 0.72f * h, 0f, 0.26f * h, 0.18f * w, 0.08f * h)
    close()
}
