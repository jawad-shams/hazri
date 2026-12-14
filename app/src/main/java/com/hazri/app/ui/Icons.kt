package com.hazri.app.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/** Line icons (24 × 24, round strokes), drawn from SVG path data. */
object Ic {
    private val paths = mapOf(
        "check" to "M5 12l5 5l10 -10",
        "checks" to "M7 12l5 5l10 -10M2 12l5 5m5 -5l5 -5",
        "x" to "M18 6l-12 12M6 6l12 12",
        "chevL" to "M15 6l-6 6l6 6",
        "chevR" to "M9 6l6 6l-6 6",
        "plus" to "M12 5v14M5 12h14",
        "undo" to "M9 14l-4 -4l4 -4M5 10h11a4 4 0 1 1 0 8h-1",
        "trash" to "M4 7h16M10 11v6M14 11v6M5 7l1 12a2 2 0 0 0 2 2h8a2 2 0 0 0 2 -2l1 -12M9 7v-3h6v3",
        "sun" to "M12 8a4 4 0 1 0 0 8a4 4 0 1 0 0 -8M3 12h1M20 12h1M12 3v1M12 20v1M5.6 5.6l.7 .7M17.7 17.7l.7 .7M5.6 18.4l.7 -.7M17.7 6.3l.7 -.7",
        "moon" to "M12 3c.132 0 .263 0 .393 0a7.5 7.5 0 0 0 7.92 12.446a9 9 0 1 1 -8.313 -12.454z",
        "adj" to "M4 6h8M16 6h4M4 12h2M10 12h10M4 18h11M19 18h1M14 4a2 2 0 1 0 0 4a2 2 0 1 0 0 -4M8 10a2 2 0 1 0 0 4a2 2 0 1 0 0 -4M17 16a2 2 0 1 0 0 4a2 2 0 1 0 0 -4",
        "cal" to "M11.5 21h-5.5a2 2 0 0 1 -2 -2v-12a2 2 0 0 1 2 -2h12a2 2 0 0 1 2 2v6M16 3v4M8 3v4M4 11h16M15 19l2 2l4 -4",
        "cash" to "M3 7h18v10h-18zM12 9.5a2.5 2.5 0 1 0 0 5a2.5 2.5 0 1 0 0 -5M6 10v4M18 10v4",
        "chart" to "M4 20h16M6 16v-4M10 16v-8M14 16v-6M18 16v-10",
        "users" to "M9 3a4 4 0 1 0 0 8a4 4 0 1 0 0 -8M3 21v-2a4 4 0 0 1 4 -4h4a4 4 0 0 1 4 4v2M16 3.13a4 4 0 0 1 0 7.75M21 21v-2a4 4 0 0 0 -3 -3.85",
        "uplus" to "M8 3a4 4 0 1 0 0 8a4 4 0 1 0 0 -8M2 21v-2a4 4 0 0 1 4 -4h4a4 4 0 0 1 4 4v2M16 11h6M19 8v6",
        "camera" to "M5 7h1a2 2 0 0 0 2 -2a1 1 0 0 1 1 -1h6a1 1 0 0 1 1 1a2 2 0 0 0 2 2h1a2 2 0 0 1 2 2v9a2 2 0 0 1 -2 2h-14a2 2 0 0 1 -2 -2v-9a2 2 0 0 1 2 -2M12 10a3 3 0 1 0 0 6a3 3 0 1 0 0 -6",
        "photo" to "M15 8h.01M3 6a3 3 0 0 1 3 -3h12a3 3 0 0 1 3 3v12a3 3 0 0 1 -3 3h-12a3 3 0 0 1 -3 -3zM3 16l5 -5c.928 -.893 2.072 -.893 3 0l5 5M14 14l1 -1c.928 -.893 2.072 -.893 3 0l3 3",
        "refresh" to "M20 11a8.1 8.1 0 0 0 -15.5 -2m-.5 -4v4h4M4 13a8.1 8.1 0 0 0 15.5 2m.5 4v-4h-4",
        "back" to "M20 6a1 1 0 0 1 1 1v10a1 1 0 0 1 -1 1h-11l-5 -5a1.5 1.5 0 0 1 0 -2l5 -5zM12 10l4 4m0 -4l-4 4",
        "keypad" to "M5 4h4v4h-4zM10 4h4v4h-4zM15 4h4v4h-4zM5 10h4v4h-4zM10 10h4v4h-4zM15 10h4v4h-4zM10 16h4v4h-4z",
        "volume" to "M15 8a5 5 0 0 1 0 8M17.7 5a9 9 0 0 1 0 14M6 15h-2a1 1 0 0 1 -1 -1v-4a1 1 0 0 1 1 -1h2l3.5 -4.5a.8 .8 0 0 1 1.5 .5v14a.8 .8 0 0 1 -1.5 .5l-3.5 -4.5",
        "mute" to "M6 15h-2a1 1 0 0 1 -1 -1v-4a1 1 0 0 1 1 -1h2l3.5 -4.5a.8 .8 0 0 1 1.5 .5v14a.8 .8 0 0 1 -1.5 .5l-3.5 -4.5M16 10l4 4m0 -4l-4 4",
        "pinsq" to "M4 4h16v16h-16zM12 8v8M8 12h8",
        "edit" to "M4 20h4l10.5 -10.5a2.828 2.828 0 1 0 -4 -4l-10.5 10.5v4M13.5 6.5l4 4",
        "dash" to "M12 3a9 9 0 1 0 0 18a9 9 0 1 0 0 -18M9 12h6",
        "point" to "M12 5v14M18 13l-6 6M6 13l6 6",
        "lock" to "M5 13a2 2 0 0 1 2 -2h10a2 2 0 0 1 2 2v6a2 2 0 0 1 -2 2h-10a2 2 0 0 1 -2 -2zM11 16a1 1 0 1 0 2 0a1 1 0 1 0 -2 0M8 11v-4a4 4 0 1 1 8 0v4",
        "lockOpen" to "M5 13a2 2 0 0 1 2 -2h10a2 2 0 0 1 2 2v6a2 2 0 0 1 -2 2h-10a2 2 0 0 1 -2 -2zM11 16a1 1 0 1 0 2 0a1 1 0 1 0 -2 0M8 11v-5a4 4 0 0 1 8 0",
        "cloudUp" to "M7 18a4.6 4.4 0 0 1 0 -9a5 4.5 0 0 1 11 2h1a3.5 3.5 0 0 1 0 7h-1M9 15l3 -3l3 3M12 12v9",
        "cloudDown" to "M19 18a3.5 3.5 0 0 0 0 -7h-1a5 4.5 0 0 0 -11 -2a4.6 4.4 0 0 0 -2.1 8.4M12 13v9M9 19l3 3l3 -3",
        "logout" to "M14 8v-2a2 2 0 0 0 -2 -2h-7a2 2 0 0 0 -2 2v12a2 2 0 0 0 2 2h7a2 2 0 0 0 2 -2v-2M9 12h12l-3 -3M18 15l3 -3",
    )

    /** Icons that point a direction and flip in Urdu (right to left). */
    private val mirrored = setOf("chevL", "chevR", "undo", "back", "logout")

    private val cache = HashMap<String, ImageVector>()

    fun get(name: String, stroke: Float = 2f): ImageVector = synchronized(cache) {
        cache.getOrPut("$name/$stroke") {
            ImageVector.Builder(
                name = name,
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
                autoMirror = name in mirrored,
            ).addPath(
                pathData = addPathNodes(paths[name] ?: paths.getValue("x")),
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = stroke,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ).build()
        }
    }
}
