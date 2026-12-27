package com.aistudyloop.ui.plan

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.aistudyloop.domain.model.StudyPlanRequest

/** Values typed into the goal form; survives rotation. Empty [days] lets the AI choose within 1..90. */
class GoalFormState(goal: String = "", level: String = StudyPlanRequest.DEFAULT_LEVEL, days: String = "", minutes: String = "25", material: String = "") {
    var goal by mutableStateOf(goal)
    var level by mutableStateOf(level)
    var days by mutableStateOf(days)
    var minutes by mutableStateOf(minutes)
    var material by mutableStateOf(material)

    /** Shown under the field once something out of range is typed; null while empty or valid. */
    val daysError: String?
        get() = rangeError(days, StudyPlanRequest.DURATION_DAYS, "ngày")

    val minutesError: String?
        get() = rangeError(minutes, StudyPlanRequest.MINUTES_PER_DAY, "phút")

    val isValid: Boolean
        get() = goal.isNotBlank() && level.isNotBlank() &&
            (days.isEmpty() || days.toIntOrNull() in StudyPlanRequest.DURATION_DAYS) &&
            (minutes.toIntOrNull() ?: 0) in StudyPlanRequest.MINUTES_PER_DAY

    companion object {
        private fun rangeError(value: String, range: IntRange, unit: String): String? =
            if (value.isEmpty() || value.toIntOrNull() in range) null else "Từ ${range.first} đến ${range.last} $unit"

        val Saver = listSaver<GoalFormState, String>(
            save = { listOf(it.goal, it.level, it.days, it.minutes, it.material) },
            restore = { GoalFormState(it[0], it[1], it[2], it[3], it[4]) },
        )
    }
}

@Composable
fun rememberGoalFormState(): GoalFormState = rememberSaveable(saver = GoalFormState.Saver) { GoalFormState() }
