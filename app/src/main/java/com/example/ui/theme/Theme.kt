package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val AuraDarkColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = ObsidianBackground,
    primaryContainer = DeepCyanContainer,
    onPrimaryContainer = Color(0xFFB5F7FF),
    secondary = CrimsonNitro,
    onSecondary = Color.White,
    secondaryContainer = DeepCrimsonContainer,
    onSecondaryContainer = Color(0xFFFFD6E0),
    tertiary = AnimeViolet,
    onTertiary = Color.White,
    tertiaryContainer = DeepVioletContainer,
    onTertiaryContainer = Color(0xFFEEDBFF),
    background = ObsidianBackground,
    onBackground = MistWhite,
    surface = ObsidianSurface,
    onSurface = MistWhite,
    surfaceVariant = CarbonSurfaceVariant,
    onSurfaceVariant = SlateText,
    surfaceContainerLowest = ObsidianBackground,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = CarbonSurfaceVariant,
    surfaceContainerHigh = ElevatedCarbon,
    surfaceContainerHighest = Color(0xFF2D324A),
    outline = SubtleBorder,
    outlineVariant = Color(0xFF1F2335)
)

private val AuraShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun AuraWallsTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = false
                isAppearanceLightNavigationBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = AuraDarkColorScheme,
        typography = AppTypography,
        shapes = AuraShapes,
        content = content
    )
}
