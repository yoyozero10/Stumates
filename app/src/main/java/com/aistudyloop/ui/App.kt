package com.aistudyloop.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.aistudyloop.ui.components.InkTextButton
import com.aistudyloop.ui.components.MarkerProgressBar
import com.aistudyloop.ui.components.NotebookDock
import com.aistudyloop.ui.components.NotebookPaper
import com.aistudyloop.ui.components.Tab
import com.aistudyloop.ui.components.TagCard
import com.aistudyloop.ui.components.TagShape
import com.aistudyloop.domain.model.GenerationProgress
import com.aistudyloop.ui.quiz.QuizFlowScreen
import com.aistudyloop.ui.study.GenerationVisualizer
import com.aistudyloop.ui.study.GoalForm
import com.aistudyloop.ui.study.ProgressScreen
import com.aistudyloop.ui.study.RoadmapScreen
import com.aistudyloop.ui.study.ReviewMode
import com.aistudyloop.ui.study.ReviewScreen
import com.aistudyloop.ui.study.StudyViewModel
import com.aistudyloop.ui.study.TodayScreen
import com.aistudyloop.ui.study.rememberGoalFormState
import com.aistudyloop.ui.study.todayStatus
import com.aistudyloop.ui.theme.NotebookTheme
import kotlinx.coroutines.delay

private const val REMINDER_ON = "Đã bật nhắc học, khoảng 20:00 mỗi ngày."
private const val REMINDER_DENIED = "Chưa được cấp quyền thông báo. Có thể bật lại trong Cài đặt Android."
private const val STAMP_BUMP_MS = 800L

/**
 * Root screen. Shows the goal form when there is no plan (or a new one is being made), the
 * full-screen quiz while it is open, and otherwise the tabs with the bottom dock.
 */
@Composable
fun App(model: StudyViewModel = viewModel(factory = StudyViewModel.Factory)) {
    val colors = NotebookTheme.colors
    val progress by model.progress.collectAsStateWithLifecycle()
    val busy by model.busy.collectAsStateWithLifecycle()
    val error by model.error.collectAsStateWithLifecycle()
    val feedback by model.feedback.collectAsStateWithLifecycle()
    val attachment by model.attachment.collectAsStateWithLifecycle()
    val generation by model.generation.collectAsStateWithLifecycle()
    val form = rememberGoalFormState()
    var tab by rememberSaveable { mutableStateOf(Tab.Today) }
    var review by rememberSaveable { mutableStateOf<ReviewMode?>(null) }
    var openQuizDay by rememberSaveable { mutableStateOf<Int?>(null) }
    var editing by rememberSaveable { mutableStateOf(false) }
    var creating by remember { mutableStateOf(false) }
    var confirmReplace by remember { mutableStateOf(false) }
    var notificationMessage by remember { mutableStateOf<String?>(null) }
    var bumpedDay by remember { mutableStateOf<Int?>(null) }
    var today by remember { mutableStateOf(model.today()) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { today = model.today() }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> uri?.let(model::importFile) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) model.enableReminders()
        notificationMessage = if (granted) REMINDER_ON else REMINDER_DENIED
    }
    fun enableReminders() {
        if (Build.VERSION.SDK_INT >= 33) permission.launch(Manifest.permission.POST_NOTIFICATIONS)
        else { model.enableReminders(); notificationMessage = REMINDER_ON }
    }
    fun createPlan() {
        model.createPlan(form.goal, form.material, form.days.toInt(), form.level, form.minutes.toInt())
        creating = true
        confirmReplace = false
    }

    // Leave the quiz and celebrate on the Today tab once a day has been completed.
    LaunchedEffect(model) {
        model.dayCompleted.collect { day ->
            if (openQuizDay == day) openQuizDay = null
            tab = Tab.Today
            bumpedDay = day
        }
    }
    LaunchedEffect(bumpedDay) { if (bumpedDay != null) { delay(STAMP_BUMP_MS); bumpedDay = null } }
    // Close the form only once the new plan was really created; on failure it stays with the error.
    LaunchedEffect(busy) {
        if (creating && !busy) {
            if (error == null) { editing = false; openQuizDay = null; tab = Tab.Today }
            creating = false
        }
    }

    val active = progress.activeDay
    val quizDay = active?.takeIf { it.dayNumber == openQuizDay && progress.isActiveDayUnlocked(today) }
    val showForm = progress.goal == null || editing
    val canEditGoal = !busy && feedback == null

    NotebookPaper(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            if (busy && !creating) MarkerProgressBar()
            error?.let { message ->
                TagCard(Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp), borderColor = colors.redPen, contentPadding = 12.dp) {
                    Text(message, style = NotebookTheme.type.body, color = colors.redPen, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                }
            }
            Box(Modifier.weight(1f)) {
                when {
                    showForm && busy && creating -> {
                        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
                            GenerationVisualizer(
                                goal = form.goal.trim(),
                                progress = generation ?: GenerationProgress(totalDays = form.days.toIntOrNull() ?: 0),
                            )
                        }
                    }
                    showForm -> {
                        BackHandler(enabled = editing && !busy) { editing = false }
                        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
                            GoalForm(
                                state = form,
                                attachment = attachment,
                                hasGoal = progress.goal != null,
                                enabled = !busy,
                                onPickFile = { picker.launch(arrayOf("application/pdf", "text/plain")) },
                                onClearFile = model::clearAttachment,
                                onSubmit = { if (progress.goal != null) confirmReplace = true else createPlan() },
                                onCancel = if (editing) ({ editing = false }) else null,
                                busy = busy && creating,
                            )
                        }
                    }
                    quizDay != null -> QuizFlowScreen(
                        day = quizDay,
                        quizzes = progress.quizzesFor(quizDay.dayNumber),
                        feedback = feedback,
                        busy = busy,
                        onAnswer = { quiz, letter -> model.answer(quiz, letter, quizDay.summary) },
                        onNext = model::next,
                        onCompleteDay = { model.completeDay(quizDay.dayNumber) },
                        onClose = { openQuizDay = null },
                    )
                    else -> {
                        BackHandler(enabled = tab != Tab.Today) { tab = Tab.Today }
                        when (tab) {
                            Tab.Today -> todayStatus(progress, today, feedback != null)?.let { status ->
                                TodayScreen(
                                    progress = progress,
                                    today = today,
                                    status = status,
                                    busy = busy,
                                    streakBumped = bumpedDay != null,
                                    onOpenQuiz = { openQuizDay = active?.dayNumber },
                                    onRoadmap = { tab = Tab.Roadmap },
                                    onProgress = { tab = Tab.Progress },
                                    onReview = { review = it; tab = Tab.Review },
                                    onCompleteDay = { active?.let { model.completeDay(it.dayNumber) } },
                                    onNewGoal = { editing = true },
                                )
                            }
                            Tab.Roadmap -> RoadmapScreen(
                                progress, today, canEditGoal,
                                onNewGoal = { editing = true },
                                onContinue = {
                                    tab = Tab.Today
                                    openQuizDay = active?.dayNumber
                                },
                            )
                            Tab.Review -> ReviewScreen(progress, review, onSelect = { review = it })
                            Tab.Progress -> ProgressScreen(progress, today, notificationMessage, onEnableReminders = ::enableReminders)
                        }
                    }
                }
            }
            if (!showForm && quizDay == null) NotebookDock(tab, onSelect = {
                review = null
                tab = it
            })
        }
    }

    if (confirmReplace) AlertDialog(
        onDismissRequest = { confirmReplace = false },
        shape = TagShape,
        containerColor = colors.card,
        titleContentColor = colors.ink,
        textContentColor = colors.inkMuted,
        title = { Text("Thay lộ trình hiện tại?", style = NotebookTheme.type.title) },
        text = { Text("Lộ trình và tiến độ cũ chỉ bị thay thế sau khi tạo thành công lộ trình mới.", style = NotebookTheme.type.body) },
        confirmButton = { InkTextButton("Thay thế", onClick = ::createPlan) },
        dismissButton = { InkTextButton("Hủy", onClick = { confirmReplace = false }) },
    )
}
