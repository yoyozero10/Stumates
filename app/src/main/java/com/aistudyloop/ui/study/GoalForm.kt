package com.aistudyloop.ui.study

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.padding
import com.aistudyloop.ui.components.NotebookIcons
import androidx.compose.material3.Icon
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudyloop.domain.model.StudyAttachment
import com.aistudyloop.domain.model.StudyPlanRequest
import com.aistudyloop.ui.components.InkButton
import com.aistudyloop.ui.components.InkTextButton
import com.aistudyloop.ui.components.LineField
import com.aistudyloop.ui.components.LineFieldRow
import com.aistudyloop.ui.components.MarkerProgressBar
import com.aistudyloop.ui.components.TagCard
import com.aistudyloop.ui.theme.NotebookTheme

/** Values typed into the goal form; survives rotation. Limits come from [StudyPlanRequest]. */
class GoalFormState(goal: String = "", level: String = StudyPlanRequest.DEFAULT_LEVEL, days: String = "30", minutes: String = "25", material: String = "") {
    var goal by mutableStateOf(goal)
    var level by mutableStateOf(level)
    var days by mutableStateOf(days)
    var minutes by mutableStateOf(minutes)
    var material by mutableStateOf(material)

    /** Shown under the field once something out of range is typed; null while empty or valid. */
    val daysError: String?
        get() = rangeError(days, StudyPlanRequest.DURATION_DAYS, "ngày")

    val minutesError: String?
        get() = rangeError(minutes, StudyPlanRequest.MINUTES_PER_DAY, "phút")

    val isValid: Boolean
        get() = goal.isNotBlank() && level.isNotBlank() &&
            (days.toIntOrNull() ?: 0) in StudyPlanRequest.DURATION_DAYS &&
            (minutes.toIntOrNull() ?: 0) in StudyPlanRequest.MINUTES_PER_DAY

    companion object {
        private fun rangeError(value: String, range: IntRange, unit: String): String? =
            if (value.isEmpty() || value.toIntOrNull() in range) null else "Từ ${range.first} đến ${range.last} $unit"

        val Saver = listSaver<GoalFormState, String>(
            save = { listOf(it.goal, it.level, it.days, it.minutes, it.material) },
            restore = { GoalFormState(it[0], it[1], it[2], it[3], it[4]) },
        )
    }
}

@Composable
fun rememberGoalFormState(): GoalFormState = rememberSaveable(saver = GoalFormState.Saver) { GoalFormState() }

@Composable
fun GoalForm(
    state: GoalFormState,
    attachment: StudyAttachment?,
    hasGoal: Boolean,
    enabled: Boolean,
    onPickFile: () -> Unit,
    onClearFile: () -> Unit,
    onSubmit: () -> Unit,
    onCancel: (() -> Unit)?,
    busy: Boolean = false,
) {
    val colors = NotebookTheme.colors
    val type = NotebookTheme.type
    val number = KeyboardOptions(keyboardType = KeyboardType.Number)
    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(NotebookIcons.Book, null, tint = colors.accent, modifier = Modifier.padding(bottom = 4.dp))

            Text(
                if (hasGoal) "Mục tiêu mới" else "Bạn muốn học gì?",
                style = type.title.copy(fontSize = 30.sp, lineHeight = 36.sp),
                color = colors.ink,
                modifier = Modifier.semantics { heading() },
            )
            Text("Chọn mục tiêu và thời gian học. AI sẽ soạn bài và quiz cho từng ngày.", style = type.body, color = colors.inkMuted)
        }
        LineField(state.goal, { state.goal = it.take(StudyPlanRequest.MAX_GOAL_LENGTH) }, "Kỹ năng hoặc mục tiêu", enabled = enabled, singleLine = false, minLines = 2)
        LineField(state.level, { state.level = it.take(StudyPlanRequest.MAX_LEVEL_LENGTH) }, "Trình độ hiện tại", enabled = enabled)
        LineFieldRow { field ->
            LineField(state.days, { state.days = it.filter(Char::isDigit).take(2) }, "Số ngày (1–90)", field, error = state.daysError, enabled = enabled, keyboardOptions = number)
            LineField(state.minutes, { state.minutes = it.filter(Char::isDigit).take(3) }, "Phút mỗi ngày (1–240)", field, error = state.minutesError, enabled = enabled, keyboardOptions = number)
        }
        LineField(state.material, { state.material = it.take(StudyPlanRequest.MAX_MATERIAL_LENGTH) }, "Tài liệu học (không bắt buộc)", enabled = enabled, singleLine = false, minLines = 3)
        if (attachment != null) TagCard(contentPadding = 12.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(attachment.description(), Modifier.weight(1f), style = type.bodyStrong, color = colors.ink)
                InkTextButton("Bỏ file", onClick = onClearFile, enabled = enabled)
            }
        } else {
            InkTextButton("Đính kèm PDF hoặc TXT · Tối đa 5 MB", onClick = onPickFile, enabled = enabled)
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            InkButton(
                text = when {
                    busy -> "AI đang soạn lộ trình…"
                    hasGoal -> "Tạo lộ trình thay thế"
                    else -> "Tạo lộ trình"
                },
                onClick = onSubmit,
                enabled = enabled && state.isValid,
                showArrow = !busy,
            )
            if (busy) MarkerProgressBar()
        }
        onCancel?.let { InkTextButton("Quay lại", onClick = it, enabled = enabled) }
    }
}

private fun StudyAttachment.description(): String = when (this) {
    is StudyAttachment.Pdf -> "PDF (${sizeBytes / 1024} KB)"
    is StudyAttachment.Text -> "Text (${content.length} ký tự)"
}
