package com.aistudyloop.ui.plan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.aistudyloop.ui.components.NotebookIcons
import com.aistudyloop.ui.components.TagCard
import com.aistudyloop.ui.theme.NotebookTheme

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
            LineField(state.days, { state.days = it.filter(Char::isDigit).take(2) }, "Số ngày (trống = AI chọn)", field, error = state.daysError, enabled = enabled, keyboardOptions = number)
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
        InkButton(
            text = if (hasGoal) "Tạo lộ trình thay thế" else "Tạo lộ trình",
            onClick = onSubmit,
            enabled = enabled && state.isValid,
        )
        onCancel?.let { InkTextButton("Quay lại", onClick = it, enabled = enabled) }
    }
}

private fun StudyAttachment.description(): String = when (this) {
    is StudyAttachment.Pdf -> "PDF (${sizeBytes / 1024} KB)"
    is StudyAttachment.Text -> "Text (${content.length} ký tự)"
}
