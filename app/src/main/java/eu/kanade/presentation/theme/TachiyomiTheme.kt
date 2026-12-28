package eu.kanade.presentation.theme

import android.app.Activity
import android.content.Context
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import eu.kanade.domain.ui.model.AppTheme
import eu.kanade.domain.ui.model.ThemeMode
import eu.kanade.presentation.theme.colorscheme.BaseColorScheme
import eu.kanade.presentation.theme.colorscheme.CatppuccinTheme
import eu.kanade.presentation.theme.colorscheme.CoralFlameTheme
import eu.kanade.presentation.theme.colorscheme.CrimsonRoseTheme
import eu.kanade.presentation.theme.colorscheme.CyberMintTheme
import eu.kanade.presentation.theme.colorscheme.GoldenSandTheme
import eu.kanade.presentation.theme.colorscheme.IndigoPulseTheme
import eu.kanade.presentation.theme.colorscheme.LavenderTheme
import eu.kanade.presentation.theme.colorscheme.MatchaLeafTheme
import eu.kanade.presentation.theme.colorscheme.MidnightDuskTheme
import eu.kanade.presentation.theme.colorscheme.MonetColorScheme
import eu.kanade.presentation.theme.colorscheme.NordTheme
import eu.kanade.presentation.theme.colorscheme.OceanSkyTheme
import eu.kanade.presentation.theme.colorscheme.RoyalVioletTheme
import eu.kanade.presentation.theme.colorscheme.SakuraBlushTheme
import eu.kanade.presentation.theme.colorscheme.SlateMonoTheme
import eu.kanade.presentation.theme.colorscheme.SunsetAmberTheme
import eu.kanade.presentation.theme.colorscheme.TakoTheme
import eu.kanade.presentation.theme.colorscheme.TealTurquoiseTheme
import eu.kanade.presentation.theme.colorscheme.TokyoNightTheme
import eu.kanade.presentation.theme.colorscheme.YotsubaTheme
import mihon.app.di.appGraph
import tachiyomi.presentation.core.theme.ExpressivePalette
import tachiyomi.presentation.core.theme.ExpressiveTypography
import tachiyomi.presentation.core.theme.LocalExpressivePalette
import tachiyomi.presentation.core.util.collectAsState

@Composable
fun TachiyomiTheme(
    appTheme: AppTheme? = null,
    amoled: Boolean? = null,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val uiPreferences = remember { context.appGraph.uiPreferences }
    val activeTheme by remember { uiPreferences.appTheme }.collectAsState()
    val activeAmoled by remember { uiPreferences.themeDarkAmoled }.collectAsState()
    val activeMode by remember { uiPreferences.themeMode }.collectAsState()
    val systemDark = isSystemInDarkTheme()
    val resolvedDark = when (activeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> systemDark
    }
    val effectiveTheme = appTheme ?: activeTheme
    val effectiveAmoled = amoled ?: activeAmoled

    val view = LocalView.current
    if (!view.isInEditMode && appTheme == null && amoled == null) {
        SideEffect {
            val window = (context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !resolvedDark
                isAppearanceLightNavigationBars = !resolvedDark
            }
        }
    }

    BaseTachiyomiTheme(
        appTheme = effectiveTheme,
        isAmoled = effectiveAmoled,
        isDarkOverride = resolvedDark,
        content = content,
    )
}

@Composable
fun TachiyomiPreviewTheme(
    appTheme: AppTheme = AppTheme.GOLDEN_SAND,
    isAmoled: Boolean = false,
    content: @Composable () -> Unit,
) = BaseTachiyomiTheme(appTheme, isAmoled, null, content)

@Composable
private fun BaseTachiyomiTheme(
    appTheme: AppTheme,
    isAmoled: Boolean,
    isDarkOverride: Boolean?,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val systemDark = isSystemInDarkTheme()
    val isDark = isDarkOverride ?: systemDark
    val (colorScheme, expressivePalette) = remember(appTheme, isDark, isAmoled) {
        resolveTheme(
            context = context,
            appTheme = appTheme,
            isDark = isDark,
            isAmoled = isAmoled,
        )
    }

    CompositionLocalProvider(LocalExpressivePalette provides expressivePalette) {
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            typography = ExpressiveTypography,
            content = content,
        )
    }
}

private fun resolveTheme(
    context: Context,
    appTheme: AppTheme,
    isDark: Boolean,
    isAmoled: Boolean,
): Pair<ColorScheme, ExpressivePalette> {
    val base = if (appTheme == AppTheme.MONET) {
        MonetColorScheme(context)
    } else {
        colorSchemeFor(appTheme)
    }
    val scheme = base.getColorScheme(
        isDark = isDark,
        isAmoled = isAmoled,
        overrideDarkSurfaceContainers = appTheme != AppTheme.MONET,
    )
    val palette = base.getExpressivePalette(isDark = isDark, isAmoled = isAmoled)
    return scheme to palette
}

private fun colorSchemeFor(appTheme: AppTheme): BaseColorScheme = when (appTheme) {
    AppTheme.GOLDEN_SAND -> GoldenSandTheme
    AppTheme.INDIGO_PULSE -> IndigoPulseTheme
    AppTheme.SAKURA_BLUSH -> SakuraBlushTheme
    AppTheme.MATCHA_LEAF -> MatchaLeafTheme
    AppTheme.SUNSET_AMBER -> SunsetAmberTheme
    AppTheme.ROYAL_VIOLET -> RoyalVioletTheme
    AppTheme.OCEAN_SKY -> OceanSkyTheme
    AppTheme.CORAL_FLAME -> CoralFlameTheme
    AppTheme.CRIMSON_ROSE -> CrimsonRoseTheme
    AppTheme.CYBER_MINT -> CyberMintTheme
    AppTheme.SLATE_MONO -> SlateMonoTheme
    AppTheme.CATPPUCCIN -> CatppuccinTheme
    AppTheme.TOKYO_NIGHT -> TokyoNightTheme
    AppTheme.NORD -> NordTheme
    AppTheme.LAVENDER -> LavenderTheme
    AppTheme.MIDNIGHT_DUSK -> MidnightDuskTheme
    AppTheme.TEAL_TURQUOISE -> TealTurquoiseTheme
    AppTheme.TAKO -> TakoTheme
    AppTheme.YOTSUBA -> YotsubaTheme
    AppTheme.MONET -> GoldenSandTheme
}
