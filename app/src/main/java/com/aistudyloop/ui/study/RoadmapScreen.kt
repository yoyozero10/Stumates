package com.aistudyloop.ui.study

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudyloop.domain.model.Quiz
import com.aistudyloop.domain.model.RoadmapDay
import com.aistudyloop.domain.model.StudyProgress
import com.aistudyloop.ui.components.InkTextButton
import com.aistudyloop.ui.theme.NotebookTheme
import java.time.LocalDate

/** Roadmap tab: the whole plan as a winding path; done and current days open a read-only review. */
@Composable
fun RoadmapScreen(progress: StudyProgress, today: LocalDate, canEditGoal: Boolean, onNewGoal: () -> Unit) {
    val colors = NotebookTheme.colors
    val type = NotebookTheme.type
    val nodes = remember(progress, today) { dayNodes(progress, today) }
    var detailDay by rememberSaveable { mutableStateOf<Int?>(null) }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(vertical = 16.dp)) {
        item(key = "header") {
            Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Lộ trình", style = type.title.copy(fontSize = 30.sp, lineHeight = 36.sp), color = colors.ink, modifier = Modifier.semantics { heading() })
                Text("${progress.completedDays}/${progress.days.size} ngày hoàn thành", style = type.label, color = colors.inkMuted)
            }
        }
        itemsIndexed(nodes, key = { _, node -> node.day.dayNumber }) { index, node ->
            val open = if (node is DayNode.Upcoming) null else ({ detailDay = node.day.dayNumber })
            DayPathItem(node, index, isLast = index == nodes.lastIndex, onClick = open)
        }
        item(key = "new-goal") {
            InkTextButton("Tạo mục tiêu mới", onClick = onNewGoal, enabled = canEditGoal, modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
        }
    }
    detailDay?.let { number ->
        progress.days.firstOrNull { it.dayNumber == number }?.let { day ->
            DayDetailSheet(day, progress.quizzesFor(number), onDismiss = { detailDay = null })
        }
    }
}

/** Review of one day: tasks, then each answered question with the learner's choice and the explanation. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DayDetailSheet(day: RoadmapDay, quizzes: List<Quiz>, onDismiss: () -> Unit) {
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
            val mistakeCount = quizzes.count { it.isCorrect == false }
            var filter by rememberSaveable(day.dayNumber) { mutableStateOf(DayQuizFilter.All) }
            val visibleQuizzes = remember(quizzes, filter) { filterDayQuizzes(quizzes, filter) }
            Text("Đúng ${quizzes.count { it.isCorrect == true }}/${quizzes.size} câu", style = type.bodyStrong, color = colors.ink, modifier = Modifier.padding(top = 8.dp))
            if (mistakeCount > 0) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DayFilterPill("Tất cả (${quizzes.size})", selected = filter == DayQuizFilter.All) { filter = DayQuizFilter.All }
                    DayFilterPill("Câu sai ($mistakeCount)", selected = filter == DayQuizFilter.MistakesOnly) { filter = DayQuizFilter.MistakesOnly }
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

@Composable
private fun DayFilterPill(label: String, selected: Boolean, onClick: () -> Unit) {
    val colors = NotebookTheme.colors
    val shape = RoundedCornerShape(10.dp)
    Box(
        Modifier.heightIn(min = 48.dp)
            .clip(shape)
            .background(if (selected) colors.ink else colors.paper)
            .border(1.5.dp, if (selected) colors.ink else colors.outline, shape)
            .clickable(role = Role.Tab, onClick = onClick)
            .semantics { this.selected = selected }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, style = NotebookTheme.type.label, color = if (selected) colors.paper else colors.ink)
    }
}
