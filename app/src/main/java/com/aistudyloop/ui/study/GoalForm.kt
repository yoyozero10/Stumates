package com.aistudyloop.ui.study

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.aistudyloop.domain.model.StudyAttachment
import com.aistudyloop.domain.model.StudyPlanRequest

/** Values typed into the goal form; survives rotation. Limits come from [StudyPlanRequest]. */
class GoalFormState(goal: String = "", level: String = StudyPlanRequest.DEFAULT_LEVEL, days: String = "30", minutes: String = "25", material: String = "") {
    var goal by mutableStateOf(goal)
    var level by mutableStateOf(level)
    var days by mutableStateOf(days)
    var minutes by mutableStateOf(minutes)
    var material by mutableStateOf(material)

    val isValid: Boolean
        get() = goal.isNotBlank() && level.isNotBlank() &&
            (days.toIntOrNull() ?: 0) in StudyPlanRequest.DURATION_DAYS &&
            (minutes.toIntOrNull() ?: 0) in StudyPlanRequest.MINUTES_PER_DAY

    companion object {
        val Saver = listSaver<GoalFormState, String>(
            save = { listOf(it.goal, it.level, it.days, it.minutes, it.material) },
            restore = { GoalFormState(it[0], it[1], it[2], it[3], it[4]) },
        )
    }
}

@Composable
fun rememberGoalFormState(): GoalFormState = rememberSaveable(saver = GoalFormState.Saver) { GoalFormState() }

/** Form that creates (or replaces) the roadmap. Optional material can be typed or picked as a file. */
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
) {
    val number = KeyboardOptions(keyboardType = KeyboardType.Number)
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(state.goal, { state.goal = it.take(StudyPlanRequest.MAX_GOAL_LENGTH) }, label = { Text("Kỹ năng hoặc mục tiêu") }, enabled = enabled, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(state.level, { state.level = it.take(StudyPlanRequest.MAX_LEVEL_LENGTH) }, label = { Text("Trình độ hiện tại") }, singleLine = true, enabled = enabled, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(state.days, { state.days = it.filter(Char::isDigit).take(2) }, label = { Text("Số ngày (1–90)") }, keyboardOptions = number, singleLine = true, enabled = enabled, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(state.minutes, { state.minutes = it.filter(Char::isDigit).take(3) }, label = { Text("Phút mỗi ngày (1–240)") }, keyboardOptions = number, singleLine = true, enabled = enabled, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(state.material, { state.material = it.take(StudyPlanRequest.MAX_MATERIAL_LENGTH) }, label = { Text("Tài liệu học (không bắt buộc)") }, minLines = 4, maxLines = 8, enabled = enabled, modifier = Modifier.fillMaxWidth())
        OutlinedButton(enabled = enabled, onClick = onPickFile) { Text("Chọn PDF / Text (tối đa 5 MB)") }
        attachment?.let {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(it.description(), Modifier.weight(1f))
                TextButton(enabled = enabled, onClick = onClearFile) { Text("Bỏ file") }
            }
        }
        Button(enabled = enabled && state.isValid, onClick = onSubmit) {
            Text(if (hasGoal) "Tạo lộ trình thay thế" else "Tạo lộ trình")
        }
        onCancel?.let { TextButton(enabled = enabled, onClick = it) { Text("Quay lại") } }
    }
}

private fun StudyAttachment.description(): String = when (this) {
    is StudyAttachment.Pdf -> "PDF (${sizeBytes / 1024} KB)"
    is StudyAttachment.Text -> "Text (${content.length} ký tự)"
}
