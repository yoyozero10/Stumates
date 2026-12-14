package com.aistudyloop.data.local

import com.aistudyloop.domain.model.AnswerLabel
import com.aistudyloop.domain.model.Goal
import com.aistudyloop.domain.model.Quiz
import com.aistudyloop.domain.model.RoadmapDay
import com.aistudyloop.domain.model.StudyPlan
import com.google.gson.Gson
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

// Dates are stored as epoch millis and read back as local calendar days.

private val gson = Gson()

internal fun Long.toLocalDate(zone: ZoneId): LocalDate = Instant.ofEpochMilli(this).atZone(zone).toLocalDate()
internal fun LocalDate.toEpochMillis(zone: ZoneId): Long = atStartOfDay(zone).toInstant().toEpochMilli()

internal fun GoalEntity.toDomain(zone: ZoneId) = Goal(
    aim = aim,
    durationDays = durationDays,
    startDate = startDate.toLocalDate(zone),
    streak = streak,
    lastActiveDate = lastActiveDate?.toLocalDate(zone),
)

internal fun Goal.toEntity(zone: ZoneId) = GoalEntity(
    aim = aim,
    durationDays = durationDays,
    startDate = startDate.toEpochMillis(zone),
    streak = streak,
    lastActiveDate = lastActiveDate?.toEpochMillis(zone),
)

internal fun RoadmapDayEntity.toDomain() = RoadmapDay(dayNumber, topic, summary, isCompleted)

internal fun QuizEntity.toDomain() = Quiz(
    id = id,
    dayNumber = dayNumber,
    question = question,
    options = gson.fromJson(options, Array<String>::class.java).toList(),
    answer = requireNotNull(AnswerLabel.fromLetter(answer)) { "Stored answer is not A–D" },
    explanation = explanation,
    userAnswer = userAnswer?.let(AnswerLabel::fromLetter),
)

internal fun StudyPlan.PlannedDay.toEntity() = RoadmapDayEntity(dayNumber, topic, tasks.joinToString("\n"))

internal fun StudyPlan.PlannedQuiz.toEntity() = QuizEntity(
    dayNumber = dayNumber,
    question = question,
    options = gson.toJson(options),
    answer = answer.name,
    explanation = explanation,
)
