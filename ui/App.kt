package com.aistudyloop.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aistudyloop.data.availableDay
import com.aistudyloop.workers.DailyWorker
import com.google.gson.Gson
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@Composable
fun App(model: StudyViewModel = viewModel()) {
    val state by model.state.collectAsStateWithLifecycle()
    val busy by model.busy.collectAsStateWithLifecycle()
    val error by model.error.collectAsStateWithLifecycle()
    val feedback by model.feedback.collectAsStateWithLifecycle()
    val attachment by model.attachment.collectAsStateWithLifecycle()
    var goal by rememberSaveable { mutableStateOf("") }
    var material by rememberSaveable { mutableStateOf("") }
    var days by rememberSaveable { mutableStateOf("30") }
    var editing by rememberSaveable { mutableStateOf(false) }
    var confirmReplace by remember { mutableStateOf(false) }
    var notificationMessage by remember { mutableStateOf<String?>(null) }
    var today by remember { mutableStateOf(LocalDate.now()) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { today = LocalDate.now() }
    val context = LocalContext.current
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> uri?.let(model::importFile) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) { DailyWorker.schedule(context); notificationMessage = "Đã bật nhắc học, khoảng 20:00 mỗi ngày." }
        else notificationMessage = "Chưa được cấp quyền thông báo. Có thể bật lại trong Cài đặt Android."
    }
    val active = state.days.firstOrNull { !it.isCompleted }
    val quizzes = state.quizzes.filter { it.dayNumber == active?.dayNumber }
    val nextQuiz = feedback?.quiz ?: quizzes.firstOrNull { it.userAnswer == null }
    val unlocked = state.goal?.let {
        availableDay(Instant.ofEpochMilli(it.startDate).atZone(ZoneId.systemDefault()).toLocalDate(), today, active?.dayNumber ?: 1)
    } ?: false
    fun generate() { model.generate(goal, material, days.toInt()); editing = false; confirmReplace = false }

    Surface(Modifier.fillMaxSize()) {
        LazyColumn(Modifier.fillMaxSize().safeDrawingPadding(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item { Text("StudyLoop", style = MaterialTheme.typography.headlineLarge) }
            item {
                OutlinedButton(onClick = {
                    if (Build.VERSION.SDK_INT >= 33) permission.launch(Manifest.permission.POST_NOTIFICATIONS)
                    else { DailyWorker.schedule(context); notificationMessage = "Đã bật nhắc học, khoảng 20:00 mỗi ngày." }
                }) { Text("Bật nhắc học hằng ngày") }
                notificationMessage?.let { Text(it) }
            }
            error?.let { message -> item { Text(message, color = MaterialTheme.colorScheme.error, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }) } }
            if (busy) item { LinearProgressIndicator(Modifier.fillMaxWidth()); Text("Đang xử lý…") }
            if (state.goal == null || editing) {
                item {
                    OutlinedTextField(goal, { goal = it.take(500) }, label = { Text("Mục tiêu") }, enabled = !busy, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(days, { days = it.filter(Char::isDigit).take(2) }, label = { Text("Số ngày (1–90)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), enabled = !busy)
                    OutlinedTextField(material, { material = it.take(100_000) }, label = { Text("Tài liệu học (hoặc chọn file)") }, minLines = 4, maxLines = 8, enabled = !busy, modifier = Modifier.fillMaxWidth())
                    OutlinedButton(enabled = !busy, onClick = { picker.launch(arrayOf("application/pdf", "text/plain")) }) { Text("Chọn PDF / Text (tối đa 5 MB)") }
                    attachment?.let { Text(it); TextButton(enabled = !busy, onClick = model::clearAttachment) { Text("Bỏ file") } }
                    Button(enabled = !busy && goal.isNotBlank() && (days.toIntOrNull() ?: 0) in 1..90 && (material.isNotBlank() || attachment != null), onClick = {
                        if (state.goal != null) confirmReplace = true else generate()
                    }) { Text(if (state.goal == null) "Tạo lộ trình" else "Tạo lộ trình thay thế") }
                    if (editing) TextButton(enabled = !busy, onClick = { editing = false }) { Text("Quay lại") }
                }
            } else {
                item {
                    val currentGoal = state.goal!!
                    val lastDate = currentGoal.lastActiveDate?.let { Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDate() }
                    val streak = if (lastDate != null && lastDate >= today.minusDays(1)) currentGoal.streak else 0
                    Text(currentGoal.aim, style = MaterialTheme.typography.titleLarge)
                    Text("$streak ngày liên tục • ${state.quizzes.count { it.isCorrect == true } * 10} điểm")
                    Text("${state.days.count { it.isCompleted }}/${state.days.size} ngày hoàn thành")
                }
                if (active == null) item { Text("Đã hoàn thành lộ trình. Chúc mừng!") }
                else if (!unlocked) item { Text("Ngày ${active.dayNumber} sẽ mở vào ngày học tiếp theo.") }
                else {
                    item { Text("Ngày ${active.dayNumber}: ${active.topic}", style = MaterialTheme.typography.titleLarge); Text(active.summary) }
                    item { Text("${quizzes.count { it.userAnswer != null }}/${quizzes.size} câu đã trả lời") }
                    if (nextQuiz != null) {
                        item(key = "quiz-${nextQuiz.id}") {
                            val options = remember(nextQuiz.options) { Gson().fromJson(nextQuiz.options, Array<String>::class.java).toList() }
                            QuizScreen(nextQuiz.question, options, !busy && feedback == null) { model.answer(nextQuiz, it, active.summary) }
                            AnimatedVisibility(visible = feedback != null) { feedback?.let { result ->
                                val color = if (result.quiz.isCorrect == true) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer
                                Surface(color = color, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite }) {
                                    Column(Modifier.padding(16.dp)) {
                                        Text("Bạn chọn ${result.quiz.userAnswer} • Đáp án ${result.quiz.answer}")
                                        Text(result.text)
                                        if (result.loading) Text("Đang lấy giải thích AI…")
                                        Button(onClick = model::next, enabled = !busy) { Text("Tiếp tục") }
                                    }
                                }
                            } }
                        }
                    } else item { Button(enabled = !busy && quizzes.isNotEmpty(), onClick = { model.complete(active.dayNumber) }) { Text("Hoàn thành ngày ${active.dayNumber}") } }
                }
                items(state.days, key = { "day-${it.dayNumber}" }) { day -> Text("${if (day.isCompleted) "✓" else "○"} Ngày ${day.dayNumber}: ${day.topic}") }
                item { TextButton(enabled = !busy && feedback == null, onClick = { editing = true }) { Text("Tạo mục tiêu mới") } }
            }
        }
    }
    if (confirmReplace) AlertDialog(onDismissRequest = { confirmReplace = false }, title = { Text("Thay lộ trình hiện tại?") },
        text = { Text("Lộ trình và tiến độ cũ chỉ bị thay thế sau khi tạo thành công lộ trình mới.") },
        confirmButton = { TextButton(onClick = { generate() }) { Text("Thay thế") } },
        dismissButton = { TextButton(onClick = { confirmReplace = false }) { Text("Hủy") } })
}
