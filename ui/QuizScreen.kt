package com.aistudyloop.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun QuizScreen(question: String, options: List<String>, enabled: Boolean = true, onOptionSelected: (String) -> Unit) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text(text = question, style = MaterialTheme.typography.headlineMedium)
        options.forEachIndexed { index, option ->
            Button(enabled = enabled, onClick = { onOptionSelected(('A' + index).toString()) }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                Text(option)
            }
        }
    }
}
