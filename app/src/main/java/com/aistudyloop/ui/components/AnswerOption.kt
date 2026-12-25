package com.aistudyloop.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.aistudyloop.ui.theme.LocalReduceMotion
import com.aistudyloop.ui.theme.NotebookTheme

enum class AnswerMark { None, Correct, WrongChoice }

private val OptionShape = RoundedCornerShape(18.dp)

/**
 * One quiz answer. The letter sits in a tick box; the result is told by text labels
 * ("Đáp án đúng", "Bạn chọn"), with border, fill and the red-pen circle as extra cues.
 */
@Composable
fun AnswerOption(
    letter: Char,
    text: String,
    mark: AnswerMark,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    chosen: Boolean = mark == AnswerMark.WrongChoice,
    isSelected: Boolean = false,
) {
    val colors = NotebookTheme.colors
    val type = NotebookTheme.type
    val reduceMotion = LocalReduceMotion.current
    val scale = remember { Animatable(1f) }
    LaunchedEffect(mark, isSelected, reduceMotion) {
        scale.snapTo(if (!reduceMotion && (isSelected || mark != AnswerMark.None)) 0.96f else 1f)
        if (!reduceMotion) scale.animateTo(1f, spring(dampingRatio = 0.52f))
    }
    val (border, width, fill) = when (mark) {
        AnswerMark.None -> if (isSelected) Triple(colors.accent, 2.dp, colors.highlight) else Triple(colors.outline, 1.dp, colors.card)
        AnswerMark.Correct -> Triple(colors.greenPen, 2.dp, colors.correctFill)
        AnswerMark.WrongChoice -> Triple(colors.redPen, 2.dp, colors.redPen.copy(alpha = 0.08f))
    }
    Row(
        modifier.fillMaxWidth()
            .graphicsLayer { scaleX = scale.value; scaleY = scale.value }
            .heightIn(min = 48.dp)
            .clip(OptionShape)
            .background(fill)
            .border(width, border, OptionShape)
            .clickable(enabled = enabled, onClickLabel = "Chọn đáp án $letter", role = Role.Button, onClick = onClick)
            .semantics { if (mark == AnswerMark.None) selected = isSelected }
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) {
            when (mark) {
                AnswerMark.Correct -> TickBox(TickState.CheckedGreen)
                AnswerMark.WrongChoice -> {
                    TickBox(TickState.Letter, letter, color = colors.redPen)
                    RedPenCircle(Modifier.size(40.dp))
                }
                AnswerMark.None -> TickBox(TickState.Letter, letter, color = if (isSelected) colors.accent else colors.inkMuted)
            }
        }
        Column(Modifier.weight(1f)) {
            Text(text.withoutLetterPrefix(letter), style = type.body, color = colors.ink)
            when (mark) {
                AnswerMark.Correct -> Text(if (chosen) "$letter · Đáp án đúng · Bạn chọn" else "$letter · Đáp án đúng", style = type.label, color = colors.greenPen)
                AnswerMark.WrongChoice -> Text("Bạn chọn", style = type.label, color = colors.redPen)
                AnswerMark.None -> if (isSelected) Text("Đang chọn", style = type.label, color = colors.ink) else Unit
            }
        }
    }
}

/** Options are stored as "A. text"; the letter is already shown in the tick box. */
private fun String.withoutLetterPrefix(letter: Char): String {
    val trimmed = trimStart()
    return if (trimmed.length > 1 && trimmed[0].equals(letter, ignoreCase = true) && trimmed[1] == '.') trimmed.drop(2).trimStart() else this
}

/** Hand-drawn red loop, drawn in over 350ms (instantly when motion is reduced). */
@Composable
fun RedPenCircle(modifier: Modifier = Modifier) {
    val colors = NotebookTheme.colors
    val reduceMotion = LocalReduceMotion.current
    val progress = remember { Animatable(if (reduceMotion) 1f else 0f) }
    LaunchedEffect(reduceMotion) {
        if (reduceMotion) progress.snapTo(1f) else progress.animateTo(1f, tween(350))
    }
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val loop = Path().apply {
            moveTo(0.22f * w, 0.7f * h)
            cubicTo(0.02f * w, 0.4f * h, 0.3f * w, 0.05f * h, 0.62f * w, 0.1f * h)
            cubicTo(0.95f * w, 0.16f * h, 1f * w, 0.62f * h, 0.74f * w, 0.84f * h)
            cubicTo(0.48f * w, 1.02f * h, 0.08f * w, 0.92f * h, 0.14f * w, 0.52f * h)
        }
        val measure = PathMeasure().apply { setPath(loop, false) }
        val drawn = Path()
        measure.getSegment(0f, measure.length * progress.value, drawn, true)
        drawPath(drawn, colors.redPen, style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round))
    }
}
