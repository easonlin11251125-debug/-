package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.calculator.AngleUnit
import com.example.calculator.CalcError
import com.example.calculator.ExpressionEngine
import com.example.ui.theme.LocalCalculatorKeyColors
import com.example.ui.theme.SpaceGroteskFontFamily

@Composable
fun CalculatorDisplay(
    expression: String,
    previewResult: String,
    previewError: CalcError?,
    committedError: CalcError?,
    justEvaluated: Boolean,
    isScientificExpanded: Boolean,
    angleUnit: AngleUnit,
    lastHistoryText: String?,
    onCopyResult: (String) -> Unit,
    onToggleSign: () -> Unit,
    onOpenHistory: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val keyColors = LocalCalculatorKeyColors.current
    val scrollState = rememberScrollState()
    val formattedExpression = remember(expression) {
        if (expression.isEmpty()) "0" else ExpressionEngine.formatExpressionForDisplay(expression)
    }

    LaunchedEffect(formattedExpression) {
        if (scrollState.maxValue > 0) {
            scrollState.scrollTo(scrollState.maxValue)
        }
    }

    val activeError = committedError ?: previewError
    val valueToCopy = when {
        previewResult.isNotEmpty() -> previewResult
        expression.isNotEmpty() && committedError == null -> formattedExpression
        else -> ""
    }

    val mainFontSize = when {
        compact && formattedExpression.length > 14 -> 28.sp
        compact && formattedExpression.length > 10 -> 34.sp
        compact -> 42.sp
        formattedExpression.length > 18 -> 30.sp
        formattedExpression.length > 13 -> 38.sp
        formattedExpression.length > 9 -> 46.sp
        else -> 58.sp
    }

    val panelShape = remember { RoundedCornerShape(30.dp) }
    val glassFill = remember(keyColors) {
        Brush.linearGradient(
            colors = listOf(
                keyColors.displaySurface.copy(alpha = if (keyColors.isDark) 0.16f else 0.72f),
                keyColors.displaySurface.copy(alpha = if (keyColors.isDark) 0.06f else 0.36f),
            ),
            start = Offset.Zero,
            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
        )
    }
    val glassBorder = remember(keyColors) {
        Brush.linearGradient(
            colors = listOf(
                keyColors.glassRimStart,
                keyColors.glassRimEnd,
                keyColors.glassRimStart.copy(alpha = if (keyColors.isDark) 0.18f else 0.45f),
            ),
            start = Offset.Zero,
            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(panelShape)
            .background(glassFill)
            .drawWithCache {
                val sheenCenter = Offset(size.width * 0.18f, 0f)
                val sheenRadius = size.width * 0.72f
                val sheenBrush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (keyColors.isDark) 0.12f else 0.45f),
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
            .border(width = 0.85.dp, brush = glassBorder, shape = panelShape),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = if (compact) 10.dp else 16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (isScientificExpanded) {
                        StatusChip(
                            label = if (angleUnit == AngleUnit.DEG) {
                                stringResource(R.string.label_deg)
                            } else {
                                stringResource(R.string.label_rad)
                            },
                            accent = true,
                        )
                    }
                    if (!lastHistoryText.isNullOrEmpty()) {
                        Box(
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(role = Role.Button, onClick = onOpenHistory)
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                                .testTag("last_history_chip"),
                        ) {
                            Text(
                                text = lastHistoryText,
                                style = MaterialTheme.typography.labelSmall,
                                color = keyColors.secondaryText.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Quick ± sign toggle action
                    IconButton(
                        onClick = onToggleSign,
                        modifier = Modifier.testTag("toggle_sign_button"),
                    ) {
                        Text(
                            text = "±",
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 18.sp,
                            color = keyColors.secondaryText,
                        )
                    }

                    if (valueToCopy.isNotEmpty() && activeError == null) {
                        IconButton(
                            onClick = { onCopyResult(valueToCopy) },
                            modifier = Modifier.testTag("copy_result_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = stringResource(R.string.cd_copy_result),
                                tint = keyColors.secondaryText,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.End,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(scrollState)
                        .clickable(
                            enabled = valueToCopy.isNotEmpty() && activeError == null,
                            onClick = { onCopyResult(valueToCopy) },
                        ),
                    contentAlignment = Alignment.CenterEnd,
                ) {
                    Text(
                        text = formattedExpression,
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = if (justEvaluated) FontWeight.SemiBold else FontWeight.Medium,
                        fontSize = mainFontSize,
                        lineHeight = mainFontSize * 1.15f,
                        letterSpacing = (-1.0).sp,
                        color = if (expression.isEmpty()) {
                            keyColors.secondaryText.copy(alpha = 0.45f)
                        } else if (committedError != null) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.onBackground
                        },
                        maxLines = 1,
                        textAlign = TextAlign.End,
                        modifier = Modifier.testTag("expression_display"),
                    )
                }

                Spacer(modifier = Modifier.height(if (compact) 4.dp else 8.dp))

                AnimatedContent(
                    targetState = when {
                        activeError != null -> PreviewDisplayState.Error(activeError)
                        previewResult.isNotEmpty() -> PreviewDisplayState.Result(previewResult)
                        else -> PreviewDisplayState.Empty
                    },
                    transitionSpec = {
                        (fadeIn(animationSpec = tween(120)) +
                            slideInVertically(animationSpec = tween(120)) { it / 4 }) togetherWith
                            (fadeOut(animationSpec = tween(90)) +
                                slideOutVertically(animationSpec = tween(90)) { -it / 4 })
                    },
                    label = "preview_transition",
                ) { preview ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(if (compact) 28.dp else 36.dp),
                        contentAlignment = Alignment.CenterEnd,
                    ) {
                        when (preview) {
                            is PreviewDisplayState.Error -> {
                                Text(
                                    text = stringResource(errorMessageRes(preview.error)),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.error,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.testTag("error_display"),
                                )
                            }

                            is PreviewDisplayState.Result -> {
                                Text(
                                    text = "= ${preview.formatted}",
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontSize = if (compact) 20.sp else 26.sp,
                                    ),
                                    color = keyColors.secondaryText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.testTag("preview_display"),
                                )
                            }

                            PreviewDisplayState.Empty -> Unit
                        }
                    }
                }
            }
        }
    }
}

private sealed interface PreviewDisplayState {
    data object Empty : PreviewDisplayState
    data class Result(val formatted: String) : PreviewDisplayState
    data class Error(val error: CalcError) : PreviewDisplayState
}

@Composable
private fun StatusChip(
    label: String,
    accent: Boolean,
) {
    val keyColors = LocalCalculatorKeyColors.current
    val primaryColor = MaterialTheme.colorScheme.primary
    val borderColor = remember(accent, primaryColor, keyColors) {
        if (accent) primaryColor.copy(alpha = 0.45f) else keyColors.glassRimStart.copy(alpha = 0.5f)
    }

    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(if (accent) keyColors.accentTint else keyColors.utilityKey)
            .border(width = 0.75.dp, color = borderColor, shape = CircleShape),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (accent) primaryColor else keyColors.secondaryText,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

private fun errorMessageRes(error: CalcError): Int {
    return when (error) {
        CalcError.DIVIDE_BY_ZERO -> R.string.error_divide_by_zero
        CalcError.INVALID_EXPRESSION -> R.string.error_invalid_expression
        CalcError.DOMAIN_ERROR -> R.string.error_domain
        CalcError.OVERFLOW -> R.string.error_overflow
    }
}
