package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.calculator.AngleUnit
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalCalculatorKeyColors
import com.example.ui.theme.SpaceGroteskFontFamily

enum class KeyKind {
    DIGIT,
    UTILITY,
    OPERATOR,
    SCIENTIFIC,
    EQUALS,
}

@Immutable
data class KeypadActions(
    val onDigit: (String) -> Unit,
    val onOperator: (String) -> Unit,
    val onDecimal: () -> Unit,
    val onClear: () -> Unit,
    val onLongPressClear: () -> Unit,
    val onBackspace: () -> Unit,
    val onEquals: () -> Unit,
    val onPercent: () -> Unit,
    val onParensToggle: () -> Unit,
    val onOpenParen: () -> Unit,
    val onCloseParen: () -> Unit,
    val onFunction: (String) -> Unit,
    val onConstant: (String) -> Unit,
    val onPower: () -> Unit,
    val onSquare: () -> Unit,
    val onReciprocal: () -> Unit,
    val onFactorial: () -> Unit,
    val onToggleAngleUnit: () -> Unit,
    val onToggleSecondPage: () -> Unit,
)

@Composable
fun CalculatorKeypad(
    isScientificExpanded: Boolean,
    isSecondPage: Boolean,
    angleUnit: AngleUnit,
    actions: KeypadActions,
    modifier: Modifier = Modifier,
    keySpacing: Dp = 10.dp,
    compact: Boolean = false,
) {
    val keyColors = LocalCalculatorKeyColors.current
    val haptic = LocalHapticFeedback.current

    val onLightHaptic = remember(haptic) {
        { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove) }
    }
    val onStrongHaptic = remember(haptic) {
        { haptic.performHapticFeedback(HapticFeedbackType.LongPress) }
    }

    val cachedBrushes = remember(keyColors) {
        val digitFill = Brush.linearGradient(
            colors = listOf(
                keyColors.digitKey.copy(alpha = (keyColors.digitKey.alpha * 1.45f).coerceAtMost(if (keyColors.isDark) 0.34f else 0.85f)),
                keyColors.digitKey.copy(alpha = (keyColors.digitKey.alpha * 0.65f).coerceAtLeast(if (keyColors.isDark) 0.08f else 0.28f)),
            ),
            start = Offset.Zero,
            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
        )
        val utilityFill = Brush.linearGradient(
            colors = listOf(
                keyColors.utilityKey.copy(alpha = (keyColors.utilityKey.alpha * 1.45f).coerceAtMost(if (keyColors.isDark) 0.34f else 0.85f)),
                keyColors.utilityKey.copy(alpha = (keyColors.utilityKey.alpha * 0.65f).coerceAtLeast(if (keyColors.isDark) 0.08f else 0.28f)),
            ),
            start = Offset.Zero,
            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
        )
        val operatorFill = Brush.linearGradient(
            colors = listOf(
                keyColors.operatorKey.copy(alpha = (keyColors.operatorKey.alpha * 1.45f).coerceAtMost(if (keyColors.isDark) 0.38f else 0.85f)),
                keyColors.operatorKey.copy(alpha = (keyColors.operatorKey.alpha * 0.65f).coerceAtLeast(if (keyColors.isDark) 0.10f else 0.30f)),
            ),
            start = Offset.Zero,
            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
        )
        val scientificFill = Brush.linearGradient(
            colors = listOf(
                keyColors.scientificKey.copy(alpha = (keyColors.scientificKey.alpha * 1.4f).coerceAtMost(if (keyColors.isDark) 0.36f else 0.80f)),
                keyColors.scientificKey.copy(alpha = (keyColors.scientificKey.alpha * 0.65f).coerceAtLeast(if (keyColors.isDark) 0.10f else 0.28f)),
            ),
            start = Offset.Zero,
            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
        )
        val accentFill = Brush.linearGradient(
            colors = listOf(
                keyColors.accentTint.copy(alpha = (keyColors.accentTint.alpha * 1.4f).coerceAtMost(if (keyColors.isDark) 0.42f else 0.72f)),
                keyColors.accentTint.copy(alpha = (keyColors.accentTint.alpha * 0.65f).coerceAtLeast(if (keyColors.isDark) 0.14f else 0.28f)),
            ),
            start = Offset.Zero,
            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
        )
        val equalsFill = Brush.linearGradient(
            colors = listOf(
                keyColors.equalsKeyHighlight.copy(alpha = 0.96f),
                keyColors.equalsKey.copy(alpha = 0.92f),
            ),
            start = Offset.Zero,
            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
        )
        val glassBorder = Brush.linearGradient(
            colors = listOf(keyColors.glassRimStart, keyColors.glassRimEnd),
            start = Offset.Zero,
            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
        )
        val equalsBorder = Brush.linearGradient(
            colors = listOf(Color.White.copy(alpha = 0.68f), Color.White.copy(alpha = 0.18f)),
            start = Offset.Zero,
            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
        )
        KeyBrushes(
            digitFill = digitFill,
            utilityFill = utilityFill,
            operatorFill = operatorFill,
            scientificFill = scientificFill,
            accentFill = accentFill,
            equalsFill = equalsFill,
            glassBorder = glassBorder,
            equalsBorder = equalsBorder,
        )
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(keySpacing),
    ) {
        // Silky scientific drawer with 2nd inverse page
        AnimatedVisibility(
            visible = isScientificExpanded,
            enter = expandVertically(
                animationSpec = tween(durationMillis = 210, easing = FastOutSlowInEasing),
                expandFrom = Alignment.Top,
            ) + fadeIn(animationSpec = tween(durationMillis = 180)),
            exit = shrinkVertically(
                animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
                shrinkTowards = Alignment.Top,
            ) + fadeOut(animationSpec = tween(durationMillis = 120)),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                // Row S1: DEG/RAD, 2nd, sin/sin⁻¹, cos/cos⁻¹, tan/tan⁻¹
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    GlassCapsuleKey(
                        label = if (angleUnit == AngleUnit.DEG) {
                            stringResource(R.string.label_deg)
                        } else {
                            stringResource(R.string.label_rad)
                        },
                        fillBrush = cachedBrushes.accentFill,
                        borderBrush = cachedBrushes.glassBorder,
                        contentColor = MaterialTheme.colorScheme.primary,
                        isDark = keyColors.isDark,
                        testTag = "key_angle_unit",
                        onClick = {
                            onLightHaptic()
                            actions.onToggleAngleUnit()
                        },
                    )
                    GlassCapsuleKey(
                        label = stringResource(R.string.label_second),
                        fillBrush = if (isSecondPage) cachedBrushes.accentFill else cachedBrushes.scientificFill,
                        borderBrush = cachedBrushes.glassBorder,
                        contentColor = if (isSecondPage) MaterialTheme.colorScheme.primary else keyColors.scientificKeyText,
                        isDark = keyColors.isDark,
                        testTag = "key_second_page",
                        onClick = {
                            onLightHaptic()
                            actions.onToggleSecondPage()
                        },
                    )
                    GlassCapsuleKey(
                        label = if (isSecondPage) "sin⁻¹" else "sin",
                        fillBrush = cachedBrushes.scientificFill,
                        borderBrush = cachedBrushes.glassBorder,
                        contentColor = keyColors.scientificKeyText,
                        isDark = keyColors.isDark,
                        testTag = if (isSecondPage) "key_asin" else "key_sin",
                        onClick = {
                            onLightHaptic()
                            actions.onFunction(if (isSecondPage) "asin(" else "sin(")
                        },
                    )
                    GlassCapsuleKey(
                        label = if (isSecondPage) "cos⁻¹" else "cos",
                        fillBrush = cachedBrushes.scientificFill,
                        borderBrush = cachedBrushes.glassBorder,
                        contentColor = keyColors.scientificKeyText,
                        isDark = keyColors.isDark,
                        testTag = if (isSecondPage) "key_acos" else "key_cos",
                        onClick = {
                            onLightHaptic()
                            actions.onFunction(if (isSecondPage) "acos(" else "cos(")
                        },
                    )
                    GlassCapsuleKey(
                        label = if (isSecondPage) "tan⁻¹" else "tan",
                        fillBrush = cachedBrushes.scientificFill,
                        borderBrush = cachedBrushes.glassBorder,
                        contentColor = keyColors.scientificKeyText,
                        isDark = keyColors.isDark,
                        testTag = if (isSecondPage) "key_atan" else "key_tan",
                        onClick = {
                            onLightHaptic()
                            actions.onFunction(if (isSecondPage) "atan(" else "tan(")
                        },
                    )
                }

                // Row S2: ln/eˣ, log/10ˣ, √/∛, xʸ, x²/1/x
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    GlassCapsuleKey(
                        label = if (isSecondPage) "eˣ" else "ln",
                        fillBrush = cachedBrushes.scientificFill,
                        borderBrush = cachedBrushes.glassBorder,
                        contentColor = keyColors.scientificKeyText,
                        isDark = keyColors.isDark,
                        testTag = if (isSecondPage) "key_exp" else "key_ln",
                        onClick = {
                            onLightHaptic()
                            actions.onFunction(if (isSecondPage) "exp(" else "ln(")
                        },
                    )
                    GlassCapsuleKey(
                        label = if (isSecondPage) "10ˣ" else "log",
                        fillBrush = cachedBrushes.scientificFill,
                        borderBrush = cachedBrushes.glassBorder,
                        contentColor = keyColors.scientificKeyText,
                        isDark = keyColors.isDark,
                        testTag = if (isSecondPage) "key_pow10" else "key_log",
                        onClick = {
                            onLightHaptic()
                            actions.onFunction(if (isSecondPage) "10^(" else "log(")
                        },
                    )
                    GlassCapsuleKey(
                        label = if (isSecondPage) "∛" else "√",
                        fillBrush = cachedBrushes.scientificFill,
                        borderBrush = cachedBrushes.glassBorder,
                        contentColor = keyColors.scientificKeyText,
                        isDark = keyColors.isDark,
                        testTag = if (isSecondPage) "key_cbrt" else "key_sqrt",
                        onClick = {
                            onLightHaptic()
                            actions.onFunction(if (isSecondPage) "∛(" else "√(")
                        },
                    )
                    GlassCapsuleKey(
                        label = "xʸ",
                        fillBrush = cachedBrushes.scientificFill,
                        borderBrush = cachedBrushes.glassBorder,
                        contentColor = keyColors.scientificKeyText,
                        isDark = keyColors.isDark,
                        testTag = "key_power",
                        onClick = {
                            onLightHaptic()
                            actions.onPower()
                        },
                    )
                    GlassCapsuleKey(
                        label = if (isSecondPage) "1/x" else "x²",
                        fillBrush = cachedBrushes.scientificFill,
                        borderBrush = cachedBrushes.glassBorder,
                        contentColor = keyColors.scientificKeyText,
                        isDark = keyColors.isDark,
                        testTag = if (isSecondPage) "key_reciprocal" else "key_square",
                        onClick = {
                            onLightHaptic()
                            if (isSecondPage) actions.onReciprocal() else actions.onSquare()
                        },
                    )
                }

                // Row S3: (, ), π, e, n!/|x|
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    GlassCapsuleKey(
                        label = "(",
                        fillBrush = cachedBrushes.scientificFill,
                        borderBrush = cachedBrushes.glassBorder,
                        contentColor = keyColors.scientificKeyText,
                        isDark = keyColors.isDark,
                        testTag = "key_lparen",
                        onClick = {
                            onLightHaptic()
                            actions.onOpenParen()
                        },
                    )
                    GlassCapsuleKey(
                        label = ")",
                        fillBrush = cachedBrushes.scientificFill,
                        borderBrush = cachedBrushes.glassBorder,
                        contentColor = keyColors.scientificKeyText,
                        isDark = keyColors.isDark,
                        testTag = "key_rparen",
                        onClick = {
                            onLightHaptic()
                            actions.onCloseParen()
                        },
                    )
                    GlassCapsuleKey(
                        label = "π",
                        fillBrush = cachedBrushes.scientificFill,
                        borderBrush = cachedBrushes.glassBorder,
                        contentColor = keyColors.scientificKeyText,
                        isDark = keyColors.isDark,
                        testTag = "key_pi",
                        onClick = {
                            onLightHaptic()
                            actions.onConstant("π")
                        },
                    )
                    GlassCapsuleKey(
                        label = "e",
                        fillBrush = cachedBrushes.scientificFill,
                        borderBrush = cachedBrushes.glassBorder,
                        contentColor = keyColors.scientificKeyText,
                        isDark = keyColors.isDark,
                        testTag = "key_e",
                        onClick = {
                            onLightHaptic()
                            actions.onConstant("e")
                        },
                    )
                    GlassCapsuleKey(
                        label = if (isSecondPage) "|x|" else "n!",
                        fillBrush = cachedBrushes.scientificFill,
                        borderBrush = cachedBrushes.glassBorder,
                        contentColor = keyColors.scientificKeyText,
                        isDark = keyColors.isDark,
                        testTag = if (isSecondPage) "key_abs" else "key_factorial",
                        onClick = {
                            onLightHaptic()
                            if (isSecondPage) actions.onFunction("abs(") else actions.onFactorial()
                        },
                    )
                }
            }
        }

        // Standard 4x5 Circular Glass Key Grid
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) {
            val cols = 4
            val rows = 5
            val maxKeyWidth = (maxWidth - keySpacing * (cols - 1)) / cols
            val maxKeyHeight = (maxHeight - keySpacing * (rows - 1)) / rows
            val circleDiameter = minOf(maxKeyWidth, maxKeyHeight).coerceAtLeast(48.dp)
            val useCompactText = compact || circleDiameter < 68.dp

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(keySpacing, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(keySpacing, Alignment.CenterHorizontally),
                ) {
                    GlassCircleKey(
                        diameter = circleDiameter,
                        label = "AC",
                        kind = KeyKind.UTILITY,
                        fillBrush = cachedBrushes.utilityFill,
                        borderBrush = cachedBrushes.glassBorder,
                        contentColor = keyColors.clearKeyText,
                        isDark = keyColors.isDark,
                        equalsGlowColor = keyColors.equalsKey,
                        compact = useCompactText,
                        testTag = "key_clear",
                        onClick = {
                            onStrongHaptic()
                            actions.onClear()
                        },
                    )
                    GlassCircleKey(
                        diameter = circleDiameter,
                        label = "( )",
                        kind = KeyKind.UTILITY,
                        fillBrush = cachedBrushes.utilityFill,
                        borderBrush = cachedBrushes.glassBorder,
                        contentColor = keyColors.utilityKeyText,
                        isDark = keyColors.isDark,
                        equalsGlowColor = keyColors.equalsKey,
                        compact = useCompactText,
                        testTag = "key_parens",
                        onClick = {
                            onLightHaptic()
                            actions.onParensToggle()
                        },
                    )
                    GlassCircleKey(
                        diameter = circleDiameter,
                        label = "%",
                        kind = KeyKind.UTILITY,
                        fillBrush = cachedBrushes.utilityFill,
                        borderBrush = cachedBrushes.glassBorder,
                        contentColor = keyColors.utilityKeyText,
                        isDark = keyColors.isDark,
                        equalsGlowColor = keyColors.equalsKey,
                        compact = useCompactText,
                        testTag = "key_percent",
                        onClick = {
                            onLightHaptic()
                            actions.onPercent()
                        },
                    )
                    GlassCircleKey(
                        diameter = circleDiameter,
                        label = "÷",
                        kind = KeyKind.OPERATOR,
                        fillBrush = cachedBrushes.operatorFill,
                        borderBrush = cachedBrushes.glassBorder,
                        contentColor = keyColors.operatorKeyText,
                        isDark = keyColors.isDark,
                        equalsGlowColor = keyColors.equalsKey,
                        fontSize = if (useCompactText) 25.sp else 30.sp,
                        compact = useCompactText,
                        testTag = "key_divide",
                        onClick = {
                            onLightHaptic()
                            actions.onOperator("÷")
                        },
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(keySpacing, Alignment.CenterHorizontally),
                ) {
                    CircleDigitKey(circleDiameter, "7", cachedBrushes, keyColors.digitKeyText, keyColors.isDark, keyColors.equalsKey, useCompactText, actions.onDigit, onLightHaptic)
                    CircleDigitKey(circleDiameter, "8", cachedBrushes, keyColors.digitKeyText, keyColors.isDark, keyColors.equalsKey, useCompactText, actions.onDigit, onLightHaptic)
                    CircleDigitKey(circleDiameter, "9", cachedBrushes, keyColors.digitKeyText, keyColors.isDark, keyColors.equalsKey, useCompactText, actions.onDigit, onLightHaptic)
                    GlassCircleKey(
                        diameter = circleDiameter,
                        label = "×",
                        kind = KeyKind.OPERATOR,
                        fillBrush = cachedBrushes.operatorFill,
                        borderBrush = cachedBrushes.glassBorder,
                        contentColor = keyColors.operatorKeyText,
                        isDark = keyColors.isDark,
                        equalsGlowColor = keyColors.equalsKey,
                        fontSize = if (useCompactText) 25.sp else 30.sp,
                        compact = useCompactText,
                        testTag = "key_multiply",
                        onClick = {
                            onLightHaptic()
                            actions.onOperator("×")
                        },
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(keySpacing, Alignment.CenterHorizontally),
                ) {
                    CircleDigitKey(circleDiameter, "4", cachedBrushes, keyColors.digitKeyText, keyColors.isDark, keyColors.equalsKey, useCompactText, actions.onDigit, onLightHaptic)
                    CircleDigitKey(circleDiameter, "5", cachedBrushes, keyColors.digitKeyText, keyColors.isDark, keyColors.equalsKey, useCompactText, actions.onDigit, onLightHaptic)
                    CircleDigitKey(circleDiameter, "6", cachedBrushes, keyColors.digitKeyText, keyColors.isDark, keyColors.equalsKey, useCompactText, actions.onDigit, onLightHaptic)
                    GlassCircleKey(
                        diameter = circleDiameter,
                        label = "−",
                        kind = KeyKind.OPERATOR,
                        fillBrush = cachedBrushes.operatorFill,
                        borderBrush = cachedBrushes.glassBorder,
                        contentColor = keyColors.operatorKeyText,
                        isDark = keyColors.isDark,
                        equalsGlowColor = keyColors.equalsKey,
                        fontSize = if (useCompactText) 25.sp else 30.sp,
                        compact = useCompactText,
                        testTag = "key_minus",
                        onClick = {
                            onLightHaptic()
                            actions.onOperator("−")
                        },
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(keySpacing, Alignment.CenterHorizontally),
                ) {
                    CircleDigitKey(circleDiameter, "1", cachedBrushes, keyColors.digitKeyText, keyColors.isDark, keyColors.equalsKey, useCompactText, actions.onDigit, onLightHaptic)
                    CircleDigitKey(circleDiameter, "2", cachedBrushes, keyColors.digitKeyText, keyColors.isDark, keyColors.equalsKey, useCompactText, actions.onDigit, onLightHaptic)
                    CircleDigitKey(circleDiameter, "3", cachedBrushes, keyColors.digitKeyText, keyColors.isDark, keyColors.equalsKey, useCompactText, actions.onDigit, onLightHaptic)
                    GlassCircleKey(
                        diameter = circleDiameter,
                        label = "+",
                        kind = KeyKind.OPERATOR,
                        fillBrush = cachedBrushes.operatorFill,
                        borderBrush = cachedBrushes.glassBorder,
                        contentColor = keyColors.operatorKeyText,
                        isDark = keyColors.isDark,
                        equalsGlowColor = keyColors.equalsKey,
                        fontSize = if (useCompactText) 25.sp else 30.sp,
                        compact = useCompactText,
                        testTag = "key_plus",
                        onClick = {
                            onLightHaptic()
                            actions.onOperator("+")
                        },
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(keySpacing, Alignment.CenterHorizontally),
                ) {
                    CircleDigitKey(circleDiameter, "0", cachedBrushes, keyColors.digitKeyText, keyColors.isDark, keyColors.equalsKey, useCompactText, actions.onDigit, onLightHaptic)
                    GlassCircleKey(
                        diameter = circleDiameter,
                        label = ".",
                        kind = KeyKind.DIGIT,
                        fillBrush = cachedBrushes.digitFill,
                        borderBrush = cachedBrushes.glassBorder,
                        contentColor = keyColors.digitKeyText,
                        isDark = keyColors.isDark,
                        equalsGlowColor = keyColors.equalsKey,
                        fontSize = if (useCompactText) 26.sp else 32.sp,
                        compact = useCompactText,
                        testTag = "key_dot",
                        onClick = {
                            onLightHaptic()
                            actions.onDecimal()
                        },
                    )
                    GlassCircleBackspaceKey(
                        diameter = circleDiameter,
                        fillBrush = cachedBrushes.digitFill,
                        borderBrush = cachedBrushes.glassBorder,
                        tint = keyColors.digitKeyText,
                        isDark = keyColors.isDark,
                        compact = useCompactText,
                        onClick = {
                            onLightHaptic()
                            actions.onBackspace()
                        },
                        onLongClick = {
                            onStrongHaptic()
                            actions.onLongPressClear()
                        },
                    )
                    GlassCircleKey(
                        diameter = circleDiameter,
                        label = "=",
                        kind = KeyKind.EQUALS,
                        fillBrush = cachedBrushes.equalsFill,
                        borderBrush = cachedBrushes.equalsBorder,
                        contentColor = keyColors.equalsKeyText,
                        isDark = keyColors.isDark,
                        equalsGlowColor = keyColors.equalsKey,
                        fontSize = if (useCompactText) 28.sp else 32.sp,
                        compact = useCompactText,
                        testTag = "key_equals",
                        onClick = {
                            onStrongHaptic()
                            actions.onEquals()
                        },
                    )
                }
            }
        }
    }
}

private class KeyBrushes(
    val digitFill: Brush,
    val utilityFill: Brush,
    val operatorFill: Brush,
    val scientificFill: Brush,
    val accentFill: Brush,
    val equalsFill: Brush,
    val glassBorder: Brush,
    val equalsBorder: Brush,
)

@Composable
private fun CircleDigitKey(
    diameter: Dp,
    digit: String,
    brushes: KeyBrushes,
    textColor: Color,
    isDark: Boolean,
    equalsGlowColor: Color,
    compact: Boolean,
    onDigit: (String) -> Unit,
    onHaptic: () -> Unit,
) {
    GlassCircleKey(
        diameter = diameter,
        label = digit,
        kind = KeyKind.DIGIT,
        fillBrush = brushes.digitFill,
        borderBrush = brushes.glassBorder,
        contentColor = textColor,
        isDark = isDark,
        equalsGlowColor = equalsGlowColor,
        compact = compact,
        testTag = "key_$digit",
        onClick = {
            onHaptic()
            onDigit(digit)
        },
    )
}

@Composable
private fun GlassCircleKey(
    diameter: Dp,
    label: String,
    kind: KeyKind,
    fillBrush: Brush,
    borderBrush: Brush,
    contentColor: Color,
    isDark: Boolean,
    equalsGlowColor: Color,
    onClick: () -> Unit,
    testTag: String,
    compact: Boolean = false,
    fontSize: TextUnit? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale = animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 900f),
        label = "glass_circle_scale",
    )

    val resolvedFontSize = fontSize ?: when {
        label == "AC" || label == "( )" -> if (compact) 17.sp else 20.sp
        compact -> 22.sp
        else -> 27.sp
    }

    val isEquals = kind == KeyKind.EQUALS

    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(diameter)
            .graphicsLayer {
                val s = scale.value
                scaleX = s
                scaleY = s
            }
            .drawWithCache {
                val glowBrush = if (isEquals) {
                    Brush.radialGradient(
                        colors = listOf(
                            equalsGlowColor.copy(alpha = if (isDark) 0.42f else 0.34f),
                            Color.Transparent,
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.58f),
                        radius = size.maxDimension * 0.74f,
                    )
                } else {
                    null
                }
                onDrawBehind {
                    if (glowBrush != null) {
                        drawCircle(
                            brush = glowBrush,
                            radius = size.maxDimension * 0.74f,
                            center = Offset(size.width * 0.5f, size.height * 0.58f),
                        )
                    }
                }
            }
            .clip(CircleShape)
            .background(fillBrush)
            .drawWithCache {
                val sheenCenter = Offset(size.width * 0.30f, size.height * 0.20f)
                val sheenRadius = size.width * 0.58f
                val sheenBrush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(
                            alpha = when {
                                isEquals -> 0.34f
                                isDark -> 0.15f
                                else -> 0.50f
                            }
                        ),
                        Color.Transparent,
                    ),
                    center = sheenCenter,
                    radius = sheenRadius,
                )
                onDrawBehind {
                    drawCircle(
                        brush = sheenBrush,
                        radius = sheenRadius,
                        center = sheenCenter,
                    )
                }
            }
            .border(width = 0.85.dp, brush = borderBrush, shape = CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                role = Role.Button,
                onClick = onClick,
            )
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = when (kind) {
                KeyKind.EQUALS, KeyKind.OPERATOR -> FontWeight.SemiBold
                else -> FontWeight.Medium
            },
            fontSize = resolvedFontSize,
            color = contentColor,
            maxLines = 1,
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun GlassCircleBackspaceKey(
    diameter: Dp,
    fillBrush: Brush,
    borderBrush: Brush,
    tint: Color,
    isDark: Boolean,
    compact: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale = animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 900f),
        label = "glass_backspace_scale",
    )

    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(diameter)
            .graphicsLayer {
                val s = scale.value
                scaleX = s
                scaleY = s
            }
            .clip(CircleShape)
            .background(fillBrush)
            .drawWithCache {
                val sheenCenter = Offset(size.width * 0.30f, size.height * 0.20f)
                val sheenRadius = size.width * 0.58f
                val sheenBrush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (isDark) 0.15f else 0.50f),
                        Color.Transparent,
                    ),
                    center = sheenCenter,
                    radius = sheenRadius,
                )
                onDrawBehind {
                    drawCircle(
                        brush = sheenBrush,
                        radius = sheenRadius,
                        center = sheenCenter,
                    )
                }
            }
            .border(width = 0.85.dp, brush = borderBrush, shape = CircleShape)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                role = Role.Button,
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .testTag("key_backspace"),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.Backspace,
            contentDescription = stringResource(R.string.cd_backspace),
            tint = tint,
            modifier = Modifier.size(if (compact) 21.dp else 24.dp),
        )
    }
}

@Composable
private fun RowScope.GlassCapsuleKey(
    label: String,
    fillBrush: Brush,
    borderBrush: Brush,
    contentColor: Color,
    isDark: Boolean,
    testTag: String,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale = animateFloatAsState(
        targetValue = if (isPressed) 0.93f else 1f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 900f),
        label = "glass_capsule_scale",
    )

    Box(
        modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp)
            .height(48.dp)
            .graphicsLayer {
                val s = scale.value
                scaleX = s
                scaleY = s
            }
            .clip(CircleShape)
            .background(fillBrush)
            .drawWithCache {
                val sheenBrush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (isDark) 0.12f else 0.42f),
                        Color.Transparent,
                    ),
                    start = Offset.Zero,
                    end = Offset(0f, size.height * 0.7f),
                )
                onDrawBehind {
                    drawRect(brush = sheenBrush)
                }
            }
            .border(width = 0.85.dp, brush = borderBrush, shape = CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                role = Role.Button,
                onClick = onClick,
            )
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            color = contentColor,
            maxLines = 1,
        )
    }
}
