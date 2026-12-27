package com.aistudyloop.ui.review

import com.aistudyloop.domain.model.Quiz
import com.aistudyloop.domain.model.RoadmapDay
import com.aistudyloop.domain.model.StudyProgress
import com.aistudyloop.domain.model.mistakes

/** What the learner can review now. Pure mapping from the domain, unit tested without Compose. */
data class ReviewContent(val answered: List<Quiz>, val mistakes: List<Quiz>, val lessons: List<RoadmapDay>) {
    val recentLesson: RoadmapDay? get() = lessons.lastOrNull { it.isCompleted }

    /** Questions to go through in [mode]; the library lists lessons instead, so it has none. */
    fun questionsFor(mode: ReviewMode): List<Quiz> = when (mode) {
        ReviewMode.Cards, ReviewMode.Practice -> answered
        ReviewMode.Mistakes -> mistakes
        ReviewMode.Library -> emptyList()
    }

    /** Lessons whose topic or tasks contain [query], ignoring case; all of them when it is blank. */
    fun searchLessons(query: String): List<RoadmapDay> {
        val text = query.trim()
        return lessons.filter { it.topic.contains(text, ignoreCase = true) || it.summary.contains(text, ignoreCase = true) }
    }

    fun description(mode: ReviewMode): String = when (mode) {
        ReviewMode.Cards -> if (answered.isEmpty()) "Trả lời câu hỏi đầu tiên để mở thẻ" else "Lật ${answered.size} thẻ để xem đáp án"
        ReviewMode.Mistakes -> if (mistakes.isEmpty()) "Chưa có câu sai" else "Làm lại ${mistakes.size} câu đã trả lời sai"
        ReviewMode.Practice -> if (answered.isEmpty()) "Luyện lại sau khi làm bài" else "Luyện lại ${answered.size} câu đã làm"
        ReviewMode.Library -> "Tìm trong ${lessons.size} bài đã mở"
    }
}

fun reviewContent(progress: StudyProgress) = ReviewContent(
    answered = progress.quizzes.filter { it.isAnswered },
    mistakes = progress.quizzes.mistakes(),
    lessons = progress.openedDays,
)
