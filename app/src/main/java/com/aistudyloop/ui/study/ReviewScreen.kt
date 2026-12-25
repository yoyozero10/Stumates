package com.aistudyloop.ui.study

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.aistudyloop.domain.model.AnswerLabel
import com.aistudyloop.domain.model.Quiz
import com.aistudyloop.domain.model.StudyProgress
import com.aistudyloop.ui.components.*
import com.aistudyloop.ui.quiz.Feedback
import com.aistudyloop.ui.quiz.QuizProgress
import com.aistudyloop.ui.quiz.QuizScreen
import com.aistudyloop.ui.theme.LocalReduceMotion
import com.aistudyloop.ui.theme.NotebookTheme

enum class ReviewMode(val label: String, val icon: ImageVector) {
    Cards("Thẻ nhớ", NotebookIcons.Cards),
    Mistakes("Câu sai", NotebookIcons.Retry),
    Practice("Luyện tập", NotebookIcons.Bolt),
    Library("Thư viện", NotebookIcons.Book),
}

@Composable
private fun ReviewIcon(mode: ReviewMode) {
    val colors = NotebookTheme.colors
    val tint = when (mode) {
        ReviewMode.Cards -> colors.accent
        ReviewMode.Mistakes -> colors.redPen
        ReviewMode.Practice -> if (colors.isDark) Color(0xFFFFCA72) else Color(0xFF9B5300)
        ReviewMode.Library -> colors.greenPen
    }
    Box(
        Modifier.size(46.dp).background(tint.copy(alpha = if (colors.isDark) 0.18f else 0.11f), RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(mode.icon, null, tint = tint, modifier = Modifier.size(24.dp))
    }
}

@Composable
fun ReviewShortcuts(onSelect: (ReviewMode) -> Unit) {
    val colors = NotebookTheme.colors
    val columns = if (isLargeFontScale()) 2 else 4
    Column(Modifier.fillMaxWidth().background(colors.card, TagShape).padding(6.dp)) {
        ReviewMode.entries.chunked(columns).forEach { modes ->
            Row(Modifier.fillMaxWidth()) {
                modes.forEach { mode ->
                    Column(
                        Modifier.weight(1f).clip(RoundedCornerShape(14.dp))
                            .clickable(role = Role.Button) { onSelect(mode) }.padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        ReviewIcon(mode)
                        Text(mode.label, style = NotebookTheme.type.label, color = colors.ink, textAlign = TextAlign.Center)
                    }
                }
            }
        }
    }
}

@Composable
fun ReviewScreen(progress: StudyProgress, mode: ReviewMode?, onSelect: (ReviewMode?) -> Unit) {
    val colors = NotebookTheme.colors
    val type = NotebookTheme.type
    val answered = remember(progress.quizzes) { progress.quizzes.filter { it.isAnswered } }
    val mistakes = remember(answered) { answered.filter { it.isCorrect == false } }
    val lessons = remember(progress.days) {
        val active = progress.activeDay
        progress.days.filter { it.isCompleted || it == active }
    }
    var detail by rememberSaveable { mutableStateOf<Int?>(null) }
    BackHandler(enabled = mode != null) { onSelect(null) }
    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(mode?.label ?: "Ôn tập", style = type.display, color = colors.ink,
                modifier = Modifier.weight(1f).semantics { heading() })
            if (mode != null) InkTextButton("Quay lại", onClick = { onSelect(null) })
        }
        when (mode) {
            null -> LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item { Text("Ôn lại kiến thức từ ${progress.goal?.aim.orEmpty()}", style = type.body, color = colors.inkMuted) }
                items(ReviewMode.entries) { item ->
                    val description = when (item) {
                        ReviewMode.Cards -> if (answered.isEmpty()) "Trả lời câu hỏi đầu tiên để mở thẻ" else "Lật ${answered.size} thẻ để xem đáp án"
                        ReviewMode.Mistakes -> if (mistakes.isEmpty()) "Chưa có câu sai" else "Làm lại ${mistakes.size} câu đã trả lời sai"
                        ReviewMode.Practice -> if (answered.isEmpty()) "Luyện lại sau khi làm bài" else "Luyện lại ${answered.size} câu đã làm"
                        ReviewMode.Library -> "Tìm trong ${lessons.size} bài đã mở"
                    }
                    TagCard(Modifier.clip(TagShape).clickable(role = Role.Button) { onSelect(item) }) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            ReviewIcon(item)
                            Column(Modifier.weight(1f)) {
                                Text(item.label, style = type.bodyStrong, color = colors.ink)
                                Text(description, style = type.label, color = colors.inkMuted)
                            }
                            Icon(NotebookIcons.Arrow, null, tint = colors.accent, modifier = Modifier.size(18.dp))
                        }
                    }
                }
                val recent = lessons.lastOrNull { it.isCompleted }
                if (recent != null) {
                    item { Text("Bài gần đây", style = type.bodyStrong, color = colors.ink, modifier = Modifier.semantics { heading() }) }
                    item {
                        TagCard(Modifier.clip(TagShape).clickable(role = Role.Button) { detail = recent.dayNumber }) {
                            Text("Ngày ${recent.dayNumber} · Đã xong", style = type.label, color = colors.greenPen)
                            Text(recent.topic, style = type.bodyStrong, color = colors.ink)
                            Text(recent.summary, style = type.body, color = colors.inkMuted, maxLines = 2,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                            Text("Xem lại bài →", style = type.label, color = colors.accent)
                        }
                    }
                }
            }
            ReviewMode.Library -> {
                var query by rememberSaveable { mutableStateOf("") }
                LineField(query, { query = it }, "Tìm tên bài hoặc nội dung")
                val matches = lessons.filter { it.topic.contains(query.trim(), true) || it.summary.contains(query.trim(), true) }
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (matches.isEmpty()) item { Text("Không tìm thấy bài phù hợp.", color = colors.inkMuted, style = type.body) }
                    items(matches, key = { it.dayNumber }) { day ->
                        TagCard(Modifier.clip(TagShape).clickable(role = Role.Button) { detail = day.dayNumber }) {
                            Text("Ngày ${day.dayNumber} · ${if (day.isCompleted) "Đã xong" else "Đang học"}", color = colors.accent, style = type.label)
                            Text(day.topic, color = colors.ink, style = type.bodyStrong)
                        }
                    }
                }
            }
            else -> key(mode) {
                val questions = if (mode == ReviewMode.Mistakes) mistakes else answered
                if (questions.isEmpty()) {
                    TagCard {
                        Text(if (answered.isEmpty()) "Hãy trả lời một câu quiz để bắt đầu ôn tập." else "Bạn đã trả lời đúng tất cả các câu đã làm.",
                            style = type.body, color = colors.ink)
                    }
                    InkButton("Về mục ôn tập", onClick = { onSelect(null) })
                } else if (mode == ReviewMode.Cards) Flashcards(questions)
                else PracticeSession(questions)
            }
        }
    }
    lessons.firstOrNull { it.dayNumber == detail }?.let { day ->
        DayDetailSheet(day, progress.quizzesFor(day.dayNumber)) { detail = null }
    }
}

@Composable
private fun Flashcards(questions: List<Quiz>) {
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

/** Practice is local to this visit. Only the daily quiz writes to Room. */
@Composable
private fun PracticeSession(questions: List<Quiz>) {
    val type = NotebookTheme.type
    val colors = NotebookTheme.colors
    var index by rememberSaveable { mutableIntStateOf(0) }
    var correct by rememberSaveable { mutableIntStateOf(0) }
    if (index == questions.size) {
        TagCard {
            Text("Đúng $correct/${questions.size} câu", style = type.title, color = colors.ink)
            Text("Đã hoàn thành lượt ôn tập.", style = type.body, color = colors.inkMuted)
        }
        InkButton("Luyện lại", onClick = { index = 0; correct = 0 })
        return
    }
    val currentIndex = index
    val quiz = questions[currentIndex]
    key(quiz.id) {
        var choice by rememberSaveable { mutableStateOf<AnswerLabel?>(null) }
        val feedback = choice?.let {
            val text = if (it == quiz.answer) "Chính xác! ${quiz.explanation}" else quiz.explanation
            Feedback(quiz.copy(userAnswer = it), text)
        }
        Text("Câu ${index + 1}/${questions.size} · Luyện tập không tính điểm", style = type.label, color = colors.inkMuted)
        QuizProgress(index + if (choice == null) 0 else 1, questions.size)
        Column(Modifier.verticalScroll(rememberScrollState())) {
            QuizScreen(quiz.question, quiz.options, feedback, enabled = choice == null,
                onAnswer = { choice = AnswerLabel.valueOf(it) },
                onNext = {
                    if (index == currentIndex) {
                        if (choice == quiz.answer) correct++
                        index++
                    }
                })
        }
    }
}
