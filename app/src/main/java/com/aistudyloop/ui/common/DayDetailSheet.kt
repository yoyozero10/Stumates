package com.aistudyloop.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.aistudyloop.domain.model.Quiz
import com.aistudyloop.domain.model.RoadmapDay
import com.aistudyloop.domain.model.mistakes
import com.aistudyloop.domain.model.stats
import com.aistudyloop.ui.components.FilterPill
import com.aistudyloop.ui.theme.NotebookTheme

/** Which quizzes of one day the sheet lists. */
enum class DayQuizFilter { All, MistakesOnly }

fun filterDayQuizzes(quizzes: List<Quiz>, filter: DayQuizFilter): List<Quiz> = when (filter) {
    DayQuizFilter.All -> quizzes
    DayQuizFilter.MistakesOnly -> quizzes.mistakes()
}

/** Review of one day: tasks, then each answered question with the learner's choice and the explanation. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DayDetailSheet(day: RoadmapDay, quizzes: List<Quiz>, onDismiss: () -> Unit) {
    val colors = NotebookTheme.colors
    val type = NotebookTheme.type
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.card,
        contentColor = colors.ink,
        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
    ) {
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("NGÀY ${day.dayNumber}", style = type.eyebrow, color = colors.inkMuted)
            Text(day.topic, style = type.title, color = colors.ink, modifier = Modifier.semantics { heading() })
            day.tasks.forEach { task ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("–", style = type.bodyStrong, color = colors.ink)
                    Text(task, style = type.body, color = colors.ink)
                }
            }
            val stats = remember(quizzes) { quizzes.stats() }
            var filter by rememberSaveable(day.dayNumber) { mutableStateOf(DayQuizFilter.All) }
            val visibleQuizzes = remember(quizzes, filter) { filterDayQuizzes(quizzes, filter) }
            Text("Đúng ${stats.correct}/${stats.total} câu", style = type.bodyStrong, color = colors.ink, modifier = Modifier.padding(top = 8.dp))
            if (stats.mistakes > 0) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterPill("Tất cả (${quizzes.size})", selected = filter == DayQuizFilter.All) { filter = DayQuizFilter.All }
                    FilterPill("Câu sai (${stats.mistakes})", selected = filter == DayQuizFilter.MistakesOnly) { filter = DayQuizFilter.MistakesOnly }
                }
            }
            visibleQuizzes.forEach { quiz ->
                val number = quizzes.indexOfFirst { it.id == quiz.id } + 1
                Column(Modifier.padding(top = 4.dp).semantics(mergeDescendants = true) {}, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Câu $number. ${quiz.question}", style = type.bodyStrong, color = colors.ink)
                    val choice = quiz.userAnswer
                    if (choice == null) {
                        Text("Chưa trả lời", style = type.label, color = colors.inkMuted)
                    } else {
                        Text(
                            "Bạn chọn ${choice.name} · Đáp án đúng ${quiz.answer.name}",
                            style = type.label,
                            color = if (quiz.isCorrect == true) colors.greenPen else colors.redPen,
                        )
                        Text(quiz.explanation, style = type.body, color = colors.inkMuted)
                    }
                }
            }
        }
    }
}
