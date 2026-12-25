package com.aistudyloop.ui.quiz

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.aistudyloop.ui.components.NotebookIcons
import com.aistudyloop.ui.theme.LocalReduceMotion
import com.aistudyloop.ui.theme.NotebookTheme
import kotlin.math.cos
import kotlin.math.sin

@Composable
internal fun QuizProgress(answered: Int, total: Int, modifier: Modifier = Modifier) {
    val colors = NotebookTheme.colors
    val fraction = answered.toFloat() / total.coerceAtLeast(1)
    val fill by animateFloatAsState(
        fraction,
        animationSpec = if (LocalReduceMotion.current) snap() else tween(320),
        label = "Quiz progress",
    )
    Canvas(
        modifier.fillMaxWidth().height(8.dp)
            .semantics { progressBarRangeInfo = ProgressBarRangeInfo(fraction, 0f..1f) },
    ) {
        val corner = androidx.compose.ui.geometry.CornerRadius(size.height / 2)
        drawRoundRect(colors.gridLine, cornerRadius = corner)
        drawRoundRect(colors.accent, size = Size(size.width * fill, size.height), cornerRadius = corner)
    }
}

/** A short burst of ink marks around the finished-quiz stamp. */
@Composable
internal fun QuizCelebration() {
    val colors = NotebookTheme.colors
    val reduceMotion = LocalReduceMotion.current
    val pop = remember { Animatable(if (reduceMotion) 1f else 0.72f) }
    val burst = remember { Animatable(1f) }
    LaunchedEffect(reduceMotion) {
        if (reduceMotion) pop.snapTo(1f) else pop.animateTo(1f, spring(dampingRatio = 0.45f))
    }
    LaunchedEffect(reduceMotion) {
        if (!reduceMotion) {
            burst.snapTo(0f)
            burst.animateTo(1f, tween(760))
        }
    }
    Box(Modifier.fillMaxWidth().height(122.dp), contentAlignment = Alignment.Center) {
        if (!reduceMotion) Canvas(Modifier.size(width = 240.dp, height = 122.dp)) {
            val progress = burst.value
            val radius = (38f + progress * 58f).dp.toPx()
            val inks = listOf(colors.greenPen, colors.redPen, colors.marker)
            repeat(12) { index ->
                val angle = index * Math.PI / 6.0
                val x = cos(angle).toFloat()
                val y = sin(angle).toFloat()
                val origin = center + Offset(x * radius, y * radius * 0.52f)
                drawLine(
                    inks[index % inks.size], origin, origin + Offset(8.dp.toPx() * x, 8.dp.toPx() * y),
                    strokeWidth = 3.dp.toPx(), alpha = 1f - progress,
                )
            }
        }
        Box(
            Modifier.size(76.dp)
                .graphicsLayer { scaleX = pop.value; scaleY = pop.value }
                .background(colors.correctFill, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(NotebookIcons.Check, contentDescription = null, tint = colors.greenPen, modifier = Modifier.size(40.dp))
        }
    }
}
