package com.aistudyloop.ui.quiz

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.aistudyloop.ui.components.AnswerMark
import com.aistudyloop.ui.components.AnswerOption
import com.aistudyloop.ui.theme.NotebookTheme
import java.util.concurrent.atomic.AtomicBoolean

/**
 * One quiz question with A–D options. All state arrives through parameters: the component
 * never calls the network, writes Room, computes scores or navigates on its own.
 * Once feedback exists the options are locked, and an atomic compare-and-set guard makes
 * sure at most one letter is submitted per question.
 */
@Composable
fun QuizScreen(
    question: String,
    options: List<String>,
    feedback: Feedback?,
    enabled: Boolean,
    onAnswer: (String) -> Unit,
    onNext: () -> Unit
) {
    val canAnswer = enabled && feedback == null
    // Atomic compare-and-set blocks duplicate submissions without waiting for a recomposition,
    // so two rapid taps (even on different options) emit at most one letter per question.
    val submitted = remember(question, options) { AtomicBoolean(false) }
    // Allow a retry when a submission was not recorded: busy cleared and still no feedback.
    LaunchedEffect(enabled, feedback) { if (canAnswer) submitted.set(false) }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(question, style = NotebookTheme.type.question, color = NotebookTheme.colors.ink)
        options.take(4).forEachIndexed { index, option ->
            val letter = 'A' + index
            val quiz = feedback?.quiz
            val isAnswer = quiz?.answer?.name == letter.toString()
            val isUser = quiz?.userAnswer?.name == letter.toString()
            val mark = when {
                isAnswer -> AnswerMark.Correct
                isUser -> AnswerMark.WrongChoice
                else -> AnswerMark.None
            }
            AnswerOption(letter, option, mark, enabled = canAnswer, chosen = isUser, onClick = {
                if (canAnswer && submitted.compareAndSet(false, true)) onAnswer(letter.toString())
            })
        }
        // The feedback card only exists once an answer exists, so the correct answer is
        // never revealed before the learner has answered.
        AnimatedVisibility(visible = feedback != null) { feedback?.let { result -> QuizFeedbackCard(result, onNext) } }
    }
}
