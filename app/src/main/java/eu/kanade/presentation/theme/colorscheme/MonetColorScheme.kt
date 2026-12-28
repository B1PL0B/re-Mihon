package eu.kanade.presentation.theme.colorscheme

import android.app.WallpaperManager
import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.ui.graphics.Color
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamiccolor.ColorSpec
import com.materialkolor.ktx.DynamicScheme
import com.materialkolor.toColorScheme
import tachiyomi.presentation.core.theme.ExpressivePalette

internal class MonetColorScheme(context: Context) : BaseColorScheme() {

    private val monet = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        MonetSystemColorScheme(context)
    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
        val seed = WallpaperManager.getInstance(context)
            .getWallpaperColors(WallpaperManager.FLAG_SYSTEM)
            ?.primaryColor
            ?.toArgb()
        if (seed != null) {
            MonetCompatColorScheme(Color(seed))
        } else {
            IndigoPulseTheme
        }
    } else {
        IndigoPulseTheme
    }

    override val darkScheme: ColorScheme
        get() = monet.darkScheme

    override val lightScheme: ColorScheme
        get() = monet.lightScheme

    override val darkPalette: ExpressivePalette
        get() = monet.darkPalette

    override val lightPalette: ExpressivePalette
        get() = monet.lightPalette
}

private fun deriveExpressivePalette(scheme: ColorScheme, isDark: Boolean): ExpressivePalette {
    val accents = if (isDark) {
        listOf(
            scheme.primary,
            scheme.tertiary,
            scheme.secondary,
            Color(0xFFFFD49A),
            Color(0xFFD4B8FF),
            Color(0xFF9ADBF0),
        )
    } else {
        listOf(
            scheme.primaryContainer,
            scheme.tertiaryContainer,
            scheme.secondaryContainer,
            Color(0xFFFFE5C2),
            Color(0xFFE7D6FF),
            Color(0xFFCBEBF8),
        )
    }
    return ExpressivePalette(
        isDark = isDark,
        bg = scheme.background,
        surface = scheme.surfaceContainer,
        surfaceHover = scheme.surfaceContainerHigh,
        iconButton = scheme.surfaceContainerHighest,
        navDock = scheme.surfaceContainerHigh,
        navDockPill = scheme.secondaryContainer,
        navDockBorder = if (isDark) Color(0x14FFFFFF) else Color(0x12161822),
        heroContainer = if (isDark) scheme.primary else scheme.primaryContainer,
        onHeroContainer = if (isDark) scheme.onPrimary else scheme.onPrimaryContainer,
        heroButton = if (isDark) scheme.primaryContainer else scheme.primary,
        onHeroButton = if (isDark) scheme.onPrimaryContainer else scheme.onPrimary,
        accents = accents,
        onAccent = if (isDark) Color(0xFF14172B) else scheme.onSurface,
        primaryAccent = scheme.primary,
        onPrimaryAccent = scheme.onPrimary,
    )
}

@RequiresApi(Build.VERSION_CODES.S)
private class MonetSystemColorScheme(context: Context) : BaseColorScheme() {
    override val lightScheme = dynamicLightColorScheme(context)
    override val darkScheme = dynamicDarkColorScheme(context)
    override val lightPalette = deriveExpressivePalette(lightScheme, isDark = false)
    override val darkPalette = deriveExpressivePalette(darkScheme, isDark = true)
}

internal class MonetCompatColorScheme(seed: Color) : BaseColorScheme() {
    override val lightScheme = generateColorSchemeFromSeed(seed = seed, dark = false)
    override val darkScheme = generateColorSchemeFromSeed(seed = seed, dark = true)
    override val lightPalette = deriveExpressivePalette(lightScheme, isDark = false)
    override val darkPalette = deriveExpressivePalette(darkScheme, isDark = true)

    companion object {
        fun generateColorSchemeFromSeed(seed: Color, dark: Boolean): ColorScheme {
            return DynamicScheme(
                seedColor = seed,
                isDark = dark,
                specVersion = ColorSpec.SpecVersion.SPEC_2025,
                style = PaletteStyle.Expressive,
            )
                .toColorScheme(isAmoled = false)
        }
    }
}
