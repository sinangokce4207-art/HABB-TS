package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.example.data.model.AppAccentColor
import com.example.data.model.AppBackgroundTheme

// Legacy constants kept for reference; dynamic UI reads LocalHabitatColors.current
val AmoledBlack = Color(0xFF000000)
val SidebarBlack = Color(0xFF020202)
val CardSurface = Color(0xFF060606)
val CardSurfaceSubtle = Color(0xFF0A0A0A)
val InputSurface = Color(0xFF080808)
val ElevatedSurface = Color(0xFF101010)
val SubtleBorder = Color(0xFF1A1A1A)
val SubtleBorderStrong = Color(0xFF2B2B2B)

val NeonLime = Color(0xFF39FF14)
val NeonLimeDim = Color(0xFF1A661A)
val NeonLimeTint = Color(0xFF0D260A)

val TextPrimary = Color(0xFFFFFFFF)
val TextSecondary = Color(0xFF9A9A9A)
val TextMuted = Color(0xFF737373)
val TextSubtle = Color(0xFF525252)

val HeatmapLevel0 = Color(0xFF0E0E0E)
val HeatmapLevel1 = Color(0xFF0D2B0D)
val HeatmapLevel2 = Color(0xFF1A661A)
val HeatmapLevel3 = Color(0xFF26B011)
val HeatmapLevel4 = Color(0xFF39FF14)

data class HabitatPalette(
    val isLight: Boolean,
    val bgApp: Color,
    val bgSidebar: Color,
    val bgCard: Color,
    val bgCardSubtle: Color,
    val bgElevated: Color,
    val bgInput: Color,
    val border: Color,
    val borderStrong: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val accent: Color,
    val onAccent: Color,
    val accentTint: Color,
    val accentDim: Color,
    val heatmap0: Color,
    val heatmap1: Color,
    val heatmap2: Color,
    val heatmap3: Color,
    val heatmap4: Color
)

fun AppAccentColor.previewSwatchColor(): Color = when (this) {
    AppAccentColor.LIME -> Color(0xFF39FF14)
    AppAccentColor.BLUE -> Color(0xFF00E5FF)
    AppAccentColor.RUBY -> Color(0xFFFF1744)
    AppAccentColor.GOLD -> Color(0xFFFFC400)
    AppAccentColor.PURPLE -> Color(0xFFD500F9)
}

fun AppBackgroundTheme.previewSwatchColor(): Color = when (this) {
    AppBackgroundTheme.DARK -> Color(0xFF18181B)
    AppBackgroundTheme.CRIMSON -> Color(0xFF7F1D1D)
    AppBackgroundTheme.LIGHT -> Color(0xFFF3F4F6)
}

fun resolveHabitatPalette(
    background: AppBackgroundTheme,
    accentChoice: AppAccentColor
): HabitatPalette {
    val isLight = background == AppBackgroundTheme.LIGHT

    val accent = when (accentChoice) {
        AppAccentColor.LIME -> if (isLight) Color(0xFF16A34A) else Color(0xFF39FF14)
        AppAccentColor.BLUE -> if (isLight) Color(0xFF0284C7) else Color(0xFF00E5FF)
        AppAccentColor.RUBY -> if (isLight) Color(0xFFDC2626) else Color(0xFFFF1744)
        AppAccentColor.GOLD -> if (isLight) Color(0xFFB45309) else Color(0xFFFFC400)
        AppAccentColor.PURPLE -> if (isLight) Color(0xFF9333EA) else Color(0xFFD500F9)
    }

    val onAccent = when {
        isLight -> Color.White
        accentChoice == AppAccentColor.RUBY || accentChoice == AppAccentColor.PURPLE -> Color.White
        else -> Color.Black
    }

    return when (background) {
        AppBackgroundTheme.DARK -> {
            val base0 = Color(0xFF0E0E0E)
            HabitatPalette(
                isLight = false,
                bgApp = Color(0xFF000000),
                bgSidebar = Color(0xFF020202),
                bgCard = Color(0xFF060606),
                bgCardSubtle = Color(0xFF0B0B0B),
                bgElevated = Color(0xFF121212),
                bgInput = Color(0xFF090909),
                border = Color(0xFF1A1A1A),
                borderStrong = Color(0xFF2B2B2B),
                textPrimary = Color(0xFFFFFFFF),
                textSecondary = Color(0xFF8A8A8A),
                textMuted = Color(0xFF707070),
                accent = accent,
                onAccent = onAccent,
                accentTint = lerp(Color(0xFF060606), accent, 0.14f),
                accentDim = lerp(Color(0xFF060606), accent, 0.42f),
                heatmap0 = base0,
                heatmap1 = lerp(base0, accent, 0.22f),
                heatmap2 = lerp(base0, accent, 0.46f),
                heatmap3 = lerp(base0, accent, 0.74f),
                heatmap4 = accent
            )
        }
        AppBackgroundTheme.CRIMSON -> {
            val base0 = Color(0xFF2B070B)
            HabitatPalette(
                isLight = false,
                bgApp = Color(0xFF160204),
                bgSidebar = Color(0xFF120103),
                bgCard = Color(0xFF220508),
                bgCardSubtle = Color(0xFF29060A),
                bgElevated = Color(0xFF2E080C),
                bgInput = Color(0xFF1C0407),
                border = Color(0xFF471016),
                borderStrong = Color(0xFF631A22),
                textPrimary = Color(0xFFFFFFFF),
                textSecondary = Color(0xFFC79A9E),
                textMuted = Color(0xFF9F6F74),
                accent = accent,
                onAccent = onAccent,
                accentTint = lerp(Color(0xFF220508), accent, 0.18f),
                accentDim = lerp(Color(0xFF220508), accent, 0.48f),
                heatmap0 = base0,
                heatmap1 = lerp(base0, accent, 0.24f),
                heatmap2 = lerp(base0, accent, 0.48f),
                heatmap3 = lerp(base0, accent, 0.74f),
                heatmap4 = accent
            )
        }
        AppBackgroundTheme.LIGHT -> {
            val base0 = Color(0xFFECECEF)
            HabitatPalette(
                isLight = true,
                bgApp = Color(0xFFF7F7F8),
                bgSidebar = Color(0xFFFFFFFF),
                bgCard = Color(0xFFFFFFFF),
                bgCardSubtle = Color(0xFFF4F4F6),
                bgElevated = Color(0xFFEFEFF1),
                bgInput = Color(0xFFF6F6F8),
                border = Color(0xFFE2E2E6),
                borderStrong = Color(0xFFC9C9D1),
                textPrimary = Color(0xFF111113),
                textSecondary = Color(0xFF5C5C66),
                textMuted = Color(0xFF767684),
                accent = accent,
                onAccent = onAccent,
                accentTint = lerp(Color(0xFFFFFFFF), accent, 0.12f),
                accentDim = lerp(Color(0xFFFFFFFF), accent, 0.35f),
                heatmap0 = base0,
                heatmap1 = lerp(base0, accent, 0.25f),
                heatmap2 = lerp(base0, accent, 0.50f),
                heatmap3 = lerp(base0, accent, 0.75f),
                heatmap4 = accent
            )
        }
    }
}
