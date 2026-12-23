package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

@Immutable
data class ElevateExtraColors(
    val success: Color,
    val warning: Color,
    val cardBorder: Color,
    val cardSurface: Color,
    val subtleText: Color,
    val isDark: Boolean
)

val LocalElevateColors = staticCompositionLocalOf {
    ElevateExtraColors(
        success = SuccessGreen,
        warning = WarningAmber,
        cardBorder = NavyBorder,
        cardSurface = NavyCard,
        subtleText = SoftGrey,
        isDark = true
    )
}

private val ElevateDarkColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = PureWhite,
    primaryContainer = ElectricBlueDark,
    onPrimaryContainer = PureWhite,
    secondary = ElevatePurple,
    onSecondary = PureWhite,
    secondaryContainer = ElevatePurpleDark,
    onSecondaryContainer = PureWhite,
    tertiary = SuccessGreen,
    onTertiary = MidnightBlack,
    background = MidnightBlack,
    onBackground = PureWhite,
    surface = DeepNavy,
    onSurface = PureWhite,
    surfaceVariant = NavyCard,
    onSurfaceVariant = SoftGrey,
    surfaceContainerLowest = MidnightBlack,
    surfaceContainerLow = DeepNavy,
    surfaceContainer = NavyCard,
    surfaceContainerHigh = NavyCardElevated,
    surfaceContainerHighest = NavyBorder,
    outline = NavyBorder,
    outlineVariant = Color(0xFF1F2644),
    error = ErrorRose,
    onError = MidnightBlack
)

private val ElevateLightColorScheme = lightColorScheme(
    primary = ElectricBlue,
    onPrimary = PureWhite,
    primaryContainer = Color(0xFFE3E9FF),
    onPrimaryContainer = DeepNavy,
    secondary = ElevatePurple,
    onSecondary = PureWhite,
    secondaryContainer = Color(0xFFEEE6FF),
    onSecondaryContainer = DeepNavy,
    tertiary = SuccessGreen,
    onTertiary = PureWhite,
    background = LightBg,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightCardElevated,
    onSurfaceVariant = LightTextSecondary,
    surfaceContainerLowest = LightSurface,
    surfaceContainerLow = Color(0xFFFAFBFD),
    surfaceContainer = LightSurface,
    surfaceContainerHigh = LightCardElevated,
    surfaceContainerHighest = LightBorder,
    outline = LightBorder,
    outlineVariant = Color(0xFFE6E9F5),
    error = ErrorRose,
    onError = PureWhite
)

private val ElevateShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ElevateTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) ElevateDarkColorScheme else ElevateLightColorScheme
    val extraColors = if (darkTheme) {
        ElevateExtraColors(
            success = SuccessGreen,
            warning = WarningAmber,
            cardBorder = NavyBorder,
            cardSurface = NavyCard,
            subtleText = SoftGrey,
            isDark = true
        )
    } else {
        ElevateExtraColors(
            success = Color(0xFF1DA86F),
            warning = Color(0xFFD99015),
            cardBorder = LightBorder,
            cardSurface = LightSurface,
            subtleText = LightTextSecondary,
            isDark = false
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }
        }
    }

    CompositionLocalProvider(LocalElevateColors provides extraColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ElevateTypography,
            shapes = ElevateShapes,
            content = content
        )
    }
}

object ElevateThemeExtras {
    val colors: ElevateExtraColors
        @Composable get() = LocalElevateColors.current
}
