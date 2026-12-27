package com.aistudyloop.ui.today

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.aistudyloop.domain.model.StudyProgress
import com.aistudyloop.ui.common.DayMonth
import com.aistudyloop.ui.common.vietnameseWeekday
import com.aistudyloop.ui.components.*
import com.aistudyloop.ui.review.ReviewMode
import com.aistudyloop.ui.review.ReviewShortcuts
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
    onRoadmap: () -> Unit,
    onProgress: () -> Unit,
    onReview: (ReviewMode) -> Unit,
    onCompleteDay: () -> Unit,
    onNewGoal: () -> Unit,
) {
    val goal = progress.goal ?: return
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        val colors = NotebookTheme.colors
        val type = NotebookTheme.type
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("${today.vietnameseWeekday()}, ${today.format(DayMonth)}", style = type.label, color = colors.inkMuted)
                Text("Hôm nay", style = type.display, color = colors.ink, modifier = Modifier.semantics { heading() })
            }
            StreakStamp(goal.currentStreak(today), animateBump = streakBumped)
        }
        Box(Modifier.clickable(role = Role.Button, onClickLabel = "Xem lộ trình", onClick = onRoadmap)) {
            CourseBanner(progress)
        }
        ReviewShortcuts(onReview)
        when (status) {
            is TodayStatus.Study -> StudyCard(status, busy, onOpenQuiz, onCompleteDay)
            is TodayStatus.BeforeStart -> BeforeStartCard(status)
            TodayStatus.Finished -> {
                TagCard() {
                    Text("Bạn đã hoàn thành lộ trình!", style = NotebookTheme.type.title, color = NotebookTheme.colors.ink)
                    Text("${progress.completedDays} ngày · ${progress.score} điểm", style = NotebookTheme.type.body, color = NotebookTheme.colors.inkMuted)
                }
                InkButton("Ôn lại bài học", onClick = { onReview(ReviewMode.Library) })
                InkTextButton("Tạo mục tiêu mới", onClick = onNewGoal, enabled = !busy)
            }
        }
        Row(
            Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onProgress).heightIn(min = 52.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(NotebookIcons.Star, null, tint = colors.accent, modifier = Modifier.size(19.dp))
            Text("${progress.score} điểm", style = type.bodyStrong, color = colors.ink)
            Spacer(Modifier.weight(1f))
            Text("Xem thống kê", style = type.label, color = colors.accent)
            Icon(NotebookIcons.Arrow, null, tint = colors.accent, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
private fun StudyCard(status: TodayStatus.Study, busy: Boolean, onOpenQuiz: () -> Unit, onCompleteDay: () -> Unit) {
    val colors = NotebookTheme.colors
    val type = NotebookTheme.type
    val stats = status.stats
    val action = when (status.action) {
        TodayAction.StartQuiz -> if (status.day.dayNumber > 1) "Học tiếp · Ngày ${status.day.dayNumber}" else "Làm quiz"
        TodayAction.ContinueQuiz -> "Học tiếp · Ngày ${status.day.dayNumber}"
        TodayAction.CompleteDay -> "Hoàn thành ngày ${status.day.dayNumber}"
    }
    TagCard {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.size(40.dp).background(colors.highlight, RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) {
                Icon(NotebookIcons.Book, null, tint = colors.accent, modifier = Modifier.size(21.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(if (status.studiedToday) "BÀI TIẾP THEO" else "BÀI HÔM NAY", style = type.eyebrow, color = colors.accent)
                Text("Ngày ${status.day.dayNumber}", style = type.bodyStrong, color = colors.ink)
            }
            Text("${stats.answered}/${stats.total} câu", style = type.label, color = colors.inkMuted)
        }
        Text(status.day.topic, style = type.title, color = colors.ink, modifier = Modifier.padding(vertical = 14.dp))
        InkButton(action, onClick = if (status.action == TodayAction.CompleteDay) onCompleteDay else onOpenQuiz,
            enabled = !busy && stats.total > 0)
        status.day.tasks.forEach { task ->
            Row(Modifier.padding(top = 14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.padding(top = 8.dp).size(6.dp).background(colors.accent, RoundedCornerShape(3.dp)))
                Text(task, style = type.body, color = colors.inkMuted)
            }
        }
    }
    status.next?.let { next ->
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(NotebookIcons.Lock, contentDescription = null, tint = colors.inkMuted, modifier = Modifier.size(18.dp))
            Text("Tiếp theo · ${next.topic}", style = type.label, color = colors.inkMuted)
        }
    }
}

@Composable
private fun BeforeStartCard(status: TodayStatus.BeforeStart) {
    val colors = NotebookTheme.colors
    val type = NotebookTheme.type
    TagCard() {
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
