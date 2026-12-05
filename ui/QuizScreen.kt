package com.aistudyloop.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * One quiz question with A–D options. All state arrives through parameters: the component
 * never calls the network, writes Room, computes scores or navigates on its own.
 */
@Composable
fun QuizScreen(question: String, options: List<String>, feedback: Feedback?, enabled: Boolean, onAnswer: (String) -> Unit, onNext: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(question, style = MaterialTheme.typography.titleLarge)
        options.forEachIndexed { index, option ->
            val letter = ('A' + index).toString()
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth()
                    // Min 48 dp touch target; clickable merges descendant texts, so TalkBack
                    // announces "A. <option text>" in one go.
                    .heightIn(min = 48.dp)
                    .clickable(enabled = enabled) { onAnswer(letter) }
            ) {
                Text(option, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp))
            }
        }
        // The feedback card only exists once an answer exists, so the correct answer is
        // never revealed before the learner has answered.
        AnimatedVisibility(visible = feedback != null) { feedback?.let { result -> QuizFeedbackCard(result, onNext) } }
    }
}
