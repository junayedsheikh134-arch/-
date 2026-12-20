package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class SemanticColors(
    val success: Color,
    val successContainer: Color,
    val successBorder: Color,
    val errorBorder: Color,
    val subtleSurface: Color,
    val cardBorder: Color,
    val inputBorder: Color,
    val navyTitle: Color,
    val slateBody: Color
)

val LocalSemanticColors = staticCompositionLocalOf {
    SemanticColors(
        success = SuccessGreen,
        successContainer = SuccessContainerLight,
        successBorder = SuccessBorderLight,
        errorBorder = ErrorBorderLight,
        subtleSurface = OptionSurface,
        cardBorder = BorderLight,
        inputBorder = BorderInput,
        navyTitle = DeepNavy,
        slateBody = SlateText
    )
}

private val LightColorScheme = lightColorScheme(
    primary = BrandBlue,
    onPrimary = Color.White,
    primaryContainer = BrandBlueSoft,
    onPrimaryContainer = DeepNavy,
    secondary = DeepNavy,
    onSecondary = Color.White,
    secondaryContainer = BrandBlueTint,
    onSecondaryContainer = BrandBlueDark,
    tertiary = SuccessGreen,
    onTertiary = Color.White,
    background = CanvasIce,
    onBackground = CharcoalLabel,
    surface = CardWhite,
    onSurface = CharcoalLabel,
    surfaceVariant = OptionSurface,
    onSurfaceVariant = SlateText,
    surfaceContainerLowest = CardWhite,
    surfaceContainerLow = OptionSurface,
    surfaceContainer = CardWhite,
    surfaceContainerHigh = Color(0xFFF1F5F9),
    outline = BorderInput,
    outlineVariant = BorderLight,
    error = ErrorRed,
    onError = Color.White,
    errorContainer = ErrorContainerLight,
    onErrorContainer = Color(0xFF991B1B)
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = BrandBlueSoft,
    secondary = BrandBlueSoft,
    onSecondary = DarkOnPrimary,
    secondaryContainer = DarkSurfaceHigh,
    onSecondaryContainer = DarkTextPrimary,
    tertiary = DarkSuccess,
    onTertiary = Color(0xFF022C22),
    background = DarkCanvas,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceHigh,
    onSurfaceVariant = DarkTextSecondary,
    surfaceContainerLowest = DarkCanvas,
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkSurface,
    surfaceContainerHigh = DarkSurfaceHigh,
    outline = Color(0xFF475569),
    outlineVariant = DarkBorder,
    error = DarkError,
    onError = Color(0xFF450A0A),
    errorContainer = DarkErrorContainer,
    onErrorContainer = Color(0xFFFECACA)
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun GroupAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val semanticColors = if (darkTheme) {
        SemanticColors(
            success = DarkSuccess,
            successContainer = DarkSuccessContainer,
            successBorder = Color(0xFF047857),
            errorBorder = Color(0xFF7F1D1D),
            subtleSurface = DarkSurfaceHigh,
            cardBorder = DarkBorder,
            inputBorder = Color(0xFF475569),
            navyTitle = DarkTextPrimary,
            slateBody = DarkTextSecondary
        )
    } else {
        SemanticColors(
            success = SuccessGreen,
            successContainer = SuccessContainerLight,
            successBorder = SuccessBorderLight,
            errorBorder = ErrorBorderLight,
            subtleSurface = OptionSurface,
            cardBorder = BorderLight,
            inputBorder = BorderInput,
            navyTitle = DeepNavy,
            slateBody = SlateText
        )
    }

    CompositionLocalProvider(LocalSemanticColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = AppShapes,
            content = content
        )
    }
}
