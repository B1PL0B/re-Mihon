package tachiyomi.presentation.core.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class ExpressivePalette(
    val isDark: Boolean,
    val bg: Color,
    val surface: Color,
    val surfaceHover: Color,
    val iconButton: Color,
    val navDock: Color,
    val navDockPill: Color,
    val navDockBorder: Color,
    val heroContainer: Color,
    val onHeroContainer: Color,
    val heroButton: Color,
    val onHeroButton: Color,
    val accents: List<Color>,
    val onAccent: Color,
    val primaryAccent: Color,
    val onPrimaryAccent: Color,
) {
    fun accentAt(index: Int): Color = accents[index.mod(accents.size)]

    val lavender: Color get() = accents.getOrElse(0) { primaryAccent }
    val pink: Color get() = accents.getOrElse(1) { primaryAccent }
    val mint: Color get() = accents.getOrElse(2) { primaryAccent }
    val amber: Color get() = accents.getOrElse(3) { primaryAccent }
    val violet: Color get() = accents.getOrElse(4) { primaryAccent }
    val sky: Color get() = accents.getOrElse(5) { primaryAccent }
}

val DefaultDarkExpressivePalette = ExpressivePalette(
    isDark = true,
    bg = Color(0xFF11100B),
    surface = Color(0xFF1C1A12),
    surfaceHover = Color(0xFF262319),
    iconButton = Color(0xFF2B271C),
    navDock = Color(0xFF211E15),
    navDockPill = Color(0xFF4C4223),
    navDockBorder = Color(0x14FFFFFF),
    heroContainer = Color(0xFFF2D27C),
    onHeroContainer = Color(0xFF14172B),
    heroButton = Color(0xFF423308),
    onHeroButton = Color(0xFFF2D27C),
    accents = listOf(
        Color(0xFFF2D27C),
        Color(0xFFFFD49A),
        Color(0xFFA8E6BE),
        Color(0xFFFFB4C6),
        Color(0xFF9ADBF0),
        Color(0xFFD4B8FF),
    ),
    onAccent = Color(0xFF14172B),
    primaryAccent = Color(0xFFF2D27C),
    onPrimaryAccent = Color(0xFF14172B),
)

val LocalExpressivePalette = compositionLocalOf { DefaultDarkExpressivePalette }
