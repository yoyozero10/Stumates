package com.aistudyloop.ui.study

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.aistudyloop.domain.model.RoadmapDay
import com.aistudyloop.domain.model.StudyProgress
import java.time.LocalDate

/** Goal title with streak, score and completed days. */
@Composable
fun GoalSummary(progress: StudyProgress, today: LocalDate) {
    val goal = progress.goal ?: return
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(goal.aim, style = MaterialTheme.typography.titleLarge)
        Text("${goal.currentStreak(today)} ngày liên tục • ${progress.score} điểm", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("${progress.completedDays}/${progress.days.size} ngày hoàn thành", color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Topic and tasks of the day being studied. */
@Composable
fun LessonHeader(day: RoadmapDay) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("Ngày ${day.dayNumber}: ${day.topic}", style = MaterialTheme.typography.titleLarge)
        Text(day.summary, style = MaterialTheme.typography.bodyLarge)
    }
}

/** One roadmap line; the mark is text, so it does not rely on color. */
@Composable
fun RoadmapDayRow(day: RoadmapDay) {
    Text("${if (day.isCompleted) "✓" else "○"} Ngày ${day.dayNumber}: ${day.topic}")
}
