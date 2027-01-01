package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import com.example.data.model.AppAccentColor
import com.example.data.model.AppBackgroundTheme

val LocalHabitatColors = staticCompositionLocalOf {
    resolveHabitatPalette(AppBackgroundTheme.DARK, AppAccentColor.LIME)
}

@Composable
fun HabitatTheme(
    backgroundTheme: AppBackgroundTheme = AppBackgroundTheme.DARK,
    accentColor: AppAccentColor = AppAccentColor.LIME,
    content: @Composable () -> Unit
) {
    val palette = resolveHabitatPalette(backgroundTheme, accentColor)
    val materialScheme = if (palette.isLight) {
        lightColorScheme(
            primary = palette.accent,
            onPrimary = palette.onAccent,
            primaryContainer = palette.accentTint,
            onPrimaryContainer = palette.accent,
            secondary = palette.accent,
            onSecondary = palette.onAccent,
            secondaryContainer = palette.bgElevated,
            onSecondaryContainer = palette.textPrimary,
            background = palette.bgApp,
            onBackground = palette.textPrimary,
            surface = palette.bgCard,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.bgCardSubtle,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.border,
            outlineVariant = palette.borderStrong,
            error = palette.textSecondary,
            onError = palette.bgCard
        )
    } else {
        darkColorScheme(
            primary = palette.accent,
            onPrimary = palette.onAccent,
            primaryContainer = palette.accentTint,
            onPrimaryContainer = palette.accent,
            secondary = palette.accent,
            onSecondary = palette.onAccent,
            secondaryContainer = palette.bgElevated,
            onSecondaryContainer = palette.textPrimary,
            background = palette.bgApp,
            onBackground = palette.textPrimary,
            surface = palette.bgCard,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.bgCardSubtle,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.border,
            outlineVariant = palette.borderStrong,
            error = palette.textSecondary,
            onError = palette.bgCard
        )
    }

    CompositionLocalProvider(LocalHabitatColors provides palette) {
        MaterialTheme(
            colorScheme = materialScheme,
            typography = HabitatTypography,
            content = content
        )
    }
}
