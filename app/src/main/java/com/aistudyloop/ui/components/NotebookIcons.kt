package com.aistudyloop.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.unit.dp

/** Hand-drawn style line icons (24dp grid, round caps). Tint them with Icon's tint. */
object NotebookIcons {
    val Cards = icon("Cards") {
        moveTo(7f, 7f); horizontalLineTo(21f); verticalLineTo(20f); horizontalLineTo(7f); close()
        moveTo(17f, 4f); horizontalLineTo(3f); verticalLineTo(16f)
        moveTo(11f, 12f); horizontalLineTo(17f)
        moveTo(11f, 15f); horizontalLineTo(14f)
    }
    val Retry = icon("Retry") {
        moveTo(4f, 10f); curveTo(6f, 1f, 20f, 2f, 20f, 12f)
        curveTo(20f, 21f, 8f, 23f, 4f, 15f)
        moveTo(3f, 5f); verticalLineTo(10f); horizontalLineTo(8f)
    }
    val Bolt = icon("Bolt") {
        moveTo(14f, 2f); lineTo(4f, 14f); horizontalLineTo(11f)
        lineTo(10f, 22f); lineTo(20f, 10f); horizontalLineTo(13f); close()
    }
    val Book = icon("Book") {
        moveTo(12f, 6f)
        curveTo(9f, 4f, 6f, 4f, 2f, 5f)
        verticalLineTo(19f)
        curveTo(6f, 18f, 9f, 18f, 12f, 20f)
        curveTo(15f, 18f, 18f, 18f, 22f, 19f)
        verticalLineTo(5f)
        curveTo(18f, 4f, 15f, 4f, 12f, 6f)
        verticalLineTo(20f)
    }
    val Flame = icon("Flame") {
        moveTo(12f, 2f)
        curveTo(13f, 7f, 19f, 9f, 19f, 14f)
        curveTo(19f, 24f, 5f, 24f, 5f, 14f)
        curveTo(5f, 11f, 6f, 9f, 8f, 7f)
        lineTo(9f, 11f)
        curveTo(12f, 8f, 12f, 6f, 12f, 2f)
        close()
    }
    val Home = icon("Home") {
        moveTo(3f, 11f); lineTo(12f, 4f); lineTo(21f, 11f); verticalLineTo(20.5f)
        horizontalLineTo(15f); verticalLineTo(15f); horizontalLineTo(9f); verticalLineTo(20.5f); horizontalLineTo(3f); close()
    }
    val Path = icon("Path") {
        moveTo(2f, 19f); arcToRelative(2f, 2f, 0f, true, true, 4f, 0f); arcToRelative(2f, 2f, 0f, true, true, -4f, 0f)
        moveTo(18f, 5f); arcToRelative(2f, 2f, 0f, true, true, 4f, 0f); arcToRelative(2f, 2f, 0f, true, true, -4f, 0f)
        moveTo(6f, 18f); curveTo(10f, 16.5f, 8.5f, 12f, 12f, 12f); curveTo(15.5f, 12f, 14f, 7.5f, 18f, 6f)
    }
    val Chart = icon("Chart") {
        moveTo(5f, 20f); verticalLineTo(11f); moveTo(11f, 20f); verticalLineTo(5f)
        moveTo(17f, 20f); verticalLineTo(14f); moveTo(21.5f, 20f); horizontalLineTo(2.5f)
    }
    val Lock = icon("Lock") {
        moveTo(6f, 11f); horizontalLineTo(18f); verticalLineTo(20f); horizontalLineTo(6f); close()
        moveTo(8.5f, 11f); verticalLineTo(8f); arcToRelative(3.5f, 3.5f, 0f, false, true, 7f, 0f); verticalLineTo(11f)
    }
    val Arrow = icon("Arrow", width = 2.6f) { moveTo(5f, 12f); horizontalLineTo(19f); moveTo(13f, 6f); lineTo(19f, 12f); lineTo(13f, 18f) }
    val Check = icon("Check", width = 3f) { moveTo(5f, 12.5f); lineTo(10f, 17f); lineTo(19f, 7f) }
    val Close = icon("Close") { moveTo(6f, 6f); lineTo(18f, 18f); moveTo(18f, 6f); lineTo(6f, 18f) }
    val Star = icon("Star") {
        moveTo(12f, 3f); lineTo(14.6f, 9f); lineTo(21f, 9.5f); lineTo(16.1f, 13.6f); lineTo(17.6f, 20f)
        lineTo(12f, 16.6f); lineTo(6.4f, 20f); lineTo(7.9f, 13.6f); lineTo(3f, 9.5f); lineTo(9.4f, 9f); close()
    }
}

private fun icon(name: String, width: Float = 2f, block: PathBuilder.() -> Unit): ImageVector =
    ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).addPath(
        pathData = PathBuilder().apply(block).nodes,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = width,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ).build()
