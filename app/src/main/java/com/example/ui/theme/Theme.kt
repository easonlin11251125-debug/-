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
data class CalculatorKeyColors(
    val displaySurface: Color,
    val displayBorder: Color,
    val digitKey: Color,
    val digitKeyText: Color,
    val utilityKey: Color,
    val utilityKeyText: Color,
    val operatorKey: Color,
    val operatorKeyText: Color,
    val scientificKey: Color,
    val scientificKeyText: Color,
    val equalsKey: Color,
    val equalsKeyHighlight: Color,
    val equalsKeyText: Color,
    val accentTint: Color,
    val secondaryText: Color,
    val clearKeyText: Color,
    val glassHighlightTop: Color,
    val glassHighlightBottom: Color,
    val glassRimStart: Color,
    val glassRimEnd: Color,
    val orbPrimary: Color,
    val orbSecondary: Color,
    val orbTertiary: Color,
    val isDark: Boolean,
)

private val LightKeyColors = CalculatorKeyColors(
    displaySurface = LightDisplaySurface,
    displayBorder = LightDisplayBorder,
    digitKey = LightKeyDigit,
    digitKeyText = LightKeyDigitText,
    utilityKey = LightKeyUtility,
    utilityKeyText = LightKeyUtilityText,
    operatorKey = LightKeyOperator,
    operatorKeyText = LightKeyOperatorText,
    scientificKey = LightKeyScientific,
    scientificKeyText = LightKeyScientificText,
    equalsKey = LightPrimary,
    equalsKeyHighlight = LightPrimarySoft,
    equalsKeyText = LightOnPrimary,
    accentTint = LightAccentTint,
    secondaryText = LightSecondaryText,
    clearKeyText = Color(0xFFD93848),
    glassHighlightTop = Color(0xB3FFFFFF),
    glassHighlightBottom = Color(0x1AFFFFFF),
    glassRimStart = Color(0xF5FFFFFF),
    glassRimEnd = Color(0x52FFFFFF),
    orbPrimary = LightOrbPrimary,
    orbSecondary = LightOrbSecondary,
    orbTertiary = LightOrbTertiary,
    isDark = false,
)

private val DarkKeyColors = CalculatorKeyColors(
    displaySurface = DarkDisplaySurface,
    displayBorder = DarkDisplayBorder,
    digitKey = DarkKeyDigit,
    digitKeyText = DarkKeyDigitText,
    utilityKey = DarkKeyUtility,
    utilityKeyText = DarkKeyUtilityText,
    operatorKey = DarkKeyOperator,
    operatorKeyText = DarkKeyOperatorText,
    scientificKey = DarkKeyScientific,
    scientificKeyText = DarkKeyScientificText,
    equalsKey = DarkPrimary,
    equalsKeyHighlight = DarkPrimarySoft,
    equalsKeyText = DarkOnPrimary,
    accentTint = DarkAccentTint,
    secondaryText = DarkSecondaryText,
    clearKeyText = Color(0xFFFF8590),
    glassHighlightTop = Color(0x38FFFFFF),
    glassHighlightBottom = Color(0x06FFFFFF),
    glassRimStart = Color(0x5CFFFFFF),
    glassRimEnd = Color(0x12FFFFFF),
    orbPrimary = DarkOrbPrimary,
    orbSecondary = DarkOrbSecondary,
    orbTertiary = DarkOrbTertiary,
    isDark = true,
)

private val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightAccentTint,
    onPrimaryContainer = LightPrimary,
    secondary = LightKeyOperatorText,
    onSecondary = Color.White,
    secondaryContainer = LightKeyOperator,
    onSecondaryContainer = LightKeyOperatorText,
    background = LightBackground,
    onBackground = LightKeyDigitText,
    surface = LightBackground,
    onSurface = LightKeyDigitText,
    surfaceVariant = LightKeyUtility,
    onSurfaceVariant = LightSecondaryText,
    surfaceContainerLow = LightDisplaySurface,
    surfaceContainer = LightSheetSurface,
    surfaceContainerHigh = LightKeyUtility,
    outline = LightOutline,
    outlineVariant = LightDisplayBorder,
    error = LightError,
    onError = Color.White,
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkAccentTint,
    onPrimaryContainer = DarkPrimarySoft,
    secondary = DarkKeyOperatorText,
    onSecondary = Color(0xFF082F49),
    secondaryContainer = DarkKeyOperator,
    onSecondaryContainer = DarkKeyOperatorText,
    background = DarkBackground,
    onBackground = DarkKeyDigitText,
    surface = DarkBackground,
    onSurface = DarkKeyDigitText,
    surfaceVariant = DarkKeyUtility,
    onSurfaceVariant = DarkSecondaryText,
    surfaceContainerLow = DarkDisplaySurface,
    surfaceContainer = DarkSheetSurface,
    surfaceContainerHigh = DarkKeyUtility,
    outline = DarkOutline,
    outlineVariant = DarkDisplayBorder,
    error = DarkError,
    onError = Color(0xFF2B090C),
)

private val CalculatorShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

val LocalCalculatorKeyColors = staticCompositionLocalOf { LightKeyColors }

@Composable
fun CalculatorTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val keyColors = if (darkTheme) DarkKeyColors else LightKeyColors

    CompositionLocalProvider(LocalCalculatorKeyColors provides keyColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = CalculatorTypography,
            shapes = CalculatorShapes,
            content = content,
        )
    }
}
