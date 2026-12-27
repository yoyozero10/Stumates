package com.aistudyloop.ui.review

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.aistudyloop.domain.model.StudyProgress
import com.aistudyloop.ui.common.DayDetailSheet
import com.aistudyloop.ui.components.*
import com.aistudyloop.ui.theme.NotebookTheme

/** Review tab: the list of modes when [mode] is null, otherwise that mode. */
@Composable
fun ReviewScreen(progress: StudyProgress, mode: ReviewMode?, onSelect: (ReviewMode?) -> Unit) {
    val colors = NotebookTheme.colors
    val type = NotebookTheme.type
    val content = remember(progress) { reviewContent(progress) }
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
                    TagCard(Modifier.clip(TagShape).clickable(role = Role.Button) { onSelect(item) }) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            ReviewIcon(item)
                            Column(Modifier.weight(1f)) {
                                Text(item.label, style = type.bodyStrong, color = colors.ink)
                                Text(content.description(item), style = type.label, color = colors.inkMuted)
                            }
                            Icon(NotebookIcons.Arrow, null, tint = colors.accent, modifier = Modifier.size(18.dp))
                        }
                    }
                }
                val recent = content.recentLesson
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
                val matches = content.searchLessons(query)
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
                val questions = content.questionsFor(mode)
                if (questions.isEmpty()) {
                    TagCard {
                        Text(if (content.answered.isEmpty()) "Hãy trả lời một câu quiz để bắt đầu ôn tập." else "Bạn đã trả lời đúng tất cả các câu đã làm.",
                            style = type.body, color = colors.ink)
                    }
                    InkButton("Về mục ôn tập", onClick = { onSelect(null) })
                } else if (mode == ReviewMode.Cards) Flashcards(questions)
                else PracticeSession(questions)
            }
        }
    }
    content.lessons.firstOrNull { it.dayNumber == detail }?.let { day ->
        DayDetailSheet(day, progress.quizzesFor(day.dayNumber)) { detail = null }
    }
}
