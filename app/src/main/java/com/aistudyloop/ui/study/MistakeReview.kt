package com.aistudyloop.ui.study

import com.aistudyloop.domain.model.AnswerLabel
import com.aistudyloop.domain.model.DayMistakes
import com.aistudyloop.domain.model.Quiz

/** Filter mode for reviewing quizzes inside one roadmap day. */
enum class DayQuizFilter { All, MistakesOnly }

/** Returns all [quizzes] or only those answered incorrectly when [filter] is [DayQuizFilter.MistakesOnly]. */
fun filterDayQuizzes(quizzes: List<Quiz>, filter: DayQuizFilter): List<Quiz> = when (filter) {
    DayQuizFilter.All -> quizzes
    DayQuizFilter.MistakesOnly -> quizzes.filter { it.isCorrect == false }
}

/** Filters cross-day mistake groups to [selectedDay], or keeps all groups when null. */
fun filterMistakeGroups(groups: List<DayMistakes>, selectedDay: Int?): List<DayMistakes> =
    if (selectedDay == null) groups else groups.filter { it.day.dayNumber == selectedDay }

/** Looks up the full stored option string for [label] (e.g. "B. State Hoisting"), or null if unavailable. */
fun optionTextFor(quiz: Quiz, label: AnswerLabel?): String? {
    val index = label?.ordinal ?: return null
    return quiz.options.getOrNull(index)
}
