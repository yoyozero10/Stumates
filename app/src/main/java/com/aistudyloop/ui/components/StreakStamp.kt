package com.aistudyloop.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.aistudyloop.ui.theme.LocalReduceMotion
import com.aistudyloop.ui.theme.NotebookTheme

@Composable
fun StreakStamp(streak: Int, modifier: Modifier = Modifier, animateBump: Boolean = false) {
    val colors = NotebookTheme.colors
    val reduced = LocalReduceMotion.current
    val scale = remember { Animatable(1f) }
    LaunchedEffect(animateBump, reduced) {
        if (animateBump && !reduced) {
            scale.snapTo(1.14f)
            scale.animateTo(1f, spring(dampingRatio = 0.48f))
        } else scale.snapTo(1f)
    }
    Row(
        modifier.graphicsLayer { scaleX = scale.value; scaleY = scale.value }
            .background(colors.card, CircleShape).padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(NotebookIcons.Flame, "Chuỗi ngày học", tint = colors.redPen, modifier = Modifier.size(18.dp))
        Text("$streak ngày", style = NotebookTheme.type.label, color = colors.ink)
    }
}
