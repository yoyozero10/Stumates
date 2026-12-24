package com.aistudyloop.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aistudyloop.ui.theme.NotebookTheme

val TagShape = RoundedCornerShape(22.dp)

@Composable
fun TagCard(
    modifier: Modifier = Modifier,
    borderColor: Color = NotebookTheme.colors.gridLine,
    contentPadding: Dp = 18.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier.fillMaxWidth()
            .background(NotebookTheme.colors.card, TagShape)
            .border(1.dp, borderColor, TagShape)
            .padding(contentPadding),
        content = content,
    )
}
