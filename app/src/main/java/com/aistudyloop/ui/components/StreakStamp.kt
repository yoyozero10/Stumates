package com.aistudyloop.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudyloop.ui.theme.LocalReduceMotion
import com.aistudyloop.ui.theme.NotebookTheme

/**
 * Red-pen stamp showing the study streak. With [animateBump] it is "stamped" again (when the
 * streak has just grown), unless the user reduced motion.
 */
@Composable
fun StreakStamp(streak: Int, modifier: Modifier = Modifier, animateBump: Boolean = false) {
    val colors = NotebookTheme.colors
    val type = NotebookTheme.type
    val reduceMotion = LocalReduceMotion.current
    val scale = remember { Animatable(1f) }
    LaunchedEffect(animateBump) {
        if (animateBump && !reduceMotion) {
            scale.snapTo(1.25f)
            scale.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMediumLow))
        }
    }
    // Fixed circle that grows with the system font (capped) so the sp text inside always fits.
    val diameter = 72.dp * LocalDensity.current.fontScale.coerceIn(1f, 1.8f)
    val description = if (streak > 0) "Chuỗi $streak ngày liên tục" else "Chưa có chuỗi ngày học"
    Box(
        modifier
            .size(diameter)
            .graphicsLayer { scaleX = scale.value; scaleY = scale.value; rotationZ = 6f }
            .clearAndSetSemantics { contentDescription = description }
            .drawBehind {
                val width = 2.dp.toPx()
                val dash = if (streak > 0) null else PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx()))
                drawCircle(colors.paper)
                drawCircle(colors.redPen, radius = size.minDimension / 2 - width, style = Stroke(width, pathEffect = dash))
            }
            .padding(10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (streak > 0) {
                Text("$streak", style = type.title.copy(fontSize = 24.sp, lineHeight = 26.sp), color = colors.redPen)
                Text("ngày\nliên tục", style = type.eyebrow.copy(fontSize = 9.5.sp, lineHeight = 11.sp, letterSpacing = 0.sp), color = colors.redPen, textAlign = TextAlign.Center)
            } else {
                Text("Bắt đầu\nhôm nay", style = type.eyebrow.copy(fontSize = 10.sp, lineHeight = 12.sp, letterSpacing = 0.sp), color = colors.redPen, textAlign = TextAlign.Center)
            }
        }
    }
}
