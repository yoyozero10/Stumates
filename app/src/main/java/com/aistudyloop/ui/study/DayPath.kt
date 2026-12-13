package com.aistudyloop.ui.study

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.aistudyloop.ui.components.NotebookIcons
import com.aistudyloop.ui.components.TagCard
import com.aistudyloop.ui.theme.NotebookTheme
import java.time.format.DateTimeFormatter

internal val DayMonth: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM")

private val NodeSlot = 56.dp
private val NodeTop = 16.dp
private val SideInset = 20.dp
private const val DAYS_PER_WEEK = 7

/**
 * One stop of the roadmap path. Stops alternate left and right; each draws the pencil curve down to
 * the next stop, which works because every stop keeps its node at the same offset from its top.
 */
@Composable
fun DayPathItem(node: DayNode, index: Int, isLast: Boolean, onClick: (() -> Unit)?) {
    val colors = NotebookTheme.colors
    val type = NotebookTheme.type
    val onLeft = index % 2 == 0
    val day = node.day
    Column(
        Modifier.fillMaxWidth()
            .drawBehind {
                if (isLast) return@drawBehind
                val inset = (SideInset + NodeSlot / 2).toPx()
                val startX = if (onLeft) inset else size.width - inset
                val endX = if (onLeft) size.width - inset else inset
                val startY = (NodeTop + NodeSlot / 2).toPx()
                val endY = size.height + startY
                val curve = Path().apply {
                    moveTo(startX, startY)
                    cubicTo(startX, startY + (endY - startY) * 0.6f, endX, startY + (endY - startY) * 0.4f, endX, endY)
                }
                drawPath(curve, colors.outline, style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round))
            }
            .then(if (onClick != null) Modifier.clickable(onClickLabel = "Xem chi tiết ngày ${day.dayNumber}", role = Role.Button, onClick = onClick) else Modifier)
            .semantics(mergeDescendants = true) {}
            .padding(start = SideInset, end = SideInset, top = NodeTop, bottom = 12.dp),
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp, if (onLeft) Alignment.Start else Alignment.End),
            verticalAlignment = Alignment.Top,
        ) {
            if (onLeft) NodeMark(node)
            Column(
                Modifier.weight(1f, fill = false).widthIn(max = 220.dp).padding(top = 4.dp),
                horizontalAlignment = if (onLeft) Alignment.Start else Alignment.End,
            ) { NodeLabel(node, if (onLeft) TextAlign.Start else TextAlign.End) }
            if (!onLeft) NodeMark(node)
        }
        if (day.dayNumber % DAYS_PER_WEEK == 0 && !isLast) Row(
            Modifier.fillMaxWidth().padding(top = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(NotebookIcons.Star, contentDescription = null, tint = colors.ink, modifier = Modifier.size(20.dp))
            Text("Hết tuần ${day.dayNumber / DAYS_PER_WEEK}", style = type.eyebrow, color = colors.ink)
        }
    }
}

@Composable
private fun NodeMark(node: DayNode) {
    val colors = NotebookTheme.colors
    Box(Modifier.size(NodeSlot), contentAlignment = Alignment.Center) {
        when (node) {
            is DayNode.Done -> Box(Modifier.size(44.dp).background(colors.greenPen, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                Icon(NotebookIcons.Check, contentDescription = null, tint = colors.paper, modifier = Modifier.size(22.dp))
            }
            is DayNode.Current -> Box(Modifier.size(NodeSlot).background(colors.marker, CircleShape).border(2.dp, colors.onMarker, CircleShape), contentAlignment = Alignment.Center) {
                Text("${node.day.dayNumber}", style = NotebookTheme.type.title, color = colors.onMarker)
            }
            is DayNode.Upcoming -> Box(Modifier.size(44.dp).background(colors.card, RoundedCornerShape(12.dp)).border(1.5.dp, colors.outline, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                Icon(NotebookIcons.Lock, contentDescription = null, tint = colors.inkMuted, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun NodeLabel(node: DayNode, align: TextAlign) {
    val colors = NotebookTheme.colors
    val type = NotebookTheme.type
    val n = node.day.dayNumber
    when (node) {
        is DayNode.Done -> {
            Text("NGÀY $n · ĐÃ XONG", style = type.eyebrow, color = colors.greenPen, textAlign = align)
            Text(node.day.topic, style = type.bodyStrong, color = colors.ink, textAlign = align)
            Text("Đúng ${node.stats.correct}/${node.stats.total} câu", style = type.label, color = colors.inkMuted, textAlign = align)
        }
        is DayNode.Current -> TagCard(Modifier.heightIn(min = 48.dp), contentPadding = 12.dp) {
            Text("NGÀY $n", style = type.eyebrow, color = colors.inkMuted)
            Text(node.day.topic, style = type.bodyStrong, color = colors.ink)
            val state = node.opensOn?.let { "Mở ${it.format(DayMonth)}" } ?: "Đang học · ${node.stats.answered}/${node.stats.total}"
            Text(state, style = type.label, color = colors.inkMuted)
        }
        is DayNode.Upcoming -> {
            Text("NGÀY $n", style = type.eyebrow, color = colors.inkMuted, textAlign = align)
            Text(node.day.topic, style = type.body, color = colors.inkMuted, textAlign = align)
            Text(node.opensOn?.let { "Mở ${it.format(DayMonth)}" } ?: "Sau ngày ${n - 1}", style = type.label, color = colors.inkMuted, textAlign = align)
        }
    }
}

