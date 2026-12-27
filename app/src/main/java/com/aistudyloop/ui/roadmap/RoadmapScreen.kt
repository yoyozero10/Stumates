package com.aistudyloop.ui.roadmap

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudyloop.domain.model.StudyProgress
import com.aistudyloop.ui.common.DayDetailSheet
import com.aistudyloop.ui.common.DayNode
import com.aistudyloop.ui.common.dayNodes
import com.aistudyloop.ui.components.InkButton
import com.aistudyloop.ui.components.InkTextButton
import com.aistudyloop.ui.theme.NotebookTheme
import java.time.LocalDate

/** Roadmap tab: the whole plan as a timeline; done and current days open a read-only review. */
@Composable
fun RoadmapScreen(progress: StudyProgress, today: LocalDate, canEditGoal: Boolean, onNewGoal: () -> Unit, onContinue: () -> Unit) {
    val colors = NotebookTheme.colors
    val type = NotebookTheme.type
    val nodes = remember(progress, today) { dayNodes(progress, today) }
    var detailDay by rememberSaveable { mutableStateOf<Int?>(null) }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(vertical = 16.dp)) {
        item(key = "header") {
            Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Lộ trình", style = type.title.copy(fontSize = 30.sp, lineHeight = 36.sp), color = colors.ink, modifier = Modifier.semantics { heading() })
                Text("${progress.completedDays}/${progress.days.size} bài hoàn thành · ${progress.goal?.aim.orEmpty()}", style = type.label, color = colors.inkMuted)
                if (progress.isFinished) {
                    Text("Chọn một ngày để ôn lại bài và xem đáp án.", style = type.body, color = colors.ink)
                } else if (progress.isActiveDayUnlocked(today)) {
                    InkButton("Học tiếp · Ngày ${progress.activeDay?.dayNumber}", onClick = onContinue)
                }
            }
        }
        items(nodes, key = { it.day.dayNumber }) { node ->
            val open = if (node is DayNode.Upcoming) null else ({ detailDay = node.day.dayNumber })
            DayPathItem(node, isLast = node == nodes.last(), onClick = open)
        }
        item(key = "new-goal") {
            InkTextButton("Tạo mục tiêu mới", onClick = onNewGoal, enabled = canEditGoal, modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
        }
    }
    detailDay?.let { number ->
        progress.days.firstOrNull { it.dayNumber == number }?.let { day ->
            DayDetailSheet(day, progress.quizzesFor(number), onDismiss = { detailDay = null })
        }
    }
}
