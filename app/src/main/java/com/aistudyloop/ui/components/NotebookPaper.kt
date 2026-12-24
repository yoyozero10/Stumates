package com.aistudyloop.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.foundation.background
import androidx.compose.ui.platform.LocalDensity
import com.aistudyloop.ui.theme.NotebookTheme

private const val LARGE_FONT_SCALE = 1.3f

@Composable
fun NotebookPaper(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) =
    Box(modifier.background(NotebookTheme.colors.paper), content = content)

/** True when the user picked a large system font; layouts then stack instead of sitting side by side. */
@Composable
fun isLargeFontScale(): Boolean = LocalDensity.current.fontScale >= LARGE_FONT_SCALE
