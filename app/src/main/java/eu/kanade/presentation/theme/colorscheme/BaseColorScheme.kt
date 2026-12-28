package eu.kanade.presentation.theme.colorscheme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import tachiyomi.presentation.core.theme.ExpressivePalette

internal abstract class BaseColorScheme {

    abstract val darkScheme: ColorScheme
    abstract val lightScheme: ColorScheme
    abstract val darkPalette: ExpressivePalette
    abstract val lightPalette: ExpressivePalette

    // Cannot be pure black as there's content scrolling behind it
    private val amoledContainer = Color(0xFF0A0A0C)
    private val amoledContainerHigh = Color(0xFF141418)
    private val amoledContainerHighest = Color(0xFF1E1E24)

    fun getColorScheme(
        isDark: Boolean,
        isAmoled: Boolean,
        overrideDarkSurfaceContainers: Boolean,
    ): ColorScheme {
        if (!isDark) return lightScheme
        if (!isAmoled) return darkScheme

        val amoledScheme = darkScheme.copy(
            background = Color.Black,
            onBackground = Color.White,
            surface = Color.Black,
            onSurface = Color.White,
        )

        if (!overrideDarkSurfaceContainers) return amoledScheme

        return amoledScheme.copy(
            surfaceVariant = amoledContainer,
            surfaceContainerLowest = Color.Black,
            surfaceContainerLow = amoledContainer,
            surfaceContainer = amoledContainer,
            surfaceContainerHigh = amoledContainerHigh,
            surfaceContainerHighest = amoledContainerHighest,
        )
    }

    fun getExpressivePalette(
        isDark: Boolean,
        isAmoled: Boolean,
    ): ExpressivePalette {
        if (!isDark) return lightPalette
        if (!isAmoled) return darkPalette
        return darkPalette.copy(
            bg = Color.Black,
            surface = amoledContainerHigh,
            surfaceHover = amoledContainerHighest,
            iconButton = amoledContainerHighest,
            navDock = Color(0xFF111115),
        )
    }
}
