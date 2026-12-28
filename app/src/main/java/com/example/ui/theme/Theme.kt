package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.dp
import com.example.core.designsystem.GlassLabConfig
import com.example.core.designsystem.LocalGlassLabConfig

private val LumaShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun LumaTheme(
    glassConfig: GlassLabConfig = GlassLabConfig(),
    content: @Composable () -> Unit
) {
    val background = if (glassConfig.amoledTrueBlack) LumaAmoledBlack else LumaCanvasDark
    val accent = glassConfig.activeAccent

    val colorScheme = darkColorScheme(
        primary = accent,
        onPrimary = LumaCanvasDark,
        primaryContainer = LumaSurfaceVariant,
        onPrimaryContainer = LumaTextPrimary,
        secondary = LumaAccentSilver,
        onSecondary = LumaCanvasDark,
        background = background,
        onBackground = LumaTextPrimary,
        surface = background,
        onSurface = LumaTextPrimary,
        surfaceVariant = LumaSurfaceElevated,
        onSurfaceVariant = LumaTextSecondary,
        outline = LumaBorderSubtle,
        error = LumaError,
        onError = LumaCanvasDark
    )

    CompositionLocalProvider(LocalGlassLabConfig provides glassConfig) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildLumaTypography(glassConfig.fontPairing.family),
            shapes = LumaShapes,
            content = content
        )
    }
}
