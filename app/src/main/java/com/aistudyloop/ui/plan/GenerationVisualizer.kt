package com.aistudyloop.ui.plan

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudyloop.domain.model.GenerationProgress
import com.aistudyloop.domain.model.GenerationStage
import com.aistudyloop.ui.components.MarkerProgressBar
import com.aistudyloop.ui.components.NotebookIcons
import com.aistudyloop.ui.components.TagCard
import com.aistudyloop.ui.theme.LocalReduceMotion
import com.aistudyloop.ui.theme.NotebookTheme
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

/** Visualizes the live multi-stage AI roadmap generation process while chunks stream in. */
@Composable
fun GenerationVisualizer(
    goal: String,
    progress: GenerationProgress,
    modifier: Modifier = Modifier,
) {
    val colors = NotebookTheme.colors
    val type = NotebookTheme.type
    val reduceMotion = LocalReduceMotion.current
    var elapsedSeconds by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            elapsedSeconds++
        }
    }
    val pulse by rememberInfiniteTransition(label = "gen-pulse").animateFloat(
        initialValue = if (reduceMotion) 1f else 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "pulse",
    )

    val percent = (progress.barFraction * 100f).roundToInt().coerceIn(0, 100)
    val statusLine = when (progress.stage) {
        GenerationStage.Connecting -> "Đang kết nối tới máy chủ AI…"
        GenerationStage.Outline ->
            if (progress.totalDays > 0) "Đang lập dàn ý tổng thể cho ${progress.totalDays} ngày…"
            else "Đang chọn số ngày và lập dàn ý tổng thể…"
        GenerationStage.WritingDays ->
            if (progress.completedDays > 0 && progress.totalDays > 0)
                "Đã soạn xong ${progress.completedDays}/${progress.totalDays} ngày"
            else "Đang soạn bài học & câu hỏi song song…"
        GenerationStage.Finalizing -> "Đang kiểm tra và lưu vào sổ học…"
    }

    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(colors.highlight),
                contentAlignment = Alignment.Center,
            ) {
                Icon(NotebookIcons.Bolt, null, tint = colors.accent, modifier = Modifier.size(22.dp).alpha(pulse))
            }
            Column(Modifier.weight(1f)) {
                Text("AI ĐANG TẠO LỘ TRÌNH", style = type.eyebrow, color = colors.accent)
                Text(
                    goal.ifBlank { "Mục tiêu học tập" },
                    style = type.title.copy(fontSize = 22.sp, lineHeight = 28.sp),
                    color = colors.ink,
                    modifier = Modifier.semantics { heading() },
                )
            }
            Box(
                Modifier.clip(RoundedCornerShape(10.dp)).background(colors.highlight).padding(horizontal = 10.dp, vertical = 6.dp),
            ) {
                Text(formatElapsed(elapsedSeconds), style = type.label, color = colors.accent)
            }
        }

        TagCard {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    statusLine,
                    Modifier.weight(1f).semantics { liveRegion = LiveRegionMode.Polite },
                    style = type.bodyStrong,
                    color = colors.ink,
                )
                Text("$percent%", style = type.bodyStrong, color = colors.accent)
            }
            Spacer(Modifier.size(12.dp))
            MarkerProgressBar(progress = progress.barFraction, contentDescription = "Tiến độ tạo lộ trình $percent%")
            Spacer(Modifier.size(10.dp))
            Text(
                when {
                    progress.totalDays == 0 -> "AI đang phân tích mục tiêu để chọn số ngày và chia cụm 3 ngày chạy song song."
                    progress.totalDays > 3 -> "Hệ thống đang chia thành từng cụm 3 ngày chạy song song để tạo nhanh hơn."
                    else -> "AI đang soạn bài học, bài thực hành và bộ câu hỏi quiz cho từng ngày."
                },
                style = type.label,
                color = colors.inkMuted,
            )
        }

        val outlineDone = progress.topics.isNotEmpty() || progress.stage == GenerationStage.Finalizing ||
            (progress.stage == GenerationStage.WritingDays && progress.totalDays in 1..3)
        val writingDone = progress.stage == GenerationStage.Finalizing
        TagCard {
            Text("TIẾN TRÌNH XỬ LÝ", style = type.eyebrow, color = colors.inkMuted)
            Spacer(Modifier.size(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                StageRow(
                    title = "Lập dàn ý tổng thể",
                    detail = if (outlineDone) "${progress.totalDays} chủ đề đã sẵn sàng" else "Sắp xếp kiến thức từ nền tảng đến nâng cao",
                    done = outlineDone,
                    active = progress.stage == GenerationStage.Connecting || progress.stage == GenerationStage.Outline,
                    pulse = pulse,
                )
                StageRow(
                    title = "Soạn bài học & quiz song song",
                    detail = when {
                        writingDone -> "Hoàn tất ${progress.totalDays}/${progress.totalDays} ngày"
                        progress.completedDays > 0 -> "Đã xong ${progress.completedDays}/${progress.totalDays} ngày"
                        else -> "Đang viết mục tiêu, bài tập và câu hỏi quiz phù hợp từng ngày"
                    },
                    done = writingDone,
                    active = progress.stage == GenerationStage.WritingDays,
                    pulse = pulse,
                )
                StageRow(
                    title = "Kiểm tra & lưu lộ trình",
                    detail = "Xác thực đủ ngày, đáp án và lưu vào máy",
                    done = false,
                    active = progress.stage == GenerationStage.Finalizing,
                    pulse = pulse,
                )
            }
        }

        if (progress.topics.isNotEmpty()) {
            TagCard {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("CÁC NGÀY ĐANG ĐƯỢC SOẠN", style = type.eyebrow, color = colors.inkMuted, modifier = Modifier.weight(1f))
                    Text("${progress.doneDayNumbers.size}/${progress.topics.size}", style = type.label, color = colors.accent)
                }
                Spacer(Modifier.size(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    progress.topics.forEachIndexed { index, topic ->
                        val dayNumber = index + 1
                        val done = dayNumber in progress.doneDayNumbers || progress.stage == GenerationStage.Finalizing
                        DayGenerationRow(dayNumber = dayNumber, topic = topic, done = done, pulse = pulse)
                    }
                }
            }
        }
    }
}

@Composable
private fun StageRow(title: String, detail: String, done: Boolean, active: Boolean, pulse: Float) {
    val colors = NotebookTheme.colors
    val type = NotebookTheme.type
    val bg by animateColorAsState(
        when {
            done -> colors.correctFill
            active -> colors.highlight
            else -> colors.paper
        },
        label = "stage-bg",
    )
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
            Modifier.size(28.dp).clip(CircleShape).background(bg),
            contentAlignment = Alignment.Center,
        ) {
            when {
                done -> Icon(NotebookIcons.Check, null, tint = colors.greenPen, modifier = Modifier.size(15.dp))
                active -> Box(Modifier.size(10.dp).alpha(pulse).clip(CircleShape).background(colors.accent))
                else -> Box(Modifier.size(7.dp).clip(CircleShape).background(colors.outline))
            }
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = type.bodyStrong, color = if (done || active) colors.ink else colors.inkMuted)
            Text(detail, style = type.label, color = colors.inkMuted)
        }
    }
}

@Composable
private fun DayGenerationRow(dayNumber: Int, topic: String, done: Boolean, pulse: Float) {
    val colors = NotebookTheme.colors
    val type = NotebookTheme.type
    val badgeBg by animateColorAsState(if (done) colors.correctFill else colors.highlight, label = "day-bg")
    Row(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, if (done) colors.correctFill else colors.gridLine, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            Modifier.size(26.dp).clip(CircleShape).background(badgeBg),
            contentAlignment = Alignment.Center,
        ) {
            if (done) {
                Icon(NotebookIcons.Check, null, tint = colors.greenPen, modifier = Modifier.size(14.dp))
            } else {
                Text("$dayNumber", style = type.label, color = colors.accent, modifier = Modifier.alpha(pulse))
            }
        }
        Text("Ngày $dayNumber · $topic", Modifier.weight(1f), style = type.body, color = colors.ink)
        Text(
            if (done) "Xong" else "Đang soạn…",
            style = type.label,
            color = if (done) colors.greenPen else colors.inkMuted,
        )
    }
}

internal fun formatElapsed(seconds: Int): String = "%02d:%02d".format(seconds / 60, seconds % 60)
