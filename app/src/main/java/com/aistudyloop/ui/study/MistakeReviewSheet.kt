package com.aistudyloop.ui.study

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.aistudyloop.domain.model.DayMistakes
import com.aistudyloop.domain.model.Quiz
import com.aistudyloop.ui.components.TagCard
import com.aistudyloop.ui.theme.NotebookTheme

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
                    StudyFilterPill("Tất cả (${groups.size} ngày)", selected = activeDay == null) { selectedDay = null }
                    groups.forEach { group ->
                        val dayNum = group.day.dayNumber
                        StudyFilterPill("Ngày $dayNum (${group.quizzes.size})", selected = activeDay == dayNum) {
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
    val chosenText = optionTextFor(quiz, quiz.userAnswer) ?: (quiz.userAnswer?.name ?: "—")
    val correctText = optionTextFor(quiz, quiz.answer) ?: quiz.answer.name
    TagCard(borderColor = colors.outline) {
        Column(Modifier.semantics(mergeDescendants = true) {}, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(quiz.question, style = type.bodyStrong, color = colors.ink)
            Text("Bạn chọn: $chosenText", style = type.label, color = colors.redPen)
            Text("Đáp án đúng: $correctText", style = type.label, color = colors.greenPen)
            Text(quiz.explanation, style = type.body, color = colors.inkMuted, modifier = Modifier.padding(top = 2.dp))
        }
    }
}

@Composable
internal fun StudyFilterPill(label: String, selected: Boolean, onClick: () -> Unit) {
    val colors = NotebookTheme.colors
    val shape = RoundedCornerShape(14.dp)
    Box(
        Modifier.heightIn(min = 48.dp)
            .clip(shape)
            .background(if (selected) colors.accent else colors.paper)
            .border(1.dp, if (selected) colors.accent else colors.outline, shape)
            .clickable(role = Role.Tab, onClick = onClick)
            .semantics { this.selected = selected }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, style = NotebookTheme.type.label, color = if (selected) colors.onAccent else colors.ink)
    }
}
