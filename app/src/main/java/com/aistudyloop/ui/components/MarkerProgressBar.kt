package com.aistudyloop.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.aistudyloop.ui.theme.LocalReduceMotion
import com.aistudyloop.ui.theme.NotebookTheme

/** Determinate progress: a highlighter stroke filling a ruled line from 0 to [progress] (clamped to 0..1). */
@Composable
fun MarkerProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
) {
    val colors = NotebookTheme.colors
    val reduceMotion = LocalReduceMotion.current
    val clamped = progress.coerceIn(0f, 1f)
    val animated by animateFloatAsState(
        targetValue = clamped,
        animationSpec = tween(durationMillis = if (reduceMotion) 0 else 250),
        label = "marker-progress",
    )
    val fraction = if (reduceMotion) clamped else animated
    Box(
        modifier.fillMaxWidth()
            .height(4.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(colors.gridLine)
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(clamped, 0f..1f)
                if (contentDescription != null) this.contentDescription = contentDescription
            }
            .drawBehind {
                if (fraction > 0f) drawRect(colors.marker, Offset.Zero, Size(size.width * fraction, size.height))
            },
    )
}

/** Indeterminate progress: a highlighter stroke sliding along a ruled line (still when motion is reduced). */
@Composable
fun MarkerProgressBar(modifier: Modifier = Modifier) {
    val colors = NotebookTheme.colors
    val reduceMotion = LocalReduceMotion.current
    val sweep by rememberInfiniteTransition(label = "marker").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing), RepeatMode.Restart),
        label = "sweep",
    )
    Box(
        modifier.fillMaxWidth()
            .height(4.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(colors.gridLine)
            .semantics { progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate }
            .drawBehind {
                val width = size.width * 0.35f
                val start = if (reduceMotion) 0f else (size.width + width) * sweep - width
                drawRect(colors.marker, Offset(start, 0f), Size(width, size.height))
            },
    )
}
