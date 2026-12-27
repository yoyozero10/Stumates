package com.aistudyloop.ui.progress

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudyloop.domain.model.StudyProgress
import com.aistudyloop.ui.common.DayNode
import com.aistudyloop.ui.common.FullDate
import com.aistudyloop.ui.common.dayNodes
import com.aistudyloop.ui.components.InkTextButton
import com.aistudyloop.ui.components.TagCard
import com.aistudyloop.ui.components.isLargeFontScale
import com.aistudyloop.ui.theme.NotebookTheme
import java.time.LocalDate
import kotlin.math.roundToInt

private const val GRID_COLUMNS = 7
private val ShadeAlphas = listOf(0.15f, 0.4f, 0.7f, 1f)

/** Progress tab: a grid of plan days shaded by correct answers, key numbers and the reminder switch. */
@Composable
fun ProgressScreen(progress: StudyProgress, today: LocalDate, reminderMessage: String?, onEnableReminders: () -> Unit) {
    val goal = progress.goal ?: return
    val colors = NotebookTheme.colors
    val type = NotebookTheme.type
    val nodes = remember(progress, today) { dayNodes(progress, today) }
    val mistakeGroups = remember(progress) { progress.mistakesByDay() }
    val mistakeCount = remember(progress) { progress.mistakeCount }
    var showMistakes by rememberSaveable { mutableStateOf(false) }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Text("Tiến độ", style = type.title.copy(fontSize = 30.sp, lineHeight = 36.sp), color = colors.ink, modifier = Modifier.semantics { heading() })
        val accuracy = progress.accuracy?.let { "${(it * 100).roundToInt()}%" } ?: "—"
        val tiles = listOf(
            Triple("${goal.currentStreak(today)}", "ngày liên tục", colors.redPen),
            Triple("${progress.score}", "điểm", colors.accent),
            Triple(accuracy, "trả lời đúng", colors.greenPen),
            Triple("${progress.completedDays}/${progress.days.size}", "ngày đã xong", colors.ink),
        )
        if (isLargeFontScale()) tiles.forEach { (value, label, color) -> StatTile(value, label, color, Modifier.fillMaxWidth()) }
        else tiles.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { (value, label, color) -> StatTile(value, label, color, Modifier.weight(1f)) }
            }
        }
        TagCard {
            Text("Kết quả từng bài", style = type.bodyStrong, color = colors.ink, modifier = Modifier.padding(bottom = 8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("${progress.days.size} NGÀY", style = type.eyebrow, color = colors.inkMuted, modifier = Modifier.weight(1f))
                Text(goal.aim, style = type.label, color = colors.inkMuted, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.End, modifier = Modifier.weight(2f))
            }
            Column(Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                nodes.chunked(GRID_COLUMNS).forEach { week ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        week.forEach { GridCell(it, Modifier.weight(1f)) }
                        repeat(GRID_COLUMNS - week.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
            Legend(Modifier.padding(top = 12.dp))
        }
        progress.expectedFinishDate(today)?.let {
            Text("Dự kiến xong ${it.format(FullDate)} nếu học 1 bài mỗi ngày", style = type.label, color = colors.inkMuted)
        }
        if (mistakeCount > 0) {
            TagCard(borderColor = colors.redPen.copy(alpha = 0.35f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Sổ câu sai", style = type.bodyStrong, color = colors.ink)
                        Text(
                            "$mistakeCount câu đã làm sai trên ${mistakeGroups.size} ngày.",
                            style = type.label,
                            color = colors.inkMuted,
                        )
                    }
                    InkTextButton("Xem lại", onClick = { showMistakes = true })
                }
            }
        } else if (progress.accuracy != null) {
            TagCard(borderColor = colors.outline) {
                Text("Sổ câu sai", style = type.bodyStrong, color = colors.ink)
                Text(
                    "Chưa có câu sai nào — phong độ rất tốt!",
                    style = type.label,
                    color = colors.greenPen,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
        TagCard(borderColor = colors.outline) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Nhắc học lúc 20:00", style = type.bodyStrong, color = colors.ink)
                    Text("Thông báo mỗi tối nếu hôm đó chưa học.", style = type.label, color = colors.inkMuted)
                }
                InkTextButton("Bật", onClick = onEnableReminders)
            }
            reminderMessage?.let {
                Text(it, style = type.label, color = colors.inkMuted, modifier = Modifier.padding(top = 6.dp).semantics { liveRegion = LiveRegionMode.Polite })
            }
        }
    }
    if (showMistakes && mistakeGroups.isNotEmpty()) {
        MistakeReviewSheet(groups = mistakeGroups, onDismiss = { showMistakes = false })
    }
}

@Composable
private fun GridCell(node: DayNode, modifier: Modifier) {
    val colors = NotebookTheme.colors
    val shape = RoundedCornerShape(6.dp)
    val n = node.day.dayNumber
    val (fill, border, borderWidth) = when (node) {
        is DayNode.Done -> Triple(colors.greenPen.copy(alpha = ShadeAlphas[shadeLevel(node.stats)]), Color.Transparent, 0.dp)
        is DayNode.Current -> Triple(Color.Transparent, colors.ink, 2.dp)
        is DayNode.Upcoming -> Triple(Color.Transparent, colors.outline, 1.5.dp)
    }
    val description = when (node) {
        is DayNode.Done -> "Ngày $n, đúng ${node.stats.correct}/${node.stats.total} câu"
        is DayNode.Current -> "Ngày $n, đang học, đã trả lời ${node.stats.answered}/${node.stats.total} câu"
        is DayNode.Upcoming -> "Ngày $n, chưa học"
    }
    Box(
        modifier.aspectRatio(1f).clip(shape).background(fill).borderIf(borderWidth, border, shape).clearAndSetSemantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        when {
            node is DayNode.Done && shadeLevel(node.stats) == 0 -> Box(Modifier.size(5.dp).background(colors.redPen, CircleShape))
            node is DayNode.Current -> Text("${node.stats.answered}/${node.stats.total}", style = NotebookTheme.type.label.copy(fontSize = 9.sp, lineHeight = 10.sp), color = colors.ink)
        }
    }
}

private fun Modifier.borderIf(width: Dp, color: Color, shape: RoundedCornerShape) = if (width > 0.dp) border(width, color, shape) else this

@Composable
private fun Legend(modifier: Modifier) {
    val colors = NotebookTheme.colors
    Row(
        modifier.clearAndSetSemantics { contentDescription = "Ô càng đậm, càng nhiều câu đúng" },
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("Ít", style = NotebookTheme.type.label, color = colors.inkMuted)
        ShadeAlphas.forEach { Box(Modifier.size(12.dp).background(colors.greenPen.copy(alpha = it), RoundedCornerShape(3.dp))) }
        Text("Nhiều câu đúng", style = NotebookTheme.type.label, color = colors.inkMuted)
    }
}

@Composable
private fun StatTile(value: String, label: String, valueColor: Color, modifier: Modifier) {
    TagCard(modifier, borderColor = NotebookTheme.colors.outline, contentPadding = 14.dp) {
        Text(value, style = NotebookTheme.type.title.copy(fontSize = 26.sp, lineHeight = 30.sp), color = valueColor)
        Text(label, style = NotebookTheme.type.label, color = NotebookTheme.colors.inkMuted)
    }
}
