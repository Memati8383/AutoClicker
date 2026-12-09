package com.example.autoclicker.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf

private val DarkScheme = darkColorScheme(
    primary = Volt,
    onPrimary = ColorTokens.Ink,
    primaryContainer = VoltSoft,
    onPrimaryContainer = VoltInk,
    secondary = Mint,
    onSecondary = ColorTokens.Ink,
    secondaryContainer = ColorTokens.MintSoft,
    onSecondaryContainer = Mint,
    tertiary = Amber,
    onTertiary = ColorTokens.Ink,
    background = Graphite950,
    onBackground = Mist100,
    surface = Graphite900,
    onSurface = Mist100,
    surfaceVariant = Graphite800,
    onSurfaceVariant = Mist400,
    outline = Graphite600,
    outlineVariant = Graphite700,
    error = Coral,
    onError = ColorTokens.Ink,
    errorContainer = ColorTokens.CoralSoft,
    onErrorContainer = Coral,
    inverseSurface = Mist100,
    inverseOnSurface = Graphite950,
    scrim = ColorTokens.Ink,
)

private val LightScheme = lightColorScheme(
    primary = VoltDeep,
    onPrimary = ColorTokens.Paper,
    primaryContainer = ColorTokens.VoltPale,
    onPrimaryContainer = ColorTokens.VoltInkDeep,
    secondary = MintDeep,
    onSecondary = ColorTokens.Paper,
    secondaryContainer = ColorTokens.MintPale,
    onSecondaryContainer = MintDeep,
    tertiary = AmberDeep,
    onTertiary = ColorTokens.Paper,
    background = Paper50,
    onBackground = Ink900,
    surface = Paper100,
    onSurface = Ink900,
    surfaceVariant = Paper200,
    onSurfaceVariant = Ink600,
    outline = Paper300,
    outlineVariant = ColorTokens.PaperBorder,
    error = CoralDeep,
    onError = ColorTokens.Paper,
    errorContainer = ColorTokens.CoralPale,
    onErrorContainer = CoralDeep,
    inverseSurface = Ink900,
    inverseOnSurface = Paper50,
    scrim = ColorTokens.Ink,
)

private val DarkExtras = ExtraColors(
    success = Mint,
    successSoft = ColorTokens.MintSoft,
    warning = Amber,
    warningSoft = ColorTokens.AmberSoft,
    sunken = ColorTokens.Graphite975,
    faint = Mist600,
    halo = Volt,
)

private val LightExtras = ExtraColors(
    success = MintDeep,
    successSoft = ColorTokens.MintPale,
    warning = AmberDeep,
    warningSoft = ColorTokens.AmberPale,
    sunken = ColorTokens.PaperSunken,
    faint = Ink400,
    halo = VoltDeep,
)

val LocalExtraColors = staticCompositionLocalOf { DarkExtras }

@Composable
fun AutoclickerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkScheme else LightScheme
    val extras = if (darkTheme) DarkExtras else LightExtras
    val motion = rememberMotion()

    CompositionLocalProvider(
        LocalExtraColors provides extras,
        LocalMotion provides motion,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            content = content,
        )
    }
}
