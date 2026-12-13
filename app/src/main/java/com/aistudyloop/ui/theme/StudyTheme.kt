package com.aistudyloop.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

/*
 * StudyLoop "Vở ô li" theme. Screens draw with NotebookTheme.colors / NotebookTheme.type and the
 * components in ui/components. MaterialTheme is still provided, mapped from the same palette, for
 * the few Material pieces kept (dialogs, bottom sheets, text selection). Dynamic color is not used:
 * it would bypass the contrast guarantees of NotebookColors.
 */

object NotebookTheme {
    val colors: NotebookColors
        @Composable @ReadOnlyComposable get() = LocalNotebookColors.current
    val type: NotebookTypography
        @Composable @ReadOnlyComposable get() = LocalNotebookTypography.current
}

@Composable
fun StudyTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val colors = if (darkTheme) DarkNotebook else LightNotebook
    val type = DefaultNotebookTypography
    CompositionLocalProvider(
        LocalNotebookColors provides colors,
        LocalNotebookTypography provides type,
        LocalReduceMotion provides rememberReduceMotion(),
    ) {
        MaterialTheme(colorScheme = colors.toColorScheme(), typography = type.toMaterial(), content = content)
    }
}

private fun NotebookColors.toColorScheme(): ColorScheme {
    val base = if (isDark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = ink, onPrimary = onInk, primaryContainer = marker, onPrimaryContainer = onMarker,
        secondary = inkMuted, onSecondary = paper, tertiary = greenPen, onTertiary = paper,
        background = paper, onBackground = ink, surface = paper, onSurface = ink,
        surfaceVariant = card, onSurfaceVariant = inkMuted, surfaceTint = paper,
        surfaceContainerLowest = card, surfaceContainerLow = card, surfaceContainer = card,
        surfaceContainerHigh = card, surfaceContainerHighest = card,
        error = redPen, onError = paper, errorContainer = card, onErrorContainer = redPen,
        outline = outline, outlineVariant = gridLine, scrim = ink.copy(alpha = 0.32f),
    )
}

private fun NotebookTypography.toMaterial() = Typography(
    headlineLarge = display, headlineMedium = title, titleLarge = title, titleMedium = bodyStrong,
    bodyLarge = body, bodyMedium = body, labelLarge = button, labelMedium = label, labelSmall = eyebrow,
)
