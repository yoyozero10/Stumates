package com.aistudyloop.ui

import com.aistudyloop.domain.model.StudyProgress
import com.aistudyloop.ui.components.Tab
import com.aistudyloop.ui.review.ReviewMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppNavigationTest {
    private val navigation = AppNavigation()
    private fun screen(progress: StudyProgress = plan(3), generating: Boolean = false) = navigation.screen(progress, START, generating)

    @Test fun formComesFirstWithoutAGoalOrWhileEditing() {
        assertEquals(AppScreen.GoalForm, screen(StudyProgress()))
        assertEquals(AppScreen.Generating, screen(StudyProgress(), generating = true))
        assertEquals(AppScreen.Tabs, screen())
        navigation.editGoal()
        assertEquals(AppScreen.GoalForm, screen())
        navigation.cancelGoalEdit()
        assertEquals(AppScreen.Tabs, screen())
    }

    @Test fun quizShowsOnlyForTheUnlockedActiveDay() {
        val progress = plan(3)
        navigation.selectTab(Tab.Roadmap)
        navigation.openQuiz(progress.activeDay)
        assertEquals(AppScreen.Quiz(progress.days[0]), screen(progress))
        assertEquals(AppScreen.Tabs, navigation.screen(progress, START.minusDays(1), generating = false))
        assertEquals(AppScreen.Tabs, screen(plan(3, done = 1)))
        navigation.closeQuiz()
        assertEquals(AppScreen.Tabs, screen(progress))
        assertEquals(Tab.Today, navigation.tab)
    }

    @Test fun completingADayLeavesTheQuizAndCelebrates() {
        navigation.openQuiz(plan(3).activeDay)
        navigation.onEvent(StudyEvent.DayCompleted(1))
        assertNull(navigation.openQuizDay)
        assertEquals(1, navigation.celebratedDay)
        navigation.endCelebration()
        assertNull(navigation.celebratedDay)
    }

    @Test fun formStaysOpenUntilThePlanIsCreated() {
        navigation.selectTab(Tab.Roadmap)
        navigation.editGoal()
        assertTrue(navigation.editingGoal)
        navigation.onEvent(StudyEvent.PlanCreated)
        assertEquals(AppScreen.Tabs, screen())
        assertEquals(Tab.Today, navigation.tab)
    }

    @Test fun choosingATabResetsTheReviewMode() {
        navigation.openReview(ReviewMode.Cards)
        assertEquals(Tab.Review, navigation.tab)
        assertEquals(ReviewMode.Cards, navigation.review)
        navigation.selectTab(Tab.Review)
        assertNull(navigation.review)
    }
}
