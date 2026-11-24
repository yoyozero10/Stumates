package com.aistudyloop.data

import androidx.room.withTransaction
import com.google.gson.Gson
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class StudyRepository(private val db: AppDatabase, private val api: StudyApi) {
    val dao = db.studyDao()
    private fun localDate(timestamp: Long) = Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault()).toLocalDate()

    suspend fun generate(goal: String, material: String, days: Int, pdf: String?, level: String, minutes: Int) {
        require(goal.isNotBlank() && goal.length <= 500 && days in 1..90)
        require(material.length <= 100_000 && level.isNotBlank() && level.length <= 100 && minutes in 1..240)
        val result = api.generate(GenerateRequest(goal, material, "$days days", pdf, level, minutes))
        // Validate again before replacing the cached plan. A failed request keeps all previous progress.
        require(result.plan.size == days && result.plan.map { it.day } == (1..days).toList())
        require(result.plan.all { it.topic.isNotBlank() && it.tasks.isNotEmpty() && it.tasks.all(String::isNotBlank) })
        require(result.quizzes.size in days..days * 10 && (1..days).all { day -> result.quizzes.any { it.day == day } })
        require(result.quizzes.all { q -> q.day in 1..days && q.question.isNotBlank() && q.explanation.isNotBlank() &&
            q.options.size == 4 && q.options.withIndex().all { (i, text) -> text.startsWith("${'A' + i}. ") && text.drop(3).isNotBlank() } &&
            q.options.map { it.drop(3).trim().lowercase() }.distinct().size == 4 && q.answer in listOf("A", "B", "C", "D") })
        db.withTransaction {
            dao.clearQuizzes(); dao.clearDays(); dao.clearGoals()
            dao.insertGoal(Goal(aim = goal, durationDays = days, startDate = System.currentTimeMillis()))
            dao.insertDays(result.plan.map { RoadmapDay(it.day, it.topic, it.tasks.joinToString("\n")) })
            dao.insertQuizzes(result.quizzes.map { DailyQuiz(dayNumber = it.day, question = it.question,
                options = Gson().toJson(it.options), answer = it.answer, explanation = it.explanation) })
        }
    }

    suspend fun answer(id: Int, answer: String): DailyQuiz = db.withTransaction {
        require(answer in listOf("A", "B", "C", "D"))
        val quiz = requireNotNull(dao.quiz(id))
        val goal = requireNotNull(dao.goal())
        val day = requireNotNull(dao.days().firstOrNull { !it.isCompleted })
        require(day.dayNumber == quiz.dayNumber && availableDay(localDate(goal.startDate), LocalDate.now(), day.dayNumber))
        if (quiz.userAnswer == null) dao.answer(id, answer, answer == quiz.answer)
        requireNotNull(dao.quiz(id))
    }

    suspend fun complete(day: Int) = db.withTransaction {
        val goal = requireNotNull(dao.goal())
        val first = dao.days().firstOrNull { !it.isCompleted } ?: return@withTransaction
        if (first.dayNumber != day) return@withTransaction
        val today = LocalDate.now()
        require(availableDay(localDate(goal.startDate), today, day) && dao.remaining(day) == 0)
        if (dao.complete(day) == 1) {
            val last = goal.lastActiveDate?.let(::localDate)
            val streak = nextStreak(goal.streak, last, today)
            if (last == null || last <= today) dao.updateStreak(streak, System.currentTimeMillis())
        }
    }

    suspend fun explain(quiz: DailyQuiz, summary: String): String = api.explain(ExplainRequest(
        quiz.question + "\n" + Gson().fromJson(quiz.options, Array<String>::class.java).joinToString("\n"),
        requireNotNull(quiz.userAnswer), quiz.answer, summary.take(20_000)
    )).explanation.also { require(it.isNotBlank()) }
}
