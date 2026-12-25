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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.aistudyloop.ui.theme.NotebookTheme

enum class Tab(val label: String, val icon: ImageVector) {
    Today("Hôm nay", NotebookIcons.Home),
    Roadmap("Lộ trình", NotebookIcons.Path),
    Review("Ôn tập", NotebookIcons.Cards),
    Progress("Tiến độ", NotebookIcons.Chart),
}

private val DockShape = RoundedCornerShape(24.dp)

/** Floating bottom navigation; the selected tab is marked with a pill behind its icon. */
@Composable
fun NotebookDock(selected: Tab, onSelect: (Tab) -> Unit, modifier: Modifier = Modifier) {
    val colors = NotebookTheme.colors
    Row(
        modifier.fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .heightIn(min = 72.dp)
            .background(colors.card, DockShape)
            .border(1.dp, colors.gridLine, DockShape)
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
                Box(Modifier.size(52.dp, 30.dp).background(if (isSelected) colors.highlight else colors.card, CircleShape), contentAlignment = Alignment.Center) {
                    Icon(tab.icon, contentDescription = null, tint = if (isSelected) colors.accent else colors.inkMuted, modifier = Modifier.size(22.dp))
                }
                Text(
                    tab.label,
                    style = NotebookTheme.type.label,
                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                    color = if (isSelected) colors.accent else colors.inkMuted,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
