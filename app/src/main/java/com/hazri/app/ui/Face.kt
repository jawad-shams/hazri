package com.hazri.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser

private fun path(d: String): Path = PathParser().parsePathString(d).toPath()

/** Shapes of a simple drawn face, on a 64 × 64 grid. */
private object FacePaths {
    val shirt = path("M8 64C10 49 21 45 32 45C43 45 54 49 56 64Z")
    val short = path("M20 27C19 12 45 12 44 27C42 18 22 18 20 27Z")
    val cap = path("M19.6 23.5C21 11 43 11 44.4 23.5Z")
    val beard = path("M20.5 29C21 46 43 46 43.5 29C41 39.5 23 39.5 20.5 29Z")
    val must = path("M27 33.8Q32 30.8 37 33.8Q32 33 27 33.8Z")
    val scarfBack = path("M12.5 54C9 13 55 13 51.5 54Z")
    val scarfTop = path("M19.5 25C20.5 15 43.5 15 44.5 25C40 19.5 24 19.5 19.5 25Z")
    val oldHair = path("M20 31C19 25 20.5 21 23.5 20M44 31C45 25 43.5 21 40.5 20")
    val smile = path("M28.5 35Q32 37.6 35.5 35")
}

private val SKIN = listOf(0xFFD9A066, 0xFFC68642, 0xFFE0AC69, 0xFFB9773F, 0xFF8D5524, 0xFFE8B98A).map { Color(it) }
private val SHIRT = listOf(0xFF2F6FD6, 0xFF3F8A5A, 0xFFD1473A, 0xFF7A5A3A, 0xFF6A4FB5, 0xFFD08A1C).map { Color(it) }
private val BGS = listOf(0xFFCFE0FF, 0xFFD9F2E2, 0xFFFFD8D2, 0xFFEFE3D3, 0xFFE6DCFF, 0xFFFFE9C2).map { Color(it) }
private val SCARF = listOf(0xFFB8326F, 0xFF7A3FB0, 0xFF2E7D6B, 0xFFC0532E).map { Color(it) }
private val HAIR = Color(0xFF1D1A17)
private val GREY = Color(0xFFC4C4C4)
private val EYE = Color(0xFF1D1D1D)

private fun pick(v: Int, n: Int) = ((v % n) + n) % n

/**
 * A drawn face for an employee without a photo. [seed] picks the look: short hair, cap,
 * beard, headscarf or an older man with glasses, with different skin and shirt colours.
 */
@Composable
fun Face(seed: Int, modifier: Modifier = Modifier) {
    val kind = pick(seed, 5)
    val skin = SKIN[pick(seed / 5, 6)]
    val shirt = SHIRT[pick(seed / 7 + 1, 6)]
    val bg = BGS[pick(seed / 3, 6)]
    val scarf = SCARF[pick(seed / 11, 4)]
    Canvas(modifier) {
        val sc = size.minDimension / 64f
        scale(sc, sc, pivot = Offset.Zero) {
            drawRect(bg, size = Size(64f, 64f))
            if (kind == 3) drawPath(FacePaths.scarfBack, scarf)
            drawPath(FacePaths.shirt, if (kind == 3) scarf else shirt)
            drawRoundRect(skin, topLeft = Offset(27f, 35f), size = Size(10f, 12f), cornerRadius = CornerRadius(4f))
            drawOval(skin, topLeft = Offset(20f, 14f), size = Size(24f, 28f))
            when (kind) {
                0 -> drawPath(FacePaths.short, HAIR)
                1 -> {
                    drawPath(FacePaths.cap, Color(0xFFF4F3EE))
                    drawLine(Color(0xFFCFCDC3), Offset(19.6f, 23.5f), Offset(44.4f, 23.5f), strokeWidth = 1.6f)
                }
                2 -> {
                    drawPath(FacePaths.short, HAIR)
                    drawPath(FacePaths.beard, HAIR)
                    drawPath(FacePaths.must, HAIR)
                }
                3 -> drawPath(FacePaths.scarfTop, scarf)
                else -> {
                    drawPath(FacePaths.oldHair, GREY, style = Stroke(width = 4.5f, cap = StrokeCap.Round))
                    drawPath(FacePaths.must, GREY)
                }
            }
            drawCircle(EYE, 1.8f, Offset(27.5f, 28f))
            drawCircle(EYE, 1.8f, Offset(36.5f, 28f))
            if (kind == 4) {
                val glass = Color(0xFF2A2A2A)
                drawCircle(glass, 3.8f, Offset(27.5f, 28f), style = Stroke(width = 1.3f))
                drawCircle(glass, 3.8f, Offset(36.5f, 28f), style = Stroke(width = 1.3f))
                drawLine(glass, Offset(31.3f, 28f), Offset(32.7f, 28f), strokeWidth = 1.3f)
            }
            if (kind != 2) drawPath(FacePaths.smile, Color(0xFF6B3524), style = Stroke(width = 1.7f, cap = StrokeCap.Round))
        }
    }
}
