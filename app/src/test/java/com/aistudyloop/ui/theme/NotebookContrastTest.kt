package com.aistudyloop.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertTrue
import org.junit.Test

/** Every text color must keep WCAG AA contrast (4.5:1) on each surface it is drawn on. */
class NotebookContrastTest {
    private fun contrast(a: Color, b: Color): Double {
        val (hi, lo) = listOf(a.luminance(), b.luminance()).sortedDescending()
        return (hi + 0.05) / (lo + 0.05)
    }

    private fun pairs(c: NotebookColors) = listOf(
        "onAccent/accent" to (c.onAccent to c.accent),
        "accent/paper" to (c.accent to c.paper),
        "accent/card" to (c.accent to c.card),
        "accent/highlight" to (c.accent to c.highlight),
        "ink/paper" to (c.ink to c.paper), "ink/card" to (c.ink to c.card), "ink/correctFill" to (c.ink to c.correctFill),
        "inkMuted/paper" to (c.inkMuted to c.paper), "inkMuted/card" to (c.inkMuted to c.card), "inkMuted/gridLine" to (c.inkMuted to c.gridLine),
        "onInk/ink" to (c.onInk to c.ink), "ink/highlight" to (c.ink to c.highlight), "onMarker/marker" to (c.onMarker to c.marker),
        "redPen/paper" to (c.redPen to c.paper), "redPen/card" to (c.redPen to c.card),
        "greenPen/correctFill" to (c.greenPen to c.correctFill), "greenPen/card" to (c.greenPen to c.card),
    )

    private fun check(name: String, colors: NotebookColors) = pairs(colors).forEach { (pair, fgBg) ->
        val ratio = contrast(fgBg.first, fgBg.second)
        assertTrue("$name $pair is $ratio:1", ratio >= 4.5)
    }

    @Test fun lightPairsMeetAa() = check("light", LightNotebook)

    @Test fun darkPairsMeetAa() = check("dark", DarkNotebook)
}
