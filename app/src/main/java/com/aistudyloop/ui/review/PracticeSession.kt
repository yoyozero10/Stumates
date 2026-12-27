package com.aistudyloop.ui.review

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import com.aistudyloop.domain.model.AnswerLabel
import com.aistudyloop.domain.model.Quiz
import com.aistudyloop.ui.components.*
import com.aistudyloop.ui.quiz.QuizProgress
import com.aistudyloop.ui.quiz.QuizScreen
import com.aistudyloop.ui.theme.NotebookTheme

/** Goes through [questions] again; see [PracticeState]. */
@Composable
internal fun PracticeSession(questions: List<Quiz>) {
    val type = NotebookTheme.type
    val colors = NotebookTheme.colors
    val state = rememberSaveable(saver = PracticeState.Saver) { PracticeState() }
    val index = state.index
    if (index == questions.size) {
        TagCard {
            Text("Đúng ${state.correct}/${questions.size} câu", style = type.title, color = colors.ink)
            Text("Đã hoàn thành lượt ôn tập.", style = type.body, color = colors.inkMuted)
        }
        InkButton("Luyện lại", onClick = state::restart)
        return
    }
    val quiz = questions[index]
    key(quiz.id) {
        val answered = state.choice != null
        Text("Câu ${index + 1}/${questions.size} · Luyện tập không tính điểm", style = type.label, color = colors.inkMuted)
        QuizProgress(index + if (answered) 1 else 0, questions.size)
        Column(Modifier.verticalScroll(rememberScrollState())) {
            QuizScreen(quiz.question, quiz.options, state.feedback(quiz), enabled = !answered,
                onAnswer = { state.choose(AnswerLabel.valueOf(it)) },
                onNext = { state.next(index, quiz) })
        }
    }
}
