package com.aistudyloop.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.aistudyloop.ui.theme.NotebookTheme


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
    Column(modifier, verticalArrangement = Arrangement.spacedBy(7.dp)) {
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
            cursorBrush = SolidColor(colors.accent),
            modifier = Modifier.fillMaxWidth()
                .heightIn(min = 48.dp)
                .semantics {
                    contentDescription = label
                    if (error != null) error(error)
                }
                .background(colors.card, RoundedCornerShape(14.dp))
                .border(
                    if (focused) 2.dp else 1.dp,
                    when {
                        error != null -> colors.redPen
                        focused -> colors.accent
                        else -> colors.outline
                    },
                    RoundedCornerShape(14.dp),
                )
                .padding(horizontal = 14.dp, vertical = 13.dp),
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
