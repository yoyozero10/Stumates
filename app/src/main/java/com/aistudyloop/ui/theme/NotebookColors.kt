package com.aistudyloop.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class NotebookColors(
    val accent: Color,
    val onAccent: Color,
    val paper: Color,
    val card: Color,
    val gridLine: Color,
    val ink: Color,
    val inkMuted: Color,
    val onInk: Color,
    val marker: Color,
    val onMarker: Color,
    val highlight: Color,
    val redPen: Color,
    val greenPen: Color,
    val correctFill: Color,
    val outline: Color,
    val isDark: Boolean,
)

val LightNotebook = NotebookColors(
    accent = Color(0xFF5941CE),
    onAccent = Color.White,
    paper = Color(0xFFF6F7FC),
    card = Color.White,
    gridLine = Color(0xFFE6E8F2),
    ink = Color(0xFF191B35),
    inkMuted = Color(0xFF555E77),
    onInk = Color.White,
    marker = Color(0xFF6651D4),
    onMarker = Color.White,
    highlight = Color(0xFFECE9FF),
    redPen = Color(0xFFB4304C),
    greenPen = Color(0xFF087458),
    correctFill = Color(0xFFDEF8EC),
    outline = Color(0xFFDDE0EE),
    isDark = false,
)

val DarkNotebook = NotebookColors(
    accent = Color(0xFFBDB0FF),
    onAccent = Color(0xFF221852),
    paper = Color(0xFF101121),
    card = Color(0xFF1B1D32),
    gridLine = Color(0xFF30334D),
    ink = Color(0xFFF4F4FF),
    inkMuted = Color(0xFFBEC2D9),
    onInk = Color(0xFF101121),
    marker = Color(0xFFA899FF),
    onMarker = Color(0xFF191833),
    highlight = Color(0xFF34305A),
    redPen = Color(0xFFFF9BAC),
    greenPen = Color(0xFF75E2BD),
    correctFill = Color(0xFF123B39),
    outline = Color(0xFF373B54),
    isDark = true,
)

val LocalNotebookColors = staticCompositionLocalOf { LightNotebook }
