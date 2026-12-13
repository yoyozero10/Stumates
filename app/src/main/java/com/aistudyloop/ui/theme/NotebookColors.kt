package com.aistudyloop.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * "Vở ô li" palette. Text colors (ink, inkMuted, onInk, onMarker, redPen, greenPen) keep at least
 * 4.5:1 contrast on the surfaces they are drawn on; NotebookContrastTest guards this.
 * [marker] is a highlighter fill for shapes holding [onMarker] content; [highlight] is the marker
 * stroke drawn behind [ink] text (darker in dark mode so light ink stays readable).
 */
@Immutable
data class NotebookColors(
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
    paper = Color(0xFFFFFBF1),
    card = Color(0xFFFFFFFF),
    gridLine = Color(0xFFE3EAF6),
    ink = Color(0xFF1E2A4A),
    inkMuted = Color(0xFF4B5573),
    onInk = Color(0xFFFFFBF1),
    marker = Color(0xFFFFC845),
    onMarker = Color(0xFF1E2A4A),
    highlight = Color(0xFFFFC845),
    redPen = Color(0xFFB8321F),
    greenPen = Color(0xFF1F6B43),
    correctFill = Color(0xFFE3F2E8),
    outline = Color(0xFFB9C3DA),
    isDark = false,
)

/** "Vở ban đêm": navy paper, faint grid, light ink. */
val DarkNotebook = NotebookColors(
    paper = Color(0xFF141A2B),
    card = Color(0xFF1C2438),
    gridLine = Color(0xFF222B42),
    ink = Color(0xFFEDE8DA),
    inkMuted = Color(0xFFB4BCD0),
    onInk = Color(0xFF141A2B),
    marker = Color(0xFFFFD66B),
    onMarker = Color(0xFF1E2A4A),
    highlight = Color(0xFF665C41),
    redPen = Color(0xFFFF9C8A),
    greenPen = Color(0xFF7FD1A0),
    correctFill = Color(0xFF173327),
    outline = Color(0xFF3A4560),
    isDark = true,
)

val LocalNotebookColors = staticCompositionLocalOf { LightNotebook }
