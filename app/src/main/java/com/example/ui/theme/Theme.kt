package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = SlStampGreen,
    onPrimary = SlColumn,
    primaryContainer = SlStampGreenWash,
    onPrimaryContainer = SlStampGreenInk,
    secondary = SlStampClay,
    onSecondary = SlColumn,
    secondaryContainer = SlStampClayWash,
    onSecondaryContainer = Color(0xFF4A2110),
    tertiary = SlVellumGold,
    onTertiary = SlColumn,
    tertiaryContainer = SlVellumGoldWash,
    onTertiaryContainer = Color(0xFF3E2E0C),
    error = SlAlert,
    onError = SlColumn,
    errorContainer = SlAlertWash,
    onErrorContainer = Color(0xFF3E1109),
    background = SlPaper,
    onBackground = SlInk,
    surface = SlColumn,
    onSurface = SlInk,
    surfaceVariant = SlColumnShade,
    onSurfaceVariant = SlInkMuted,
    outline = SlRuleStrong,
    outlineVariant = SlRule,
    inverseSurface = SlInk,
    inverseOnSurface = SlPaper,
    inversePrimary = SlNightStampGreen,
    scrim = Color(0xFF0B0F0C),
    surfaceTint = SlStampGreen
)

private val DarkColorScheme = darkColorScheme(
    primary = SlNightStampGreen,
    onPrimary = SlNightPaper,
    primaryContainer = SlNightStampGreenWash,
    onPrimaryContainer = SlNightStampGreenInk,
    secondary = SlNightStampClay,
    onSecondary = SlNightPaper,
    secondaryContainer = SlNightStampClayWash,
    onSecondaryContainer = Color(0xFFF6D8C8),
    tertiary = SlNightVellumGold,
    onTertiary = SlNightPaper,
    tertiaryContainer = SlNightVellumGoldWash,
    onTertiaryContainer = Color(0xFFF3E2BC),
    error = SlNightAlert,
    onError = SlNightPaper,
    errorContainer = SlNightAlertWash,
    onErrorContainer = Color(0xFFFFD9D0),
    background = SlNightPaper,
    onBackground = SlNightInk,
    surface = SlNightColumn,
    onSurface = SlNightInk,
    surfaceVariant = SlNightColumnShade,
    onSurfaceVariant = SlNightInkMuted,
    outline = SlNightRuleStrong,
    outlineVariant = SlNightRule,
    inverseSurface = SlNightInk,
    inverseOnSurface = SlNightPaper,
    inversePrimary = SlStampGreen,
    scrim = Color(0xFF000000),
    surfaceTint = SlNightStampGreen
)

/**
 * Corners stay small and consistent: a sheet of paper has a square edge, so the
 * ledger reads through rules and column margins, not through borrowed radii.
 */
private val LedgerShapes = Shapes(
    extraSmall = RoundedCornerShape(3.dp),
    small = RoundedCornerShape(4.dp),
    medium = RoundedCornerShape(6.dp),
    large = RoundedCornerShape(8.dp),
    extraLarge = RoundedCornerShape(10.dp)
)

val LocalDarkTheme = staticCompositionLocalOf { false }
val LocalAccentColor = staticCompositionLocalOf { SlStampGreen }

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    accentColorHex: String? = null,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val app = context.applicationContext as? com.example.AppLockApplication
    val storedAccent = accentColorHex ?: app?.encryptedPrefs?.getAccentColorHex() ?: "Default"
    val isDefaultAccent = storedAccent.equals("Default", ignoreCase = true)
    val defaultAccent = if (darkTheme) SlNightStampGreen else SlStampGreen
    val accent = if (isDefaultAccent) {
        defaultAccent
    } else {
        runCatching {
            Color(android.graphics.Color.parseColor(storedAccent.let {
                if (it.startsWith("#")) it else "#$it"
            }))
        }.getOrDefault(defaultAccent)
    }

    val baseScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    // Keep a user's saved accent legible on the paper: a container is the accent
    // washed into the column colour, and the label on it is picked by luminance
    // so a pale saved accent never produces paper-on-paper text.
    val surfaceForContainer = if (darkTheme) SlNightColumn else SlColumn
    val accentContainer = accent.copy(alpha = if (darkTheme) 0.22f else 0.14f)
        .compositeOver(surfaceForContainer)
    val inkOnLight = if (darkTheme) SlNightInk else SlInk
    val onAccentContainer = if (accentContainer.luminance() > 0.42f) inkOnLight else SlColumn
    val onAccent = if (accent.luminance() > 0.45f) inkOnLight else SlColumn
    val colorScheme = if (isDefaultAccent) {
        baseScheme
    } else {
        baseScheme.copy(
            primary = accent,
            onPrimary = onAccent,
            onTertiary = onAccent,
            primaryContainer = accentContainer,
            onPrimaryContainer = onAccentContainer,
            tertiary = accent,
            surfaceTint = accent
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    // `dynamicColor` stays opt-in. SafeLock's saved theme/accent preferences remain
    // the source of truth so this visual update cannot silently replace user choices.
    @Suppress("UNUSED_VARIABLE")
    val dynamicColorOptIn = dynamicColor

    CompositionLocalProvider(
        LocalAccentColor provides accent,
        LocalDarkTheme provides darkTheme
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = LedgerShapes,
            content = content
        )
    }
}
