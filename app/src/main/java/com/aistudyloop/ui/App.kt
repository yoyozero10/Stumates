package com.aistudyloop.ui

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
import com.aistudyloop.domain.model.GenerationProgress
import com.aistudyloop.domain.model.RoadmapDay
import com.aistudyloop.domain.model.StudyProgress
import com.aistudyloop.ui.components.InkTextButton
import com.aistudyloop.ui.components.MarkerProgressBar
import com.aistudyloop.ui.components.NotebookDock
import com.aistudyloop.ui.components.NotebookPaper
import com.aistudyloop.ui.components.Tab
import com.aistudyloop.ui.components.TagCard
import com.aistudyloop.ui.components.TagShape
import com.aistudyloop.ui.plan.GenerationVisualizer
import com.aistudyloop.ui.plan.GoalForm
import com.aistudyloop.ui.plan.GoalFormState
import com.aistudyloop.ui.plan.rememberGoalFormState
import com.aistudyloop.ui.progress.ProgressScreen
import com.aistudyloop.ui.quiz.QuizFlowScreen
import com.aistudyloop.ui.review.ReviewScreen
import com.aistudyloop.ui.roadmap.RoadmapScreen
import com.aistudyloop.ui.theme.NotebookTheme
import com.aistudyloop.ui.today.TodayScreen
import com.aistudyloop.ui.today.todayStatus
import java.time.LocalDate
import kotlinx.coroutines.delay

private const val STAMP_BUMP_MS = 800L
private val AttachmentTypes = arrayOf("application/pdf", "text/plain")

/**
 * Root screen: collects state from [model] and shows the [AppScreen] chosen by [AppNavigation].
 * The only composable that knows the view model; screens receive data and callbacks.
 */
@Composable
fun App(model: StudyViewModel = viewModel(factory = StudyViewModel.Factory)) {
    val progress by model.progress.collectAsStateWithLifecycle()
    val busy by model.busy.collectAsStateWithLifecycle()
    val error by model.error.collectAsStateWithLifecycle()
    val generation by model.generation.collectAsStateWithLifecycle()
    val navigation = rememberAppNavigation()
    val form = rememberGoalFormState()
    val reminder = rememberReminderPermission(onGranted = model::enableReminders)
    var today by remember { mutableStateOf(model.today()) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { today = model.today() }
    LaunchedEffect(model) { model.events.collect(navigation::onEvent) }
    LaunchedEffect(navigation.celebratedDay) {
        if (navigation.celebratedDay != null) { delay(STAMP_BUMP_MS); navigation.endCelebration() }
    }

    val screen = navigation.screen(progress, today, generating = generation != null)
    NotebookPaper(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            if (busy && generation == null) MarkerProgressBar()
            error?.let { ErrorCard(it) }
            Box(Modifier.weight(1f)) {
                when (screen) {
                    AppScreen.Generating -> ScrollingPage {
                        GenerationVisualizer(goal = form.goal.trim(), progress = generation ?: GenerationProgress())
                    }
                    AppScreen.GoalForm -> GoalFormPage(model, form, hasGoal = progress.goal != null, busy, navigation)
                    is AppScreen.Quiz -> QuizPage(model, progress, screen.day, busy, onClose = navigation::closeQuiz)
                    AppScreen.Tabs -> TabPage(model, progress, today, busy, navigation, reminder)
                }
            }
            if (screen == AppScreen.Tabs) NotebookDock(navigation.tab, onSelect = navigation::selectTab)
        }
    }
}

@Composable
private fun GoalFormPage(model: StudyViewModel, form: GoalFormState, hasGoal: Boolean, busy: Boolean, navigation: AppNavigation) {
    val attachment by model.attachment.collectAsStateWithLifecycle()
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> uri?.let { model.importFile(it.toString()) } }
    var confirmReplace by remember { mutableStateOf(false) }
    fun createPlan() = model.createPlan(form.goal, form.material, form.days.toIntOrNull(), form.level, form.minutes.toInt())

    BackHandler(enabled = navigation.editingGoal && !busy, onBack = navigation::cancelGoalEdit)
    ScrollingPage {
        GoalForm(
            state = form,
            attachment = attachment,
            hasGoal = hasGoal,
            enabled = !busy,
            onPickFile = { picker.launch(AttachmentTypes) },
            onClearFile = model::clearAttachment,
            onSubmit = { if (hasGoal) confirmReplace = true else createPlan() },
            onCancel = if (navigation.editingGoal) navigation::cancelGoalEdit else null,
        )
    }
    if (confirmReplace) ReplacePlanDialog(
        onConfirm = { confirmReplace = false; createPlan() },
        onDismiss = { confirmReplace = false },
    )
}

@Composable
private fun QuizPage(model: StudyViewModel, progress: StudyProgress, day: RoadmapDay, busy: Boolean, onClose: () -> Unit) {
    val feedback by model.feedback.collectAsStateWithLifecycle()
    QuizFlowScreen(
        day = day,
        quizzes = progress.quizzesFor(day.dayNumber),
        feedback = feedback,
        busy = busy,
        onAnswer = { quiz, letter -> model.answer(quiz, letter, day.summary) },
        onNext = model::next,
        onCompleteDay = { model.completeDay(day.dayNumber) },
        onClose = onClose,
    )
}

@Composable
private fun TabPage(
    model: StudyViewModel,
    progress: StudyProgress,
    today: LocalDate,
    busy: Boolean,
    navigation: AppNavigation,
    reminder: ReminderPermission,
) {
    val feedback by model.feedback.collectAsStateWithLifecycle()
    val active = progress.activeDay
    BackHandler(enabled = navigation.tab != Tab.Today) { navigation.selectTab(Tab.Today) }
    when (navigation.tab) {
        Tab.Today -> todayStatus(progress, today, feedback != null)?.let { status ->
            TodayScreen(
                progress = progress,
                today = today,
                status = status,
                busy = busy,
                streakBumped = navigation.celebratedDay != null,
                onOpenQuiz = { navigation.openQuiz(active) },
                onRoadmap = { navigation.selectTab(Tab.Roadmap) },
                onProgress = { navigation.selectTab(Tab.Progress) },
                onReview = navigation::openReview,
                onCompleteDay = { active?.let { model.completeDay(it.dayNumber) } },
                onNewGoal = navigation::editGoal,
            )
        }
        Tab.Roadmap -> RoadmapScreen(
            progress, today, canEditGoal = !busy && feedback == null,
            onNewGoal = navigation::editGoal,
            onContinue = { navigation.openQuiz(active) },
        )
        Tab.Review -> ReviewScreen(progress, navigation.review, onSelect = navigation::openReview)
        Tab.Progress -> ProgressScreen(progress, today, reminder.message, onEnableReminders = reminder.request)
    }
}

@Composable
private fun ScrollingPage(content: @Composable () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) { content() }
}

@Composable
private fun ErrorCard(message: String) {
    val colors = NotebookTheme.colors
    TagCard(Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp), borderColor = colors.redPen, contentPadding = 12.dp) {
        Text(message, style = NotebookTheme.type.body, color = colors.redPen, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
    }
}

@Composable
private fun ReplacePlanDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    val colors = NotebookTheme.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = TagShape,
        containerColor = colors.card,
        titleContentColor = colors.ink,
        textContentColor = colors.inkMuted,
        title = { Text("Thay lộ trình hiện tại?", style = NotebookTheme.type.title) },
        text = { Text("Lộ trình và tiến độ cũ chỉ bị thay thế sau khi tạo thành công lộ trình mới.", style = NotebookTheme.type.body) },
        confirmButton = { InkTextButton("Thay thế", onClick = onConfirm) },
        dismissButton = { InkTextButton("Hủy", onClick = onDismiss) },
    )
}
