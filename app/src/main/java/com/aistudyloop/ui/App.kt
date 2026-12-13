package com.aistudyloop.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aistudyloop.ui.quiz.QuizScreen
import com.aistudyloop.ui.study.GoalForm
import com.aistudyloop.ui.study.GoalSummary
import com.aistudyloop.ui.study.LessonHeader
import com.aistudyloop.ui.study.RoadmapDayRow
import com.aistudyloop.ui.study.StudyViewModel
import com.aistudyloop.ui.study.rememberGoalFormState

private const val REMINDER_ON = "Đã bật nhắc học, khoảng 20:00 mỗi ngày."
private const val REMINDER_DENIED = "Chưa được cấp quyền thông báo. Có thể bật lại trong Cài đặt Android."

/** Root screen: goal form when there is no plan, otherwise today's lesson, quiz and roadmap. */
@Composable
fun App(model: StudyViewModel = viewModel(factory = StudyViewModel.Factory)) {
    val progress by model.progress.collectAsStateWithLifecycle()
    val busy by model.busy.collectAsStateWithLifecycle()
    val error by model.error.collectAsStateWithLifecycle()
    val feedback by model.feedback.collectAsStateWithLifecycle()
    val attachment by model.attachment.collectAsStateWithLifecycle()
    val form = rememberGoalFormState()
    var editing by rememberSaveable { mutableStateOf(false) }
    var confirmReplace by remember { mutableStateOf(false) }
    var notificationMessage by remember { mutableStateOf<String?>(null) }
    var today by remember { mutableStateOf(model.today()) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { today = model.today() }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> uri?.let(model::importFile) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) model.enableReminders()
        notificationMessage = if (granted) REMINDER_ON else REMINDER_DENIED
    }
    val active = progress.activeDay
    val quizzes = active?.let { progress.quizzesFor(it.dayNumber) }.orEmpty()
    val nextQuiz = feedback?.quiz ?: quizzes.firstOrNull { !it.isAnswered }
    fun createPlan() {
        model.createPlan(form.goal, form.material, form.days.toInt(), form.level, form.minutes.toInt())
        editing = false
        confirmReplace = false
    }

    Surface(Modifier.fillMaxSize()) {
        LazyColumn(Modifier.fillMaxSize().safeDrawingPadding(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item { Text("StudyLoop", style = MaterialTheme.typography.headlineLarge) }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = {
                        if (Build.VERSION.SDK_INT >= 33) permission.launch(Manifest.permission.POST_NOTIFICATIONS)
                        else { model.enableReminders(); notificationMessage = REMINDER_ON }
                    }) { Text("Bật nhắc học hằng ngày") }
                    notificationMessage?.let { Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                }
            }
            error?.let { message -> item { Text(message, color = MaterialTheme.colorScheme.error, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }) } }
            if (busy) item { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { LinearProgressIndicator(Modifier.fillMaxWidth()); Text("Đang xử lý…") } }
            if (progress.goal == null || editing) {
                item {
                    GoalForm(
                        state = form,
                        attachment = attachment,
                        hasGoal = progress.goal != null,
                        enabled = !busy,
                        onPickFile = { picker.launch(arrayOf("application/pdf", "text/plain")) },
                        onClearFile = model::clearAttachment,
                        onSubmit = { if (progress.goal != null) confirmReplace = true else createPlan() },
                        onCancel = if (editing) ({ editing = false }) else null,
                    )
                }
            } else {
                item { GoalSummary(progress, today) }
                when {
                    active == null -> item { Text("Đã hoàn thành lộ trình. Chúc mừng!") }
                    !progress.isActiveDayUnlocked(today) -> item { Text("Ngày ${active.dayNumber} sẽ mở vào ngày học tiếp theo.") }
                    else -> {
                        item { LessonHeader(active) }
                        item { Text("${quizzes.count { it.isAnswered }}/${quizzes.size} câu đã trả lời") }
                        if (nextQuiz != null) {
                            item(key = "quiz-${nextQuiz.id}") {
                                QuizScreen(nextQuiz.question, nextQuiz.options, feedback, !busy && feedback == null,
                                    onAnswer = { model.answer(nextQuiz, it, active.summary) }, onNext = model::next)
                            }
                        } else item {
                            Button(enabled = !busy && quizzes.isNotEmpty(), onClick = { model.completeDay(active.dayNumber) }) {
                                Text("Hoàn thành ngày ${active.dayNumber}")
                            }
                        }
                    }
                }
                items(progress.days, key = { "day-${it.dayNumber}" }) { RoadmapDayRow(it) }
                item { TextButton(enabled = !busy && feedback == null, onClick = { editing = true }) { Text("Tạo mục tiêu mới") } }
            }
        }
    }
    if (confirmReplace) AlertDialog(onDismissRequest = { confirmReplace = false }, title = { Text("Thay lộ trình hiện tại?") },
        text = { Text("Lộ trình và tiến độ cũ chỉ bị thay thế sau khi tạo thành công lộ trình mới.") },
        confirmButton = { TextButton(onClick = ::createPlan) { Text("Thay thế") } },
        dismissButton = { TextButton(onClick = { confirmReplace = false }) { Text("Hủy") } })
}
