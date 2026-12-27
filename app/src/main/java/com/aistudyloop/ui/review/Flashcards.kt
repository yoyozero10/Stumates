package com.aistudyloop.ui.review

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.aistudyloop.domain.model.Quiz
import com.aistudyloop.ui.components.*
import com.aistudyloop.ui.quiz.QuizProgress
import com.aistudyloop.ui.theme.LocalReduceMotion
import com.aistudyloop.ui.theme.NotebookTheme

/** Flips through [questions] one card at a time. */
@Composable
internal fun Flashcards(questions: List<Quiz>) {
    val type = NotebookTheme.type
    val colors = NotebookTheme.colors
    var index by rememberSaveable { mutableIntStateOf(0) }
    val quiz = questions[index]
    var revealed by rememberSaveable(quiz.id) { mutableStateOf(false) }
    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Thẻ ${index + 1}/${questions.size} · Ngày ${quiz.dayNumber}", style = type.label, color = colors.inkMuted)
        QuizProgress(index + 1, questions.size)
        val flip = if (revealed) "Xem câu hỏi" else "Lật thẻ"
        Column(
            Modifier.fillMaxWidth().clip(TagShape).background(colors.highlight)
                .clickable(role = Role.Button, onClickLabel = flip) { revealed = !revealed }
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Text(if (revealed) "ĐÁP ÁN" else "CÂU HỎI", style = type.eyebrow, color = colors.accent)
            Crossfade(revealed, animationSpec = if (LocalReduceMotion.current) snap() else tween(200), label = "Flashcard") { back ->
                Column(Modifier.heightIn(min = 136.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(if (back) quiz.options[quiz.answer.ordinal] else quiz.question, style = type.question, color = colors.ink)
                    if (back) Text(quiz.explanation, style = type.body, color = colors.ink)
                }
            }
            Text(flip, style = type.bodyStrong, color = colors.accent)
        }
        if (questions.size > 1) {
            InkButton(if (index == questions.lastIndex) "Về thẻ đầu" else "Thẻ tiếp theo",
                onClick = { index = (index + 1) % questions.size })
            if (index > 0) InkTextButton("Thẻ trước", onClick = { index-- })
        }
    }
}
