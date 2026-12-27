package com.aistudyloop.ui.roadmap

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.aistudyloop.ui.common.DayMonth
import com.aistudyloop.ui.common.DayNode
import com.aistudyloop.ui.components.NotebookIcons
import com.aistudyloop.ui.theme.NotebookTheme

/** Timeline with a connector between consecutive lessons. */
@Composable
fun DayPathItem(node: DayNode, isLast: Boolean, onClick: (() -> Unit)?) {
    val colors = NotebookTheme.colors
    val type = NotebookTheme.type
    val day = node.day
    val current = node is DayNode.Current
    val tint = when (node) {
        is DayNode.Done -> colors.greenPen
        is DayNode.Current -> colors.accent
        is DayNode.Upcoming -> colors.inkMuted
    }
    val state = when (node) {
        is DayNode.Done -> "Đúng ${node.stats.correct}/${node.stats.total} câu"
        is DayNode.Current -> node.opensOn?.let { "Mở ${it.format(DayMonth)}" }
            ?: "Đang học · ${node.stats.answered}/${node.stats.total} câu"
        is DayNode.Upcoming -> "Sau khi xong ngày ${day.dayNumber - 1}"
    }
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp)
            .drawBehind {
                if (!isLast) {
                    val x = 20.dp.toPx()
                    drawLine(colors.outline, Offset(x, 32.dp.toPx()), Offset(x, size.height + 30.dp.toPx()), 2.dp.toPx())
                }
            }
            .padding(top = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            Modifier.padding(top = 12.dp).size(40.dp)
                .background(if (current) colors.accent else colors.card, CircleShape)
                .border(1.dp, if (current) colors.accent else colors.outline, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            when (node) {
                is DayNode.Current -> Text("${day.dayNumber}", style = type.bodyStrong, color = colors.onAccent)
                is DayNode.Done -> Icon(NotebookIcons.Check, null, tint = tint, modifier = Modifier.size(20.dp))
                is DayNode.Upcoming -> Icon(NotebookIcons.Lock, null, tint = tint, modifier = Modifier.size(17.dp))
            }
        }
        val shape = RoundedCornerShape(18.dp)
        Column(
            Modifier.weight(1f).clip(shape)
                .background(if (current) colors.highlight else colors.card)
                .then(if (onClick == null) Modifier else Modifier.clickable(
                    onClickLabel = "Xem chi tiết ngày ${day.dayNumber}", role = Role.Button, onClick = onClick,
                ))
                .semantics(mergeDescendants = true) {}
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Text("NGÀY ${day.dayNumber}", style = type.eyebrow, color = tint)
            Text(day.topic, style = type.bodyStrong, color = colors.ink)
            Text(state, style = type.label, color = tint)
        }
    }
}
