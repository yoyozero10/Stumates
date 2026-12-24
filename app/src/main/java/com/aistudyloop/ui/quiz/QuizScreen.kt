package com.aistudyloop.ui.quiz

import android.os.Build
import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import com.aistudyloop.ui.components.AnswerMark
import com.aistudyloop.ui.components.AnswerOption
import com.aistudyloop.ui.components.InkButton
import com.aistudyloop.ui.theme.LocalReduceMotion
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
    val reduceMotion = LocalReduceMotion.current
    val view = LocalView.current
    var selected by rememberSaveable { mutableStateOf<String?>(null) }
    var announced by rememberSaveable { mutableStateOf(feedback != null) }
    val correct = feedback?.quiz?.isCorrect
    LaunchedEffect(correct) {
        if (correct != null && !announced) {
            announced = true
            if (Build.VERSION.SDK_INT >= 30) {
                view.performHapticFeedback(if (correct) HapticFeedbackConstants.CONFIRM else HapticFeedbackConstants.REJECT)
            }
        }
    }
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
            AnswerOption(
                letter, option, mark, enabled = canAnswer, chosen = isUser,
                isSelected = feedback == null && selected == letter.toString(),
                onClick = { selected = letter.toString() },
            )
        }
        if (feedback == null) InkButton("Kiểm tra đáp án", enabled = canAnswer && selected != null, onClick = {
            val answer = selected
            if (canAnswer && answer != null && submitted.compareAndSet(false, true)) onAnswer(answer)
        })
        AnimatedVisibility(
            visible = feedback != null,
            enter = if (reduceMotion) EnterTransition.None else fadeIn() + expandVertically(),
        ) { feedback?.let { result -> QuizFeedbackCard(result, onNext) } }
    }
}
