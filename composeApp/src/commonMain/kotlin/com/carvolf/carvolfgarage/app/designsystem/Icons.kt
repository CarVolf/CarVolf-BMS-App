package com.carvolf.carvolfgarage.app.designsystem

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

/*
 * The app's icon set: Lucide shapes (the web uses lucide-react) at the web's 1.5 stroke, kept as SVG path
 * data so no icon library is pulled in. Add an icon here by copying its paths from lucide.dev; never draw
 * one inline in a screen. Icons are tinted by the component that shows them (black here is only a mask).
 */
object CvIcons {
    val ArrowLeft = icon("ArrowLeft", "m12 19-7-7 7-7", "M19 12H5")
    val Calendar = icon("Calendar", "M8 2v4", "M16 2v4", "M5 4h14a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2z", "M3 10h18")
    val Check = icon("Check", "M20 6 9 17l-5-5")
    val ChevronDown = icon("ChevronDown", "m6 9 6 6 6-6")
    val ChevronRight = icon("ChevronRight", "m9 18 6-6-6-6")
    val CircleAlert = icon("CircleAlert", CIRCLE, "M12 8v4", "M12 16h.01")
    val CircleCheck = icon("CircleCheck", CIRCLE, "m9 12 2 2 4-4")
    val Eye = icon("Eye", "M2.062 12.348a1 1 0 0 1 0-.696 10.75 10.75 0 0 1 19.876 0 1 1 0 0 1 0 .696 10.75 10.75 0 0 1-19.876 0", "M9 12a3 3 0 1 0 6 0a3 3 0 1 0-6 0")
    val EyeOff = icon(
        "EyeOff",
        "M10.733 5.076a10.744 10.744 0 0 1 11.205 6.575 1 1 0 0 1 0 .696 10.747 10.747 0 0 1-1.444 2.49",
        "M14.084 14.158a3 3 0 0 1-4.242-4.242",
        "M17.479 17.499a10.75 10.75 0 0 1-15.417-5.151 1 1 0 0 1 0-.696 10.75 10.75 0 0 1 4.446-5.143",
        "M2 2l20 20",
    )
    val Inbox = icon("Inbox", "M22 12h-6l-2 3h-4l-2-3H2", "M5.45 5.11 2 12v6a2 2 0 0 0 2 2h16a2 2 0 0 0 2-2v-6l-3.45-6.89A2 2 0 0 0 16.76 4H7.24a2 2 0 0 0-1.79 1.11z")
    val Info = icon("Info", CIRCLE, "M12 16v-4", "M12 8h.01")
    val MoreVertical = icon("MoreVertical", "M11 12a1 1 0 1 0 2 0a1 1 0 1 0-2 0", "M11 5a1 1 0 1 0 2 0a1 1 0 1 0-2 0", "M11 19a1 1 0 1 0 2 0a1 1 0 1 0-2 0")
    val Palette = icon("Palette", "M12 2a10 10 0 1 0 0 20 2 2 0 0 0 2-2v-1a2 2 0 0 1 2-2h1a5 5 0 0 0 5-5c0-5.5-4.5-10-10-10z", "M7 11h.01", "M10 7h.01", "M14 7h.01", "M17 11h.01")
    val Phone = icon("Phone", "M22 16.92v3a2 2 0 0 1-2.18 2 19.79 19.79 0 0 1-8.63-3.07 19.5 19.5 0 0 1-6-6 19.79 19.79 0 0 1-3.07-8.67A2 2 0 0 1 4.11 2h3a2 2 0 0 1 2 1.72 12.84 12.84 0 0 0 .7 2.81 2 2 0 0 1-.45 2.11L8.09 9.91a16 16 0 0 0 6 6l1.27-1.27a2 2 0 0 1 2.11-.45 12.84 12.84 0 0 0 2.81.7A2 2 0 0 1 22 16.92z")
    val Plus = icon("Plus", "M5 12h14", "M12 5v14")
    val Search = icon("Search", "M3 11a8 8 0 1 0 16 0a8 8 0 1 0-16 0", "m21 21-4.34-4.34")
    val TriangleAlert = icon("TriangleAlert", "m21.73 18-8-14a2 2 0 0 0-3.48 0l-8 14A2 2 0 0 0 4 21h16a2 2 0 0 0 1.73-3", "M12 9v4", "M12 17h.01")
    val User = icon("User", "M19 21v-2a4 4 0 0 0-4-4H9a4 4 0 0 0-4 4v2", "M8 7a4 4 0 1 0 8 0a4 4 0 1 0-8 0")
    val Wrench = icon("Wrench", "M14.7 6.3a1 1 0 0 0 0 1.4l1.6 1.6a1 1 0 0 0 1.4 0l3.77-3.77a6 6 0 0 1-7.94 7.94l-6.91 6.91a2.12 2.12 0 0 1-3-3l6.91-6.91a6 6 0 0 1 7.94-7.94l-3.76 3.76z")
    val X = icon("X", "M18 6 6 18", "m6 6 12 12")
}

private const val CIRCLE = "M2 12a10 10 0 1 0 20 0a10 10 0 1 0-20 0"

private fun icon(name: String, vararg paths: String): ImageVector {
    val builder = ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f)
    paths.forEach { d ->
        builder.addPath(
            PathParser().parsePathString(d).toNodes(),
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        )
    }
    return builder.build()
}
