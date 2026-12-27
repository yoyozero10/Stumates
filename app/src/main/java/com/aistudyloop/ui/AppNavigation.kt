package com.aistudyloop.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.aistudyloop.domain.model.RoadmapDay
import com.aistudyloop.domain.model.StudyProgress
import com.aistudyloop.ui.components.Tab
import com.aistudyloop.ui.review.ReviewMode
import java.time.LocalDate

/** What fills the screen. Tabs (with the dock) is the resting state. */
sealed interface AppScreen {
    data object Generating : AppScreen
    data object GoalForm : AppScreen
    data class Quiz(val day: RoadmapDay) : AppScreen
    data object Tabs : AppScreen
}

/** Where the learner is in the app; survives rotation. All navigation rules live here, not in composables. */
class AppNavigation(tab: Tab = Tab.Today, review: ReviewMode? = null, openQuizDay: Int? = null, editingGoal: Boolean = false) {
    var tab by mutableStateOf(tab)
        private set
    var review by mutableStateOf(review)
        private set
    var openQuizDay by mutableStateOf(openQuizDay)
        private set
    var editingGoal by mutableStateOf(editingGoal)
        private set

    /** The day just completed, while its streak celebration plays. Not kept across rotation. */
    var celebratedDay by mutableStateOf<Int?>(null)
        private set

    fun selectTab(tab: Tab) {
        review = null
        this.tab = tab
    }

    /** Opens the Review tab at [mode], or at its list of modes when null. */
    fun openReview(mode: ReviewMode?) {
        review = mode
        tab = Tab.Review
    }

    fun openQuiz(day: RoadmapDay?) {
        tab = Tab.Today
        openQuizDay = day?.dayNumber
    }

    fun closeQuiz() { openQuizDay = null }

    fun editGoal() { editingGoal = true }

    fun cancelGoalEdit() { editingGoal = false }

    fun endCelebration() { celebratedDay = null }

    fun onEvent(event: StudyEvent) = when (event) {
        StudyEvent.PlanCreated -> {
            editingGoal = false
            openQuizDay = null
            tab = Tab.Today
        }
        is StudyEvent.DayCompleted -> {
            if (openQuizDay == event.dayNumber) openQuizDay = null
            tab = Tab.Today
            celebratedDay = event.dayNumber
        }
    }

    /** The goal form comes first (no goal, or making a new one), then the open quiz while its day is unlocked. */
    fun screen(progress: StudyProgress, today: LocalDate, generating: Boolean): AppScreen {
        if (progress.goal == null || editingGoal) return if (generating) AppScreen.Generating else AppScreen.GoalForm
        val quizDay = progress.activeDay?.takeIf { it.dayNumber == openQuizDay && progress.isActiveDayUnlocked(today) }
        return if (quizDay != null) AppScreen.Quiz(quizDay) else AppScreen.Tabs
    }

    companion object {
        val Saver = listSaver<AppNavigation, Any?>(
            save = { listOf(it.tab.name, it.review?.name, it.openQuizDay, it.editingGoal) },
            restore = { AppNavigation(Tab.valueOf(it[0] as String), (it[1] as String?)?.let(ReviewMode::valueOf), it[2] as Int?, it[3] as Boolean) },
        )
    }
}

@Composable
fun rememberAppNavigation(): AppNavigation = rememberSaveable(saver = AppNavigation.Saver) { AppNavigation() }
