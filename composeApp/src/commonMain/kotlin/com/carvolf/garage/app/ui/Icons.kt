package com.carvolf.garage.app.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/* The few line icons the app needs (Lucide shapes, 2px stroke), so no icon library is pulled in. */

private fun icon(name: String, block: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit) =
    ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).path(
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
        pathBuilder = block,
    ).build()

val ArrowLeft: ImageVector = icon("ArrowLeft") {
    moveTo(12f, 19f); lineTo(5f, 12f); lineTo(12f, 5f)
    moveTo(19f, 12f); lineTo(5f, 12f)
}

val Wrench: ImageVector = icon("Wrench") {
    moveTo(14.7f, 6.3f)
    arcTo(1f, 1f, 0f, false, false, 14.7f, 7.7f)
    lineTo(16.3f, 9.3f)
    arcTo(1f, 1f, 0f, false, false, 17.7f, 9.3f)
    lineTo(21.47f, 5.53f)
    arcTo(6f, 6f, 0f, false, true, 13.53f, 13.47f)
    lineTo(6.62f, 20.38f)
    arcTo(2.12f, 2.12f, 0f, false, true, 3.62f, 17.38f)
    lineTo(10.53f, 10.47f)
    arcTo(6f, 6f, 0f, false, true, 18.47f, 2.53f)
    close()
}

val User: ImageVector = icon("User") {
    moveTo(19f, 21f); verticalLineTo(19f)
    arcTo(4f, 4f, 0f, false, false, 15f, 15f)
    horizontalLineTo(9f)
    arcTo(4f, 4f, 0f, false, false, 5f, 19f)
    verticalLineTo(21f)
    moveTo(16f, 7f)
    arcTo(4f, 4f, 0f, true, true, 8f, 7f)
    arcTo(4f, 4f, 0f, true, true, 16f, 7f)
    close()
}
