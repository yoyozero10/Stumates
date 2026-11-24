package com.aistudyloop.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun QuizScreen(question: String, options: List<String>, feedback: Feedback?, enabled: Boolean, onAnswer: (String) -> Unit, onNext: () -> Unit) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text(text = question, style = MaterialTheme.typography.headlineMedium)
        options.forEachIndexed { index, option ->
            Button(enabled = enabled, onClick = { onAnswer(('A' + index).toString()) }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                Text(option)
            }
        }
        AnimatedVisibility(visible = feedback != null) { feedback?.let { result ->
            val color = if (result.quiz.isCorrect == true) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer
            Surface(color = color, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite }) {
                Column(Modifier.padding(16.dp)) {
                    Text("Bạn chọn ${result.quiz.userAnswer} • Đáp án ${result.quiz.answer}")
                    Text(result.text)
                    if (result.loading) Text("Đang lấy giải thích AI…")
                    Button(onClick = onNext) { Text("Tiếp tục") }
                }
            }
        } }
    }
}
