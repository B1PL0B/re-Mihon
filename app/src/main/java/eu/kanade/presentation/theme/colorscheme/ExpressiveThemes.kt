package eu.kanade.presentation.theme.colorscheme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import tachiyomi.presentation.core.theme.ExpressivePalette

internal class ExpressiveThemeSpec(
    override val darkScheme: ColorScheme,
    override val lightScheme: ColorScheme,
    override val darkPalette: ExpressivePalette,
    override val lightPalette: ExpressivePalette,
) : BaseColorScheme()

private val DarkText = Color(0xFFF2F3F8)
private val DarkSubtext = Color(0xFFA2A6B8)
private val OnDarkPastel = Color(0xFF14172B)
private val LightText = Color(0xFF161822)
private val LightSubtext = Color(0xFF5A6075)
private val LightError = Color(0xFFB3261E)
private val DarkError = Color(0xFFFFB4AB)
private val OnDarkError = Color(0xFF690005)

private fun buildExpressiveTheme(
    // Dark tokens
    darkBg: Color,
    darkSurface: Color,
    darkSurfaceHover: Color,
    darkIconBtn: Color,
    darkNavDock: Color,
    darkNavPill: Color,
    darkPrimary: Color,
    darkOnPrimary: Color = OnDarkPastel,
    darkHeroBtn: Color,
    darkAccents: List<Color>,
    // Light tokens
    lightBg: Color,
    lightSurface: Color = Color.White,
    lightSurfaceHover: Color,
    lightIconBtn: Color,
    lightNavDock: Color = Color.White,
    lightNavPill: Color,
    lightPrimary: Color,
    lightPrimaryContainer: Color,
    lightOnPrimaryContainer: Color,
    lightAccents: List<Color>,
    lightOnAccent: Color,
): ExpressiveThemeSpec {
    val darkPalette = ExpressivePalette(
        isDark = true,
        bg = darkBg,
        surface = darkSurface,
        surfaceHover = darkSurfaceHover,
        iconButton = darkIconBtn,
        navDock = darkNavDock,
        navDockPill = darkNavPill,
        navDockBorder = Color(0x14FFFFFF),
        heroContainer = darkPrimary,
        onHeroContainer = darkOnPrimary,
        heroButton = darkHeroBtn,
        onHeroButton = darkPrimary,
        accents = darkAccents,
        onAccent = OnDarkPastel,
        primaryAccent = darkPrimary,
        onPrimaryAccent = darkOnPrimary,
    )

    val lightPalette = ExpressivePalette(
        isDark = false,
        bg = lightBg,
        surface = lightSurface,
        surfaceHover = lightSurfaceHover,
        iconButton = lightIconBtn,
        navDock = lightNavDock,
        navDockPill = lightNavPill,
        navDockBorder = Color(0x12161822),
        heroContainer = lightPrimaryContainer,
        onHeroContainer = lightOnPrimaryContainer,
        heroButton = lightPrimary,
        onHeroButton = Color.White,
        accents = lightAccents,
        onAccent = lightOnAccent,
        primaryAccent = lightPrimary,
        onPrimaryAccent = Color.White,
    )

    val darkScheme = darkColorScheme(
        primary = darkPrimary,
        onPrimary = darkOnPrimary,
        primaryContainer = darkNavPill,
        onPrimaryContainer = DarkText,
        secondary = darkAccents[1],
        onSecondary = OnDarkPastel,
        secondaryContainer = darkNavPill,
        onSecondaryContainer = DarkText,
        tertiary = darkAccents[2],
        onTertiary = OnDarkPastel,
        tertiaryContainer = darkSurfaceHover,
        onTertiaryContainer = DarkText,
        background = darkBg,
        onBackground = DarkText,
        surface = darkBg,
        onSurface = DarkText,
        surfaceVariant = darkSurface,
        onSurfaceVariant = DarkSubtext,
        surfaceContainerLowest = darkBg,
        surfaceContainerLow = darkSurface,
        surfaceContainer = darkSurface,
        surfaceContainerHigh = darkNavDock,
        surfaceContainerHighest = darkIconBtn,
        outline = lerp(darkIconBtn, darkPrimary, 0.36f),
        outlineVariant = lerp(darkSurface, darkPrimary, 0.16f),
        error = DarkError,
        onError = OnDarkError,
        errorContainer = Color(0xFF93000A),
        onErrorContainer = Color(0xFFFFDAD6),
        inverseSurface = Color(0xFFE6E7F0),
        inverseOnSurface = Color(0xFF1A1C24),
        inversePrimary = lightPrimary,
    )

    val lightScheme = lightColorScheme(
        primary = lightPrimary,
        onPrimary = Color.White,
        primaryContainer = lightPrimaryContainer,
        onPrimaryContainer = lightOnPrimaryContainer,
        secondary = lightAccents[1],
        onSecondary = lightOnAccent,
        secondaryContainer = lightNavPill,
        onSecondaryContainer = lightOnPrimaryContainer,
        tertiary = lightAccents[2],
        onTertiary = lightOnAccent,
        tertiaryContainer = lightSurfaceHover,
        onTertiaryContainer = LightText,
        background = lightBg,
        onBackground = LightText,
        surface = lightBg,
        onSurface = LightText,
        surfaceVariant = lightIconBtn,
        onSurfaceVariant = LightSubtext,
        surfaceContainerLowest = Color.White,
        surfaceContainerLow = lightSurface,
        surfaceContainer = lightSurface,
        surfaceContainerHigh = lightSurfaceHover,
        surfaceContainerHighest = lightIconBtn,
        outline = lerp(lightIconBtn, lightPrimary, 0.30f),
        outlineVariant = lerp(lightIconBtn, LightText, 0.10f),
        error = LightError,
        onError = Color.White,
        errorContainer = Color(0xFFF9DEDC),
        onErrorContainer = Color(0xFF410E0B),
        inverseSurface = Color(0xFF232530),
        inverseOnSurface = Color(0xFFF2F3F8),
        inversePrimary = darkPrimary,
    )

    return ExpressiveThemeSpec(
        darkScheme = darkScheme,
        lightScheme = lightScheme,
        darkPalette = darkPalette,
        lightPalette = lightPalette,
    )
}

// 1. Indigo Pulse (Exact match to mihon_m3_expressive_unified_redesign.html)
internal val IndigoPulseTheme by lazy {
    buildExpressiveTheme(
        darkBg = Color(0xFF0C0D12),
        darkSurface = Color(0xFF17181F),
        darkSurfaceHover = Color(0xFF1E202A),
        darkIconBtn = Color(0xFF22242E),
        darkNavDock = Color(0xFF1C1D25),
        darkNavPill = Color(0xFF353A55),
        darkPrimary = Color(0xFFB8C4FF),
        darkHeroBtn = Color(0xFF1A234E),
        darkAccents = listOf(
            Color(0xFFB8C4FF),
            Color(0xFFFFB4C6),
            Color(0xFFA8E6BE),
            Color(0xFFFFD49A),
            Color(0xFFD4B8FF),
            Color(0xFF9ADBF0),
        ),
        lightBg = Color(0xFFF4F6FC),
        lightSurfaceHover = Color(0xFFEBEEF8),
        lightIconBtn = Color(0xFFE4E8F5),
        lightNavPill = Color(0xFFDCE2FF),
        lightPrimary = Color(0xFF3C50B5),
        lightPrimaryContainer = Color(0xFFDCE2FF),
        lightOnPrimaryContainer = Color(0xFF131D4E),
        lightAccents = listOf(
            Color(0xFFD5DCFF),
            Color(0xFFFFD7E2),
            Color(0xFFC8F1D7),
            Color(0xFFFFE5C2),
            Color(0xFFE7D6FF),
            Color(0xFFCBEBF8),
        ),
        lightOnAccent = Color(0xFF14182C),
    )
}

// 2. Sakura Blush
internal val SakuraBlushTheme by lazy {
    buildExpressiveTheme(
        darkBg = Color(0xFF120C10),
        darkSurface = Color(0xFF1D151A),
        darkSurfaceHover = Color(0xFF261C22),
        darkIconBtn = Color(0xFF2A2026),
        darkNavDock = Color(0xFF22181E),
        darkNavPill = Color(0xFF4F3040),
        darkPrimary = Color(0xFFFFB4C6),
        darkHeroBtn = Color(0xFF4B162B),
        darkAccents = listOf(
            Color(0xFFFFB4C6),
            Color(0xFFD4B8FF),
            Color(0xFFFFD49A),
            Color(0xFFA8E6BE),
            Color(0xFFB8C4FF),
            Color(0xFFFFABBE),
        ),
        lightBg = Color(0xFFFDF4F7),
        lightSurfaceHover = Color(0xFFF6E8ED),
        lightIconBtn = Color(0xFFF1E1E7),
        lightNavPill = Color(0xFFFFD8E3),
        lightPrimary = Color(0xFFB53860),
        lightPrimaryContainer = Color(0xFFFFD8E3),
        lightOnPrimaryContainer = Color(0xFF3F0C20),
        lightAccents = listOf(
            Color(0xFFFFD6E1),
            Color(0xFFEAD9FF),
            Color(0xFFFFE6C7),
            Color(0xFFCBF2DA),
            Color(0xFFD9E1FF),
            Color(0xFFFFCFD9),
        ),
        lightOnAccent = Color(0xFF2B121C),
    )
}

// 3. Matcha Leaf
internal val MatchaLeafTheme by lazy {
    buildExpressiveTheme(
        darkBg = Color(0xFF0C120F),
        darkSurface = Color(0xFF151E19),
        darkSurfaceHover = Color(0xFF1C2721),
        darkIconBtn = Color(0xFF202C25),
        darkNavDock = Color(0xFF18221D),
        darkNavPill = Color(0xFF2B4A38),
        darkPrimary = Color(0xFFA8E6BE),
        darkHeroBtn = Color(0xFF123F27),
        darkAccents = listOf(
            Color(0xFFA8E6BE),
            Color(0xFFFFD49A),
            Color(0xFF9ADBF0),
            Color(0xFFFFB4C6),
            Color(0xFFB8C4FF),
            Color(0xFFCFEBB0),
        ),
        lightBg = Color(0xFFF2F9F4),
        lightSurfaceHover = Color(0xFFE4F0E8),
        lightIconBtn = Color(0xFFDCEAE1),
        lightNavPill = Color(0xFFC8EED6),
        lightPrimary = Color(0xFF1E6E46),
        lightPrimaryContainer = Color(0xFFC8EED6),
        lightOnPrimaryContainer = Color(0xFF0A2E1B),
        lightAccents = listOf(
            Color(0xFFC6F0D5),
            Color(0xFFFFE6C4),
            Color(0xFFCBEBF7),
            Color(0xFFFFD8E2),
            Color(0xFFD9E0FF),
            Color(0xFFDCF0C7),
        ),
        lightOnAccent = Color(0xFF10241A),
    )
}

// 4. Sunset Amber
internal val SunsetAmberTheme by lazy {
    buildExpressiveTheme(
        darkBg = Color(0xFF120F0B),
        darkSurface = Color(0xFF1C1712),
        darkSurfaceHover = Color(0xFF251F18),
        darkIconBtn = Color(0xFF2A231B),
        darkNavDock = Color(0xFF211B15),
        darkNavPill = Color(0xFF4F3E28),
        darkPrimary = Color(0xFFFFD49A),
        darkHeroBtn = Color(0xFF4D2E0A),
        darkAccents = listOf(
            Color(0xFFFFD49A),
            Color(0xFFFFB4A2),
            Color(0xFFA8E6BE),
            Color(0xFFFFB4C6),
            Color(0xFFD4B8FF),
            Color(0xFF9ADBF0),
        ),
        lightBg = Color(0xFFFCF6EF),
        lightSurfaceHover = Color(0xFFF3EAE0),
        lightIconBtn = Color(0xFFEDE2D6),
        lightNavPill = Color(0xFFFFE2BA),
        lightPrimary = Color(0xFF995400),
        lightPrimaryContainer = Color(0xFFFFE2BA),
        lightOnPrimaryContainer = Color(0xFF331B00),
        lightAccents = listOf(
            Color(0xFFFFE1B8),
            Color(0xFFFFD9CF),
            Color(0xFFC9F1D8),
            Color(0xFFFFD6E1),
            Color(0xFFE9DAFF),
            Color(0xFFCDECF7),
        ),
        lightOnAccent = Color(0xFF2B1C0B),
    )
}

// 5. Royal Violet
internal val RoyalVioletTheme by lazy {
    buildExpressiveTheme(
        darkBg = Color(0xFF0E0C14),
        darkSurface = Color(0xFF191522),
        darkSurfaceHover = Color(0xFF221D2E),
        darkIconBtn = Color(0xFF262133),
        darkNavDock = Color(0xFF1E1A28),
        darkNavPill = Color(0xFF3E325D),
        darkPrimary = Color(0xFFD4B8FF),
        darkHeroBtn = Color(0xFF2E1A5C),
        darkAccents = listOf(
            Color(0xFFD4B8FF),
            Color(0xFFFFB4C6),
            Color(0xFFB8C4FF),
            Color(0xFF9ADBF0),
            Color(0xFFA8E6BE),
            Color(0xFFFFD49A),
        ),
        lightBg = Color(0xFFF6F2FC),
        lightSurfaceHover = Color(0xFFECE5F6),
        lightIconBtn = Color(0xFFE5DCF2),
        lightNavPill = Color(0xFFE6D6FF),
        lightPrimary = Color(0xFF6238B0),
        lightPrimaryContainer = Color(0xFFE6D6FF),
        lightOnPrimaryContainer = Color(0xFF230B4D),
        lightAccents = listOf(
            Color(0xFFE6D6FF),
            Color(0xFFFFD7E2),
            Color(0xFFD7DFFF),
            Color(0xFFCBEBF8),
            Color(0xFFC9F2D9),
            Color(0xFFFFE5C2),
        ),
        lightOnAccent = Color(0xFF1E1333),
    )
}

// 6. Ocean Sky
internal val OceanSkyTheme by lazy {
    buildExpressiveTheme(
        darkBg = Color(0xFF0A1014),
        darkSurface = Color(0xFF131C22),
        darkSurfaceHover = Color(0xFF1B262E),
        darkIconBtn = Color(0xFF1F2B34),
        darkNavDock = Color(0xFF162027),
        darkNavPill = Color(0xFF264454),
        darkPrimary = Color(0xFF9ADBF0),
        darkHeroBtn = Color(0xFF0E384A),
        darkAccents = listOf(
            Color(0xFF9ADBF0),
            Color(0xFFB8C4FF),
            Color(0xFFA8E6BE),
            Color(0xFFFFD49A),
            Color(0xFFD4B8FF),
            Color(0xFFFFB4C6),
        ),
        lightBg = Color(0xFFF0F8FB),
        lightSurfaceHover = Color(0xFFE3EFF5),
        lightIconBtn = Color(0xFFDAE9F0),
        lightNavPill = Color(0xFFC8EBF7),
        lightPrimary = Color(0xFF006480),
        lightPrimaryContainer = Color(0xFFC8EBF7),
        lightOnPrimaryContainer = Color(0xFF002430),
        lightAccents = listOf(
            Color(0xFFC6EAF7),
            Color(0xFFD6DEFF),
            Color(0xFFC8F1D7),
            Color(0xFFFFE5C2),
            Color(0xFFE7D6FF),
            Color(0xFFFFD7E2),
        ),
        lightOnAccent = Color(0xFF0C222B),
    )
}

// 7. Coral Flame
internal val CoralFlameTheme by lazy {
    buildExpressiveTheme(
        darkBg = Color(0xFF130E0C),
        darkSurface = Color(0xFF1E1714),
        darkSurfaceHover = Color(0xFF281F1B),
        darkIconBtn = Color(0xFF2D231F),
        darkNavDock = Color(0xFF231B18),
        darkNavPill = Color(0xFF54332A),
        darkPrimary = Color(0xFFFFAB91),
        darkHeroBtn = Color(0xFF521E10),
        darkAccents = listOf(
            Color(0xFFFFAB91),
            Color(0xFFFFD49A),
            Color(0xFFFFB4C6),
            Color(0xFFA8E6BE),
            Color(0xFFD4B8FF),
            Color(0xFF9ADBF0),
        ),
        lightBg = Color(0xFFFDF4F1),
        lightSurfaceHover = Color(0xFFF4E7E2),
        lightIconBtn = Color(0xFFEFE0DA),
        lightNavPill = Color(0xFFFFDBD0),
        lightPrimary = Color(0xFFB33B1D),
        lightPrimaryContainer = Color(0xFFFFDBD0),
        lightOnPrimaryContainer = Color(0xFF3E0F04),
        lightAccents = listOf(
            Color(0xFFFFD9CE),
            Color(0xFFFFE6C2),
            Color(0xFFFFD7E2),
            Color(0xFFC9F1D8),
            Color(0xFFE7D6FF),
            Color(0xFFCBEBF8),
        ),
        lightOnAccent = Color(0xFF2E140D),
    )
}

// 8. Crimson Rose
internal val CrimsonRoseTheme by lazy {
    buildExpressiveTheme(
        darkBg = Color(0xFF120C0E),
        darkSurface = Color(0xFF1D1417),
        darkSurfaceHover = Color(0xFF271B1F),
        darkIconBtn = Color(0xFF2C1F24),
        darkNavDock = Color(0xFF22171B),
        darkNavPill = Color(0xFF542938),
        darkPrimary = Color(0xFFFF8FA3),
        darkHeroBtn = Color(0xFF4F1124),
        darkAccents = listOf(
            Color(0xFFFF8FA3),
            Color(0xFFD4B8FF),
            Color(0xFFFFD49A),
            Color(0xFF9ADBF0),
            Color(0xFFA8E6BE),
            Color(0xFFB8C4FF),
        ),
        lightBg = Color(0xFFFDF3F5),
        lightSurfaceHover = Color(0xFFF5E6E9),
        lightIconBtn = Color(0xFFEEDFE3),
        lightNavPill = Color(0xFFFFD6DF),
        lightPrimary = Color(0xFFA41C3D),
        lightPrimaryContainer = Color(0xFFFFD6DF),
        lightOnPrimaryContainer = Color(0xFF3B0312),
        lightAccents = listOf(
            Color(0xFFFFD4DE),
            Color(0xFFE7D6FF),
            Color(0xFFFFE5C2),
            Color(0xFFCBEBF8),
            Color(0xFFC9F1D8),
            Color(0xFFD6DEFF),
        ),
        lightOnAccent = Color(0xFF2C0E17),
    )
}

// 9. Cyber Mint
internal val CyberMintTheme by lazy {
    buildExpressiveTheme(
        darkBg = Color(0xFF0A1112),
        darkSurface = Color(0xFF121C1E),
        darkSurfaceHover = Color(0xFF192629),
        darkIconBtn = Color(0xFF1E2D30),
        darkNavDock = Color(0xFF162225),
        darkNavPill = Color(0xFF224B43),
        darkPrimary = Color(0xFF6EE7C8),
        darkHeroBtn = Color(0xFF0B3D32),
        darkAccents = listOf(
            Color(0xFF6EE7C8),
            Color(0xFF9ADBF0),
            Color(0xFFB8C4FF),
            Color(0xFFA8E6BE),
            Color(0xFFFFD49A),
            Color(0xFFD4B8FF),
        ),
        lightBg = Color(0xFFEEFAF7),
        lightSurfaceHover = Color(0xFFE0F1ED),
        lightIconBtn = Color(0xFFD7EAE5),
        lightNavPill = Color(0xFFC2F3E5),
        lightPrimary = Color(0xFF006B55),
        lightPrimaryContainer = Color(0xFFC2F3E5),
        lightOnPrimaryContainer = Color(0xFF00261D),
        lightAccents = listOf(
            Color(0xFFBDF2E3),
            Color(0xFFC6EAF7),
            Color(0xFFD6DEFF),
            Color(0xFFC8F1D7),
            Color(0xFFFFE6C2),
            Color(0xFFE7D6FF),
        ),
        lightOnAccent = Color(0xFF09241E),
    )
}

// 10. Golden Sand
internal val GoldenSandTheme by lazy {
    buildExpressiveTheme(
        darkBg = Color(0xFF11100B),
        darkSurface = Color(0xFF1C1A12),
        darkSurfaceHover = Color(0xFF262319),
        darkIconBtn = Color(0xFF2B271C),
        darkNavDock = Color(0xFF211E15),
        darkNavPill = Color(0xFF4C4223),
        darkPrimary = Color(0xFFF2D27C),
        darkHeroBtn = Color(0xFF423308),
        darkAccents = listOf(
            Color(0xFFF2D27C),
            Color(0xFFFFD49A),
            Color(0xFFA8E6BE),
            Color(0xFFFFB4C6),
            Color(0xFF9ADBF0),
            Color(0xFFD4B8FF),
        ),
        lightBg = Color(0xFFFBF7EC),
        lightSurfaceHover = Color(0xFFF2ECDC),
        lightIconBtn = Color(0xFFECE4D2),
        lightNavPill = Color(0xFFF7E6B2),
        lightPrimary = Color(0xFF7B5C00),
        lightPrimaryContainer = Color(0xFFF7E6B2),
        lightOnPrimaryContainer = Color(0xFF291D00),
        lightAccents = listOf(
            Color(0xFFF7E6B2),
            Color(0xFFFFE5C2),
            Color(0xFFC9F1D8),
            Color(0xFFFFD7E2),
            Color(0xFFCBEBF8),
            Color(0xFFE7D6FF),
        ),
        lightOnAccent = Color(0xFF261E07),
    )
}

// 11. Slate Mono
internal val SlateMonoTheme by lazy {
    buildExpressiveTheme(
        darkBg = Color(0xFF0D0E10),
        darkSurface = Color(0xFF17181B),
        darkSurfaceHover = Color(0xFF202226),
        darkIconBtn = Color(0xFF25272C),
        darkNavDock = Color(0xFF1B1D21),
        darkNavPill = Color(0xFF3A3D45),
        darkPrimary = Color(0xFFD8DCE6),
        darkHeroBtn = Color(0xFF23252C),
        darkAccents = listOf(
            Color(0xFFD8DCE6),
            Color(0xFFBFC5D2),
            Color(0xFFE2E5EC),
            Color(0xFFCAD0DC),
            Color(0xFFD1D5DF),
            Color(0xFFC5CBD6),
        ),
        lightBg = Color(0xFFF5F5F7),
        lightSurfaceHover = Color(0xFFEBECEF),
        lightIconBtn = Color(0xFFE2E4E9),
        lightNavPill = Color(0xFFD9DCE3),
        lightPrimary = Color(0xFF272A32),
        lightPrimaryContainer = Color(0xFFDCDEE5),
        lightOnPrimaryContainer = Color(0xFF121418),
        lightAccents = listOf(
            Color(0xFFDCDEE5),
            Color(0xFFE5E7EC),
            Color(0xFFD4D7DF),
            Color(0xFFDFE2E8),
            Color(0xFFD8DBE3),
            Color(0xFFE2E4EA),
        ),
        lightOnAccent = Color(0xFF15171C),
    )
}

// 12. Catppuccin (Mocha / Latte)
internal val CatppuccinTheme by lazy {
    buildExpressiveTheme(
        darkBg = Color(0xFF11111B),
        darkSurface = Color(0xFF1E1E2E),
        darkSurfaceHover = Color(0xFF27273A),
        darkIconBtn = Color(0xFF313244),
        darkNavDock = Color(0xFF181825),
        darkNavPill = Color(0xFF453B62),
        darkPrimary = Color(0xFFCBA6F7),
        darkHeroBtn = Color(0xFF35284E),
        darkAccents = listOf(
            Color(0xFFCBA6F7),
            Color(0xFFF5C2E7),
            Color(0xFFA6E3A1),
            Color(0xFFF9E2AF),
            Color(0xFF89B4FA),
            Color(0xFF94E2D5),
        ),
        lightBg = Color(0xFFEFF1F5),
        lightSurfaceHover = Color(0xFFE6E9EF),
        lightIconBtn = Color(0xFFDCE0E8),
        lightNavPill = Color(0xFFE6DAF9),
        lightPrimary = Color(0xFF8839EF),
        lightPrimaryContainer = Color(0xFFE6DAF9),
        lightOnPrimaryContainer = Color(0xFF2E0B5C),
        lightAccents = listOf(
            Color(0xFFE6DAF9),
            Color(0xFFFAD7F0),
            Color(0xFFD1F0CE),
            Color(0xFFF9ECCB),
            Color(0xFFCFE0FB),
            Color(0xFFC9EEE8),
        ),
        lightOnAccent = Color(0xFF1E1E2E),
    )
}

// 13. Tokyo Night
internal val TokyoNightTheme by lazy {
    buildExpressiveTheme(
        darkBg = Color(0xFF10121C),
        darkSurface = Color(0xFF1A1B26),
        darkSurfaceHover = Color(0xFF24283B),
        darkIconBtn = Color(0xFF292E42),
        darkNavDock = Color(0xFF161822),
        darkNavPill = Color(0xFF33416B),
        darkPrimary = Color(0xFF7AA2F7),
        darkHeroBtn = Color(0xFF1E2D56),
        darkAccents = listOf(
            Color(0xFF7AA2F7),
            Color(0xFFBB9AF7),
            Color(0xFF9ECE6A),
            Color(0xFFE0AF68),
            Color(0xFF7DCFFF),
            Color(0xFFF7768E),
        ),
        lightBg = Color(0xFFF0F2FA),
        lightSurfaceHover = Color(0xFFE3E7F5),
        lightIconBtn = Color(0xFFD9DFEF),
        lightNavPill = Color(0xFFD4E1FC),
        lightPrimary = Color(0xFF2E59B5),
        lightPrimaryContainer = Color(0xFFD4E1FC),
        lightOnPrimaryContainer = Color(0xFF0E214F),
        lightAccents = listOf(
            Color(0xFFD4E1FC),
            Color(0xFFE5DAFC),
            Color(0xFFDCECC6),
            Color(0xFFF4E1C3),
            Color(0xFFCBEEFB),
            Color(0xFFFCD6DE),
        ),
        lightOnAccent = Color(0xFF161824),
    )
}

// 14. Nord (Arctic Frost)
internal val NordTheme by lazy {
    buildExpressiveTheme(
        darkBg = Color(0xFF191D24),
        darkSurface = Color(0xFF232831),
        darkSurfaceHover = Color(0xFF2E3440),
        darkIconBtn = Color(0xFF353C49),
        darkNavDock = Color(0xFF20252E),
        darkNavPill = Color(0xFF374C5C),
        darkPrimary = Color(0xFF88C0D0),
        darkHeroBtn = Color(0xFF213C4A),
        darkAccents = listOf(
            Color(0xFF88C0D0),
            Color(0xFF81A1C1),
            Color(0xFFA3BE8C),
            Color(0xFFEBCB8B),
            Color(0xFFB48EAD),
            Color(0xFFBF616A),
        ),
        lightBg = Color(0xFFECEFF4),
        lightSurfaceHover = Color(0xFFE5E9F0),
        lightIconBtn = Color(0xFFD8DEE9),
        lightNavPill = Color(0xFFCEE4EB),
        lightPrimary = Color(0xFF396F82),
        lightPrimaryContainer = Color(0xFFCEE4EB),
        lightOnPrimaryContainer = Color(0xFF102A33),
        lightAccents = listOf(
            Color(0xFFCEE4EB),
            Color(0xFFD1DDEA),
            Color(0xFFDCE7D2),
            Color(0xFFF5E9CD),
            Color(0xFFE7D8E5),
            Color(0xFFEFD2D5),
        ),
        lightOnAccent = Color(0xFF1D222B),
    )
}

// 15. Lavender
internal val LavenderTheme by lazy {
    buildExpressiveTheme(
        darkBg = Color(0xFF12101A),
        darkSurface = Color(0xFF1C1826),
        darkSurfaceHover = Color(0xFF262133),
        darkIconBtn = Color(0xFF2E283D),
        darkNavDock = Color(0xFF1F1A2A),
        darkNavPill = Color(0xFF473763),
        darkPrimary = Color(0xFFD0BCFF),
        darkHeroBtn = Color(0xFF342254),
        darkAccents = listOf(
            Color(0xFFD0BCFF),
            Color(0xFFF2B8EA),
            Color(0xFFB4E5C7),
            Color(0xFFFFD8A8),
            Color(0xFFAAD7F8),
            Color(0xFFE2C6FF),
        ),
        lightBg = Color(0xFFF6F2FC),
        lightSurfaceHover = Color(0xFFECE5F6),
        lightIconBtn = Color(0xFFE3DAF2),
        lightNavPill = Color(0xFFE6DCFF),
        lightPrimary = Color(0xFF6741B8),
        lightPrimaryContainer = Color(0xFFE6DCFF),
        lightOnPrimaryContainer = Color(0xFF230F4F),
        lightAccents = listOf(
            Color(0xFFE6DCFF),
            Color(0xFFF8DFF4),
            Color(0xFFD0F0DC),
            Color(0xFFFFEAD0),
            Color(0xFFCDE9FB),
            Color(0xFFEEE0FF),
        ),
        lightOnAccent = Color(0xFF1D162B),
    )
}

// 16. Midnight Dusk
internal val MidnightDuskTheme by lazy {
    buildExpressiveTheme(
        darkBg = Color(0xFF140E14),
        darkSurface = Color(0xFF201721),
        darkSurfaceHover = Color(0xFF2B1F2C),
        darkIconBtn = Color(0xFF342535),
        darkNavDock = Color(0xFF231924),
        darkNavPill = Color(0xFF5A2E4B),
        darkPrimary = Color(0xFFF098C8),
        darkHeroBtn = Color(0xFF481B39),
        darkAccents = listOf(
            Color(0xFFF098C8),
            Color(0xFFFFB4A2),
            Color(0xFFB6E3C6),
            Color(0xFFFFD59E),
            Color(0xFFD5B4F8),
            Color(0xFFA6D8F0),
        ),
        lightBg = Color(0xFFFBF2F7),
        lightSurfaceHover = Color(0xFFF4E4ED),
        lightIconBtn = Color(0xFFECD6E2),
        lightNavPill = Color(0xFFFAD8EB),
        lightPrimary = Color(0xFF9C276B),
        lightPrimaryContainer = Color(0xFFFAD8EB),
        lightOnPrimaryContainer = Color(0xFF3B0927),
        lightAccents = listOf(
            Color(0xFFFAD8EB),
            Color(0xFFFFDFD8),
            Color(0xFFD2F0DC),
            Color(0xFFFFE8C9),
            Color(0xFFE9D8FC),
            Color(0xFFCFEBF8),
        ),
        lightOnAccent = Color(0xFF291421),
    )
}

// 17. Teal & Turquoise
internal val TealTurquoiseTheme by lazy {
    buildExpressiveTheme(
        darkBg = Color(0xFF0A1415),
        darkSurface = Color(0xFF122123),
        darkSurfaceHover = Color(0xFF192D30),
        darkIconBtn = Color(0xFF20373A),
        darkNavDock = Color(0xFF142426),
        darkNavPill = Color(0xFF1B5257),
        darkPrimary = Color(0xFF66E0D6),
        darkHeroBtn = Color(0xFF0E3F43),
        darkAccents = listOf(
            Color(0xFF66E0D6),
            Color(0xFF8DD8F8),
            Color(0xFFA6E6B8),
            Color(0xFFFFD79E),
            Color(0xFFFFB5C8),
            Color(0xFFCDB8FF),
        ),
        lightBg = Color(0xFFEFF9F8),
        lightSurfaceHover = Color(0xFFDFEFED),
        lightIconBtn = Color(0xFFD2E7E5),
        lightNavPill = Color(0xFFC2F0EC),
        lightPrimary = Color(0xFF006B65),
        lightPrimaryContainer = Color(0xFFC2F0EC),
        lightOnPrimaryContainer = Color(0xFF002523),
        lightAccents = listOf(
            Color(0xFFC2F0EC),
            Color(0xFFCCECFA),
            Color(0xFFCEF2D8),
            Color(0xFFFFE8C7),
            Color(0xFFFFDAE4),
            Color(0xFFE5DCFF),
        ),
        lightOnAccent = Color(0xFF082120),
    )
}

// 18. Tako
internal val TakoTheme by lazy {
    buildExpressiveTheme(
        darkBg = Color(0xFF15131E),
        darkSurface = Color(0xFF211E2E),
        darkSurfaceHover = Color(0xFF2C283C),
        darkIconBtn = Color(0xFF342F47),
        darkNavDock = Color(0xFF1E1B2B),
        darkNavPill = Color(0xFF533E2C),
        darkPrimary = Color(0xFFF3B375),
        darkHeroBtn = Color(0xFF472E14),
        darkAccents = listOf(
            Color(0xFFF3B375),
            Color(0xFFE6A4C8),
            Color(0xFF9EDBBA),
            Color(0xFFF5D88E),
            Color(0xFFB3B8F5),
            Color(0xFF96D4EB),
        ),
        lightBg = Color(0xFFF8F4F1),
        lightSurfaceHover = Color(0xFFEFE7E1),
        lightIconBtn = Color(0xFFE7DCD4),
        lightNavPill = Color(0xFFFCE1C5),
        lightPrimary = Color(0xFF8C4E12),
        lightPrimaryContainer = Color(0xFFFCE1C5),
        lightOnPrimaryContainer = Color(0xFF321800),
        lightAccents = listOf(
            Color(0xFFFCE1C5),
            Color(0xFFF4DAE8),
            Color(0xFFCEEEDB),
            Color(0xFFFAF0CB),
            Color(0xFFDADDFB),
            Color(0xFFC9EAF6),
        ),
        lightOnAccent = Color(0xFF251A12),
    )
}

// 19. Yotsuba
internal val YotsubaTheme by lazy {
    buildExpressiveTheme(
        darkBg = Color(0xFF14100C),
        darkSurface = Color(0xFF201A14),
        darkSurfaceHover = Color(0xFF2B231B),
        darkIconBtn = Color(0xFF342A21),
        darkNavDock = Color(0xFF1D1712),
        darkNavPill = Color(0xFF573B21),
        darkPrimary = Color(0xFFFFB76B),
        darkHeroBtn = Color(0xFF4A2C0A),
        darkAccents = listOf(
            Color(0xFFFFB76B),
            Color(0xFFFFD68A),
            Color(0xFF9EE3B0),
            Color(0xFFFFA8A8),
            Color(0xFF9BD4F0),
            Color(0xFFD9B8FF),
        ),
        lightBg = Color(0xFFFFF8F2),
        lightSurfaceHover = Color(0xFFF6ECE2),
        lightIconBtn = Color(0xFFEEE0D2),
        lightNavPill = Color(0xFFFFDFBE),
        lightPrimary = Color(0xFF9D4B00),
        lightPrimaryContainer = Color(0xFFFFDFBE),
        lightOnPrimaryContainer = Color(0xFF351600),
        lightAccents = listOf(
            Color(0xFFFFDFBE),
            Color(0xFFFFEFC8),
            Color(0xFFCFF0D8),
            Color(0xFFFFD6D6),
            Color(0xFFCBE7F6),
            Color(0xFFEADBFF),
        ),
        lightOnAccent = Color(0xFF27190E),
    )
}
