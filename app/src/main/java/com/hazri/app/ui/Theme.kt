package com.hazri.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.sp
import com.hazri.app.R

data class Pal(
    val brand: Color,
    val band: Color,
    val bg: Color,
    val card: Color,
    val ink: Color,
    val mute: Color,
    val line: Color,
    val tab: Color,
    val ok: Color,
    val okT: Color,
    val no: Color,
    val noT: Color,
    val warn: Color,
    val warnB: Color,
    /** Text and icons on a filled green, red or blue. */
    val onFill: Color,
)

val LightPal = Pal(
    brand = Color(0xFF2343C4), band = Color(0xFF2343C4), bg = Color(0xFFFFFFFF), card = Color(0xFFF2F4FB),
    ink = Color(0xFF141826), mute = Color(0xFF5A6178), line = Color(0xFFE0E4F0), tab = Color(0xFFE4E9FB),
    ok = Color(0xFF0D8F44), okT = Color(0xFFE0F5E8), no = Color(0xFFD21F37), noT = Color(0xFFFDE6E9),
    warn = Color(0xFF7A5200), warnB = Color(0xFFFFF1CC), onFill = Color(0xFFFFFFFF),
)

val DarkPal = Pal(
    brand = Color(0xFF8EA1FF), band = Color(0xFF1A2775), bg = Color(0xFF11141D), card = Color(0xFF1B1F2C),
    ink = Color(0xFFEEF0F7), mute = Color(0xFFA3AAC0), line = Color(0xFF2B3042), tab = Color(0xFF232C55),
    ok = Color(0xFF3AD681), okT = Color(0xFF10301E), no = Color(0xFFFF6275), noT = Color(0xFF3A141B),
    warn = Color(0xFFFFD36B), warnB = Color(0xFF382A08), onFill = Color(0xFF11141D),
)

val LocalPal = staticCompositionLocalOf { LightPal }
val LocalStr = staticCompositionLocalOf<Str> { EnStr }

val Rubik = FontFamily(
    Font(R.font.rubik, FontWeight.Normal),
    Font(R.font.rubik, FontWeight.Medium),
    Font(R.font.rubik, FontWeight.Bold),
)

val Nastaliq = FontFamily(
    Font(R.font.nastaliq, FontWeight.Normal),
    Font(R.font.nastaliq, FontWeight.Bold),
)

/** Banknote colours, like the real Pakistani notes. */
val NoteColors: List<Pair<Int, Color>> = listOf(
    10 to Color(0xFF4B9A56),
    20 to Color(0xFFD9702A),
    50 to Color(0xFF8A4FA8),
    100 to Color(0xFFCF3434),
    500 to Color(0xFF1D7347),
    1000 to Color(0xFF2560B5),
    5000 to Color(0xFFC89B1E),
)
val CustomNote = Color(0xFF5B6170)

/**
 * Text style. Urdu text uses Nastaliq with room above and below for its tall letters;
 * numbers ([num]) always use Rubik and read left to right.
 */
@Suppress("DEPRECATION")
@Composable
fun ts(
    size: Int,
    weight: FontWeight = FontWeight.Normal,
    color: Color = Color.Unspecified,
    num: Boolean = false,
    family: FontFamily? = null,
): TextStyle {
    val fam = family ?: if (LocalStr.current.isUrdu && !num) Nastaliq else Rubik
    val ur = fam == Nastaliq
    val c = if (color == Color.Unspecified) LocalPal.current.ink else color
    return TextStyle(
        color = c,
        fontFamily = fam,
        fontWeight = weight,
        fontSize = size.sp,
        lineHeight = (if (ur) size * 2.1f else size * 1.3f).sp,
        textDirection = if (num) TextDirection.Ltr else TextDirection.Content,
        platformStyle = PlatformTextStyle(includeFontPadding = ur),
    )
}
