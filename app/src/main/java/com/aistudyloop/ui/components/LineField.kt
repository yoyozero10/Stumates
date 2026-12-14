package com.aistudyloop.ui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.aistudyloop.ui.theme.NotebookTheme

/** Text field drawn as a ruled notebook line, label above and red-pen error below. */
@Composable
fun LineField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    error: String? = null,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    minLines: Int = 1,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
) {
    val colors = NotebookTheme.colors
    val type = NotebookTheme.type
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    Column(modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = type.label, color = colors.inkMuted)
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            singleLine = singleLine,
            minLines = minLines,
            keyboardOptions = keyboardOptions,
            interactionSource = interaction,
            textStyle = type.body.copy(color = if (enabled) colors.ink else colors.inkMuted),
            cursorBrush = SolidColor(colors.ink),
            modifier = Modifier.fillMaxWidth()
                .heightIn(min = 48.dp)
                .semantics {
                    contentDescription = label
                    if (error != null) error(error)
                }
                .drawBehind {
                    val line = (if (focused) 2.5.dp else 1.5.dp).toPx()
                    val color = when {
                        error != null -> colors.redPen
                        focused -> colors.ink
                        else -> colors.inkMuted
                    }
                    drawRect(color, Offset(0f, size.height - line), Size(size.width, line))
                    if (focused) drawRect(colors.marker, Offset(0f, size.height - 6.dp.toPx()), Size(24.dp.toPx(), 4.dp.toPx()))
                }
                .padding(top = 10.dp, bottom = 12.dp),
        )
        if (error != null) Text(
            error,
            style = type.label,
            color = colors.redPen,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        )
    }
}

/** Puts short fields side by side; stacks them on narrow screens or with a large system font. */
@Composable
fun LineFieldRow(modifier: Modifier = Modifier, content: @Composable (Modifier) -> Unit) {
    val large = isLargeFontScale()
    BoxWithConstraints(modifier.fillMaxWidth()) {
        if (large || maxWidth < 320.dp) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) { content(Modifier.fillMaxWidth()) }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) { content(Modifier.weight(1f)) }
        }
    }
}
