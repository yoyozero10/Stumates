package com.aistudyloop.ui.quiz

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.aistudyloop.domain.model.POINTS_PER_CORRECT_ANSWER
import com.aistudyloop.domain.model.Quiz
import com.aistudyloop.domain.model.RoadmapDay
import com.aistudyloop.ui.components.InkButton
import com.aistudyloop.ui.components.InkTextButton
import com.aistudyloop.ui.components.NotebookIcons
import com.aistudyloop.ui.components.TagCard
import com.aistudyloop.ui.study.optionTextFor
import com.aistudyloop.ui.theme.LocalReduceMotion
import com.aistudyloop.ui.theme.NotebookTheme

/**
 * Full-screen quiz for [day]: one question at a time, then a summary that completes the day.
 * Closing (X or Back) only calls [onClose]; pending feedback is kept by the caller so the same
 * card, and any AI explanation still loading, is there again on return.
 */
@Composable
fun QuizFlowScreen(
    day: RoadmapDay,
    quizzes: List<Quiz>,
    feedback: Feedback?,
    busy: Boolean,
    onAnswer: (Quiz, String) -> Unit,
    onNext: () -> Unit,
    onCompleteDay: () -> Unit,
    onClose: () -> Unit,
) {
    BackHandler(onBack = onClose)
    val colors = NotebookTheme.colors
    val type = NotebookTheme.type
    val reduceMotion = LocalReduceMotion.current
    val summary = quizSummary(quizzes)
    val current = activeQuiz(quizzes, feedback)
    val combo = quizzes.filter { it.isAnswered }.takeLastWhile { it.isCorrect == true }.size
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(start = 8.dp, end = 20.dp, top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(48.dp).clickable(role = Role.Button, onClick = onClose),
                contentAlignment = Alignment.Center,
            ) { Icon(NotebookIcons.Close, contentDescription = "Đóng quiz", tint = colors.ink, modifier = Modifier.size(22.dp)) }
            val position = quizHeaderPosition(day.dayNumber, quizzes, current)
            Text(position, Modifier.weight(1f).semantics { heading() }, style = type.bodyStrong, color = colors.ink)
            Text("+$POINTS_PER_CORRECT_ANSWER mỗi câu đúng", style = type.label, color = colors.inkMuted)
        }
        QuizProgress(summary.answered, summary.total, Modifier.padding(horizontal = 20.dp, vertical = 6.dp))
        key(current?.id) {
            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                if (current != null) {
                    if (combo >= 2) Text("$combo câu đúng liên tiếp", style = type.label, color = colors.greenPen)
                    val entrance = remember { MutableTransitionState(reduceMotion).apply { targetState = true } }
                    AnimatedVisibility(
                        visibleState = entrance,
                        enter = if (reduceMotion) EnterTransition.None else fadeIn() + slideInVertically { it / 20 },
                    ) {
                        QuizScreen(current.question, current.options, feedback, enabled = !busy && feedback == null,
                            onAnswer = { onAnswer(current, it) }, onNext = onNext)
                    }
                } else {
                    QuizDaySummary(day, summary, busy, onCompleteDay, onClose)
                }
            }
        }
    }
}

@Composable
private fun QuizDaySummary(
    day: RoadmapDay,
    summary: QuizSummary,
    busy: Boolean,
    onComplete: () -> Unit,
    onClose: () -> Unit,
) {
    val colors = NotebookTheme.colors
    val type = NotebookTheme.type
    val reduceMotion = LocalReduceMotion.current
    var showMistakes by rememberSaveable { mutableStateOf(false) }
    QuizCelebration()
    TagCard(Modifier.padding(top = 8.dp)) {
        Text(day.topic, style = type.label, color = colors.inkMuted)
        Text(
            "Đúng ${summary.correct}/${summary.total} câu",
            style = type.title,
            color = colors.ink,
            modifier = Modifier.padding(top = 6.dp).semantics { heading() },
        )
        Text(
            "+${summary.pointsEarned} điểm · ${summary.accuracyPercent}% chính xác",
            style = type.bodyStrong,
            color = colors.greenPen,
            modifier = Modifier.padding(top = 4.dp),
        )
        if (summary.mistakes.isEmpty() && summary.total > 0) {
            Text(
                "Xuất sắc! Bạn trả lời đúng toàn bộ câu hỏi hôm nay.",
                style = type.label,
                color = colors.greenPen,
                modifier = Modifier.padding(top = 6.dp),
            )
        }
    }
    if (summary.mistakes.isNotEmpty()) {
        InkTextButton(
            if (showMistakes) "Ẩn câu sai" else "Xem lại ${summary.mistakes.size} câu sai",
            onClick = { showMistakes = !showMistakes },
        )
        AnimatedVisibility(
            visible = showMistakes,
            enter = if (reduceMotion) EnterTransition.None else expandVertically(),
            exit = if (reduceMotion) ExitTransition.None else shrinkVertically(),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                summary.mistakes.forEach { quiz ->
                    val chosen = optionTextFor(quiz, quiz.userAnswer) ?: (quiz.userAnswer?.name ?: "—")
                    val correctAnswer = optionTextFor(quiz, quiz.answer) ?: quiz.answer.name
                    TagCard(borderColor = colors.outline) {
                        Text(quiz.question, style = type.bodyStrong, color = colors.ink)
                        Text("Bạn chọn: $chosen", style = type.label, color = colors.redPen, modifier = Modifier.padding(top = 4.dp))
                        Text("Đáp án đúng: $correctAnswer", style = type.label, color = colors.greenPen, modifier = Modifier.padding(top = 2.dp))
                        Text(quiz.explanation, style = type.body, color = colors.inkMuted, modifier = Modifier.padding(top = 6.dp))
                    }
                }
            }
        }
    }
    InkButton("Hoàn thành ngày ${day.dayNumber}", onClick = onComplete, enabled = !busy)
    InkTextButton("Về Hôm nay", onClick = onClose)
}
