package com.aistudyloop.ui.study

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aistudyloop.domain.model.StudyProgress
import com.aistudyloop.ui.components.InkButton
import com.aistudyloop.ui.components.MarkerText
import com.aistudyloop.ui.components.NotebookIcons
import com.aistudyloop.ui.components.StreakStamp
import com.aistudyloop.ui.components.TagCard
import com.aistudyloop.ui.components.TickBox
import com.aistudyloop.ui.components.TickState
import com.aistudyloop.ui.components.isLargeFontScale
import com.aistudyloop.ui.theme.NotebookTheme
import java.time.LocalDate

/** Today tab: which day it is, the lesson and one main action (see [todayStatus]). */
@Composable
fun TodayScreen(
    progress: StudyProgress,
    today: LocalDate,
    status: TodayStatus,
    busy: Boolean,
    streakBumped: Boolean,
    onOpenQuiz: () -> Unit,
    onCompleteDay: () -> Unit,
    onNewGoal: () -> Unit,
) {
    val goal = progress.goal ?: return
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        val headline = when (status) {
            is TodayStatus.Study -> "Ngày ${status.day.dayNumber}"
            is TodayStatus.DoneForToday -> status.doneDay?.let { "Xong ngày ${it.dayNumber}" } ?: "Hôm nay đã học xong"
            TodayStatus.Finished -> "Xong lộ trình"
        }
        val header: @Composable (Modifier) -> Unit = { modifier ->
            Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                val dateLine = "${today.vietnameseWeekday()} ${today.format(DayMonth)} · ${goal.aim}"
                Text(
                    dateLine,
                    style = NotebookTheme.type.label,
                    color = NotebookTheme.colors.inkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.semantics { contentDescription = dateLine },
                )
                MarkerText(headline, NotebookTheme.type.display, Modifier.semantics { heading() })
                Text("trong ${progress.days.size} ngày · ${progress.score} điểm", style = NotebookTheme.type.label, color = NotebookTheme.colors.inkMuted)
            }
        }
        val stamp = goal.currentStreak(today)
        if (isLargeFontScale()) {
            header(Modifier)
            StreakStamp(stamp, animateBump = streakBumped)
        } else Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            header(Modifier.weight(1f))
            StreakStamp(stamp, animateBump = streakBumped)
        }
        when (status) {
            is TodayStatus.Study -> StudyCard(status, busy, onOpenQuiz, onCompleteDay)
            is TodayStatus.DoneForToday -> DoneForTodayCard(status)
            TodayStatus.Finished -> {
                TagCard(tape = true) {
                    Text("Bạn đã hoàn thành lộ trình!", style = NotebookTheme.type.title, color = NotebookTheme.colors.ink)
                    Text("${progress.completedDays} ngày · ${progress.score} điểm", style = NotebookTheme.type.body, color = NotebookTheme.colors.inkMuted)
                }
                InkButton("Tạo mục tiêu mới", onClick = onNewGoal, enabled = !busy)
            }
        }
        val insight = remember(progress, today) { todayInsight(progress, today) }
        insight?.let { InsightCard(it) }
    }
}

@Composable
private fun InsightCard(insight: TodayInsight) {
    val colors = NotebookTheme.colors
    val type = NotebookTheme.type
    val accent = when (insight.tone) {
        InsightTone.Positive -> colors.greenPen
        InsightTone.Attention -> colors.redPen
        InsightTone.Neutral -> colors.inkMuted
    }
    TagCard(borderColor = colors.outline, contentPadding = 14.dp) {
        Text(insight.label, style = type.eyebrow, color = accent)
        Text(insight.detail, style = type.body, color = colors.ink, modifier = Modifier.padding(top = 4.dp))
    }
}

@Composable
private fun StudyCard(status: TodayStatus.Study, busy: Boolean, onOpenQuiz: () -> Unit, onCompleteDay: () -> Unit) {
    val colors = NotebookTheme.colors
    val type = NotebookTheme.type
    val stats = status.stats
    TagCard(tape = true) {
        Text("BÀI HÔM NAY", style = type.eyebrow, color = colors.inkMuted)
        Text(status.day.topic, style = type.title, color = colors.ink, modifier = Modifier.padding(top = 6.dp, bottom = 12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            status.day.tasks.forEach { task ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("–", style = type.bodyStrong, color = colors.ink)
                    Text(task, style = type.body, color = colors.ink)
                }
            }
            Row(Modifier.padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                TickBox(if (stats.total > 0 && stats.answered == stats.total) TickState.Checked else TickState.Empty)
                Text("Quiz · ${stats.answered}/${stats.total} câu", style = type.bodyStrong, color = colors.ink)
            }
        }
    }
    when (status.action) {
        TodayAction.StartQuiz -> InkButton("Làm quiz", onClick = onOpenQuiz, enabled = !busy && stats.total > 0)
        TodayAction.ContinueQuiz -> InkButton("Tiếp tục quiz", onClick = onOpenQuiz, enabled = !busy)
        TodayAction.CompleteDay -> InkButton("Hoàn thành ngày ${status.day.dayNumber}", onClick = onCompleteDay, enabled = !busy)
    }
    status.next?.let { next ->
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(NotebookIcons.Lock, contentDescription = null, tint = colors.inkMuted, modifier = Modifier.size(18.dp))
            val opens = status.nextOpensOn?.let { " · mở ${it.format(DayMonth)}" }.orEmpty()
            Text("Tiếp theo · ${next.topic}$opens", style = type.label, color = colors.inkMuted)
        }
    }
}

@Composable
private fun DoneForTodayCard(status: TodayStatus.DoneForToday) {
    val colors = NotebookTheme.colors
    val type = NotebookTheme.type
    TagCard(tape = true) {
        Text("HÔM NAY ĐÃ HỌC XONG", style = type.eyebrow, color = colors.greenPen)
        Row(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
            Icon(NotebookIcons.Lock, contentDescription = null, tint = colors.ink, modifier = Modifier.size(20.dp))
            Text(
                "Ngày ${status.next.dayNumber} · ${status.next.topic} mở vào ${status.opensOn.vietnameseWeekday()}, ${status.opensOn.format(DayMonth)}",
                style = type.bodyStrong,
                color = colors.ink,
            )
        }
    }
}
