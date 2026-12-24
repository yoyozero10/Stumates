package com.aistudyloop.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aistudyloop.domain.model.StudyProgress
import com.aistudyloop.ui.theme.NotebookTheme

@Composable
fun CourseBanner(progress: StudyProgress) {
    val goal = progress.goal ?: return
    val type = NotebookTheme.type
    val fraction = progress.completedDays.toFloat() / progress.days.size.coerceAtLeast(1)
    val background = Brush.linearGradient(listOf(Color(0xFF38258C), Color(0xFF6746D9), Color(0xFF997AFA)))
    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp)).background(background)) {
        Summit(Modifier.align(Alignment.BottomEnd).fillMaxWidth(0.47f).height(155.dp))
        Column(
            Modifier.fillMaxWidth().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("MỤC TIÊU", style = type.eyebrow, color = Color(0xFFE4DCFF))
            Text(
                goal.aim, style = type.title, color = Color.White, maxLines = 3,
                overflow = TextOverflow.Ellipsis, modifier = Modifier.fillMaxWidth(0.66f),
            )
            Text("${progress.completedDays}/${progress.days.size} bài hoàn thành",
                style = type.label, color = Color.White, modifier = Modifier.fillMaxWidth(0.64f))
            Box(
                Modifier.fillMaxWidth(0.55f).height(7.dp).clip(RoundedCornerShape(8.dp))
                    .background(Color.White.copy(alpha = 0.25f))
                    .semantics { progressBarRangeInfo = ProgressBarRangeInfo(fraction, 0f..1f) },
            ) {
                Box(Modifier.fillMaxWidth(fraction).fillMaxHeight().background(Color(0xFF88F2D1)))
            }
        }
    }
}

@Composable
private fun Summit(modifier: Modifier) {
    Canvas(modifier) {
        withTransform({ scale(size.width / 170f, size.height / 155f, Offset.Zero) }) {
            drawCircle(Color(0x25FFFFFF), 43f, Offset(120f, 70f))
            drawCircle(Color(0xFFFFCC87), 32f, Offset(120f, 70f))
            for (point in listOf(Offset(58f, 36f), Offset(145f, 20f), Offset(27f, 80f))) {
                drawLine(Color.White, point - Offset(0f, 4f), point + Offset(0f, 4f), 1.6f)
                drawLine(Color.White, point - Offset(3f, 0f), point + Offset(3f, 0f), 1.6f)
            }
            drawPath(Path().apply {
                moveTo(0f, 155f)
                lineTo(49f, 88f)
                lineTo(76f, 112f)
                lineTo(147f, 68f)
                lineTo(170f, 87f)
                lineTo(170f, 155f)
                close()
            }, Color(0xFFAFA0FF))
            drawLine(Color.White, Offset(99f, 67f), Offset(99f, 21f), 2.6f)
            drawPath(Path().apply {
                moveTo(100f, 21f)
                lineTo(128f, 30f)
                lineTo(100f, 39f)
                close()
            }, Color(0xFF84F2CC))
            drawPath(Path().apply {
                moveTo(10f, 155f)
                lineTo(99f, 58f)
                lineTo(170f, 133f)
                lineTo(170f, 155f)
                close()
            }, Color(0xFF7760D8))
            drawPath(Path().apply {
                moveTo(99f, 58f)
                lineTo(170f, 133f)
                lineTo(170f, 155f)
                lineTo(68f, 155f)
                close()
            }, Color(0xFF45379F))
            drawPath(Path().apply {
                moveTo(71f, 89f)
                lineTo(99f, 58f)
                lineTo(127f, 88f)
                lineTo(108f, 81f)
                lineTo(100f, 91f)
                lineTo(91f, 80f)
                close()
            }, Color(0xFFF7F4FF))
            drawPath(Path().apply {
                moveTo(0f, 155f)
                cubicTo(38f, 121f, 66f, 113f, 103f, 133f)
                cubicTo(136f, 118f, 143f, 98f, 170f, 106f)
                lineTo(170f, 155f)
                close()
            }, Color(0xFF312773))
        }
    }
}
