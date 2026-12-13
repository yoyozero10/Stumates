package com.aistudyloop.ui.quiz

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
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
    val scheme = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(question, style = MaterialTheme.typography.titleLarge)
        options.take(4).forEachIndexed { index, option ->
            val letter = ('A' + index).toString()
            val displayOption = if (option.trimStart().startsWith("$letter.", ignoreCase = true)) option else "$letter. $option"
            val quiz = feedback?.quiz
            // Text labels distinguish "Bạn chọn" and "Đáp án đúng"; color and border are secondary cues.
            val isUser = quiz?.userAnswer?.name == letter
            val isAnswer = quiz?.answer?.name == letter
            val marker = listOfNotNull(
                if (isUser) "Bạn chọn" else null,
                if (isAnswer) "Đáp án đúng" else null
            ).joinToString(" • ")
            val color = when {
                isAnswer -> scheme.primaryContainer
                isUser -> scheme.errorContainer
                else -> scheme.surfaceVariant
            }
            val content = when {
                isAnswer -> scheme.onPrimaryContainer
                isUser -> scheme.onErrorContainer
                else -> scheme.onSurfaceVariant
            }
            val border = if (isAnswer || isUser) BorderStroke(1.5.dp, content.copy(alpha = 0.6f)) else null
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = color,
                contentColor = content,
                border = border,
                modifier = Modifier.fillMaxWidth()
                    // Min 48 dp touch target; clickable merges descendant texts with Role.Button so
                    // TalkBack announces "A. <option text>" and any status marker in one focus block.
                    .heightIn(min = 48.dp)
                    .clickable(
                        enabled = canAnswer,
                        onClickLabel = "Chọn đáp án $letter",
                        role = Role.Button
                    ) {
                        if (canAnswer && submitted.compareAndSet(false, true)) onAnswer(letter)
                    }
            ) {
                Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(displayOption, style = MaterialTheme.typography.bodyLarge)
                    if (marker.isNotEmpty()) Text(marker, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
        // The feedback card only exists once an answer exists, so the correct answer is
        // never revealed before the learner has answered.
        AnimatedVisibility(visible = feedback != null) { feedback?.let { result -> QuizFeedbackCard(result, onNext) } }
    }
}
