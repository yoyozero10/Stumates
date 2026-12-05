package com.aistudyloop.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/**
 * Feedback card shown after a quiz has been answered. Points and explanations arrive from
 * the app via [result]; the component never computes scores or calls the network.
 * "Tiếp tục" only invokes [onNext].
 */
@Composable
fun QuizFeedbackCard(result: Feedback, onNext: () -> Unit) {
    val correct = result.quiz.isCorrect == true
    val scheme = MaterialTheme.colorScheme
    // Polite live region: TalkBack re-announces when the AI explanation replaces the stored one.
    Surface(
        color = if (correct) scheme.primaryContainer else scheme.errorContainer,
        contentColor = if (correct) scheme.onPrimaryContainer else scheme.onErrorContainer,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite }
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(if (correct) "Chính xác" else "Chưa đúng", style = MaterialTheme.typography.titleMedium)
            // Text-based distinction between the learner's choice and the correct answer.
            Text("Bạn chọn ${result.quiz.userAnswer} • Đáp án đúng ${result.quiz.answer}", style = MaterialTheme.typography.labelLarge)
            // "Chính xác! +10 điểm" when correct (app provided), stored/AI explanation when wrong.
            Text(result.text, style = MaterialTheme.typography.bodyMedium)
            // Loading state has both an icon and readable text for TalkBack.
            if (result.loading) Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                Text("Đang lấy giải thích AI…", style = MaterialTheme.typography.labelMedium)
            }
            // Always actionable, even while the AI explanation is still loading (offline safe).
            Button(onClick = onNext, modifier = Modifier.heightIn(min = 48.dp)) { Text("Tiếp tục") }
        }
    }
}
