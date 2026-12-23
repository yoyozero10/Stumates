package com.aistudyloop.ui.study

import com.aistudyloop.domain.model.StudyProgress
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Tone for the contextual study note shown on the Today tab. */
enum class InsightTone { Neutral, Positive, Attention }

/** Contextual single-card study cue derived purely from [StudyProgress] and [LocalDate]. */
data class TodayInsight(val label: String, val detail: String, val tone: InsightTone)

private val STREAK_MILESTONES = setOf(3, 7, 14, 30, 60, 90)

/**
 * Picks the single most useful coaching note for the learner today:
 * 1. Catch-up notice when behind calendar schedule.
 * 2. Streak milestone celebration (3, 7, 14, 30, 60, 90 days).
 * 3. Gentle nudge to check the Mistake Notebook when wrong answers exist.
 * 4. Remaining days encouragement while in progress.
 */
fun todayInsight(progress: StudyProgress, today: LocalDate): TodayInsight? {
    val goal = progress.goal ?: return null
    if (progress.isFinished) return null
    val active = progress.activeDay ?: return null
    val unlockDate = goal.unlockDate(active.dayNumber)
    val daysBehind = ChronoUnit.DAYS.between(unlockDate, today)
    if (daysBehind >= 1) {
        return TodayInsight(
            label = "HỌC BÙ LINH HOẠT",
            detail = "Bài Ngày ${active.dayNumber} đã mở từ ${unlockDate.format(DayMonth)}. Hoàn thành xong bạn có thể học tiếp ngay mà không mất tiến độ.",
            tone = InsightTone.Attention,
        )
    }
    val streak = goal.currentStreak(today)
    if (streak in STREAK_MILESTONES) {
        return TodayInsight(
            label = "CỘT MỐC $streak NGÀY",
            detail = "Bạn đã duy trì học đều $streak ngày liên tục. Giữ vững nhịp độ nhé!",
            tone = InsightTone.Positive,
        )
    }
    val mistakes = progress.mistakeCount
    if (mistakes > 0) {
        return TodayInsight(
            label = "GỢI Ý ÔN TẬP",
            detail = "Bạn đang có $mistakes câu từng làm sai — có thể mở Sổ câu sai ở tab Tiến độ để xem lại bất cứ lúc nào.",
            tone = InsightTone.Neutral,
        )
    }
    val remaining = progress.days.size - progress.completedDays
    return if (remaining > 0) {
        TodayInsight(
            label = "NHỊP ĐỘ HỌC",
            detail = "Còn $remaining/${progress.days.size} ngày nữa là hoàn thành mục tiêu \"${goal.aim}\".",
            tone = InsightTone.Neutral,
        )
    } else null
}
