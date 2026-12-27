package com.aistudyloop.ui.progress

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.aistudyloop.domain.model.DayMistakes
import com.aistudyloop.domain.model.Quiz
import com.aistudyloop.ui.components.FilterPill
import com.aistudyloop.ui.components.TagCard
import com.aistudyloop.ui.theme.NotebookTheme

/** Filters cross-day mistake groups to [selectedDay], or keeps all groups when null. */
fun filterMistakeGroups(groups: List<DayMistakes>, selectedDay: Int?): List<DayMistakes> =
    if (selectedDay == null) groups else groups.filter { it.day.dayNumber == selectedDay }

/**
 * Cross-day "Sổ câu sai" sheet: lists every wrongly answered quiz grouped by day, with day filter
 * pills, full option text for both chosen and correct answers, and the stored explanation.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MistakeReviewSheet(groups: List<DayMistakes>, onDismiss: () -> Unit) {
    val colors = NotebookTheme.colors
    val type = NotebookTheme.type
    val totalMistakes = remember(groups) { groups.sumOf { it.quizzes.size } }
    var selectedDay by rememberSaveable { mutableStateOf<Int?>(null) }
    val activeDay = selectedDay?.takeIf { day -> groups.any { it.day.dayNumber == day } }
    val visibleGroups = remember(groups, activeDay) { filterMistakeGroups(groups, activeDay) }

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
            Text("SỔ CÂU SAI", style = type.eyebrow, color = colors.redPen)
            Text(
                "$totalMistakes câu cần ôn lại",
                style = type.title,
                color = colors.ink,
                modifier = Modifier.semantics { heading() },
            )
            if (groups.size > 1) {
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterPill("Tất cả (${groups.size} ngày)", selected = activeDay == null) { selectedDay = null }
                    groups.forEach { group ->
                        val dayNum = group.day.dayNumber
                        FilterPill("Ngày $dayNum (${group.quizzes.size})", selected = activeDay == dayNum) {
                            selectedDay = dayNum
                        }
                    }
                }
            }
            visibleGroups.forEach { group ->
                Text(
                    "NGÀY ${group.day.dayNumber} · ${group.day.topic}",
                    style = type.eyebrow,
                    color = colors.inkMuted,
                    modifier = Modifier.padding(top = 6.dp).semantics { heading() },
                )
                group.quizzes.forEach { quiz ->
                    MistakeItemCard(quiz)
                }
            }
        }
    }
}

@Composable
private fun MistakeItemCard(quiz: Quiz) {
    val colors = NotebookTheme.colors
    val type = NotebookTheme.type
    val chosenText = quiz.userAnswer?.let { quiz.optionText(it) ?: it.name } ?: "—"
    val correctText = quiz.optionText(quiz.answer) ?: quiz.answer.name
    TagCard(borderColor = colors.outline) {
        Column(Modifier.semantics(mergeDescendants = true) {}, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(quiz.question, style = type.bodyStrong, color = colors.ink)
            Text("Bạn chọn: $chosenText", style = type.label, color = colors.redPen)
            Text("Đáp án đúng: $correctText", style = type.label, color = colors.greenPen)
            Text(quiz.explanation, style = type.body, color = colors.inkMuted, modifier = Modifier.padding(top = 2.dp))
        }
    }
}
