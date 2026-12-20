package com.example.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.calculator.CalculatorViewModel
import com.example.ui.components.CalculatorDisplay
import com.example.ui.components.CalculatorKeypad
import com.example.ui.components.HistoryContent
import com.example.ui.components.HistorySheet
import com.example.ui.components.KeypadActions
import com.example.ui.components.UnitConverterSheet
import com.example.ui.theme.LocalCalculatorKeyColors
import kotlinx.coroutines.launch

@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel,
    isDarkTheme: Boolean,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val clipboardManager = LocalClipboardManager.current
    val copiedMessage = stringResource(R.string.msg_copied)
    val clearedMessage = stringResource(R.string.msg_cleared)
    val keyColors = LocalCalculatorKeyColors.current
    val baseBackground = MaterialTheme.colorScheme.background

    val showToast: (String) -> Unit = remember(coroutineScope, snackbarHostState) {
        { message ->
            coroutineScope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(
                    message = message,
                    duration = SnackbarDuration.Short,
                )
            }
        }
    }

    val keypadActions = remember(viewModel, clearedMessage, showToast) {
        KeypadActions(
            onDigit = viewModel::onDigit,
            onOperator = viewModel::onOperator,
            onDecimal = viewModel::onDecimalPoint,
            onClear = viewModel::onClear,
            onLongPressClear = {
                viewModel.onClear()
                showToast(clearedMessage)
            },
            onBackspace = viewModel::onBackspace,
            onEquals = viewModel::onEquals,
            onPercent = viewModel::onPercent,
            onParensToggle = viewModel::onParenthesisToggle,
            onOpenParen = viewModel::onOpenParenthesis,
            onCloseParen = viewModel::onCloseParenthesis,
            onFunction = viewModel::onFunction,
            onConstant = viewModel::onConstant,
            onPower = viewModel::onPower,
            onSquare = viewModel::onSquare,
            onReciprocal = viewModel::onReciprocal,
            onFactorial = viewModel::onFactorial,
            onToggleAngleUnit = viewModel::onToggleAngleUnit,
            onToggleSecondPage = viewModel::onToggleSecondPage,
        )
    }

    val onCopyResult: (String) -> Unit = remember(clipboardManager, copiedMessage, showToast) {
        { text ->
            clipboardManager.setText(AnnotatedString(text))
            showToast(copiedMessage)
        }
    }

    val lastHistoryText = remember(state.history) {
        state.history.firstOrNull()?.let { "${it.expression} = ${it.result}" }
    }

    // Cached ambient gradient backdrop — zero shader allocations per frame
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(baseBackground)
            .drawWithCache {
                val orbAlpha = if (keyColors.isDark) 0.36f else 0.56f
                val orb1Center = Offset(size.width * 0.12f, size.height * 0.14f)
                val orb1Radius = size.maxDimension * 0.52f
                val orb1Brush = Brush.radialGradient(
                    colors = listOf(keyColors.orbPrimary.copy(alpha = orbAlpha), Color.Transparent),
                    center = orb1Center,
                    radius = orb1Radius,
                )

                val orb2Center = Offset(size.width * 0.88f, size.height * 0.82f)
                val orb2Radius = size.maxDimension * 0.50f
                val orb2Brush = Brush.radialGradient(
                    colors = listOf(
                        keyColors.orbSecondary.copy(alpha = if (keyColors.isDark) 0.30f else 0.48f),
                        Color.Transparent,
                    ),
                    center = orb2Center,
                    radius = orb2Radius,
                )

                val orb3Center = Offset(size.width * 0.20f, size.height * 0.72f)
                val orb3Radius = size.maxDimension * 0.45f
                val orb3Brush = Brush.radialGradient(
                    colors = listOf(
                        keyColors.orbTertiary.copy(alpha = if (keyColors.isDark) 0.24f else 0.44f),
                        Color.Transparent,
                    ),
                    center = orb3Center,
                    radius = orb3Radius,
                )

                onDrawBehind {
                    drawCircle(brush = orb1Brush, radius = orb1Radius, center = orb1Center)
                    drawCircle(brush = orb2Brush, radius = orb2Radius, center = orb2Center)
                    drawCircle(brush = orb3Brush, radius = orb3Radius, center = orb3Center)
                }
            },
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        ) { innerPadding ->
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                val isWide = maxWidth >= 700.dp
                val isShort = maxHeight < 640.dp

                if (isWide) {
                    val sideShape = remember { RoundedCornerShape(30.dp) }
                    val sideBrush = remember(keyColors) {
                        Brush.linearGradient(
                            colors = listOf(
                                keyColors.displaySurface.copy(alpha = if (keyColors.isDark) 0.16f else 0.72f),
                                keyColors.displaySurface.copy(alpha = if (keyColors.isDark) 0.06f else 0.40f),
                            ),
                            start = Offset.Zero,
                            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
                        )
                    }
                    val sideBorder = remember(keyColors) {
                        Brush.linearGradient(
                            colors = listOf(keyColors.glassRimStart, keyColors.glassRimEnd),
                            start = Offset.Zero,
                            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1.3f)
                                .fillMaxHeight(),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            CalculatorTopBar(
                                isScientificExpanded = state.isScientificExpanded,
                                isDarkTheme = isDarkTheme,
                                showHistoryButton = false,
                                onToggleScientific = viewModel::onToggleScientific,
                                onOpenConverter = viewModel::onOpenConverter,
                                onOpenHistory = viewModel::onOpenHistory,
                                onToggleTheme = viewModel::onToggleTheme,
                            )
                            CalculatorDisplay(
                                expression = state.expression,
                                previewResult = state.previewResult,
                                previewError = state.previewError,
                                committedError = state.committedError,
                                justEvaluated = state.justEvaluated,
                                isScientificExpanded = state.isScientificExpanded,
                                angleUnit = state.angleUnit,
                                lastHistoryText = lastHistoryText,
                                onCopyResult = onCopyResult,
                                onToggleSign = viewModel::onToggleSign,
                                onOpenHistory = viewModel::onOpenHistory,
                                compact = isShort,
                                modifier = Modifier.weight(if (state.isScientificExpanded) 0.9f else 1f),
                            )
                            CalculatorKeypad(
                                isScientificExpanded = state.isScientificExpanded,
                                isSecondPage = state.isSecondPage,
                                angleUnit = state.angleUnit,
                                actions = keypadActions,
                                keySpacing = 10.dp,
                                compact = true,
                                modifier = Modifier.weight(if (state.isScientificExpanded) 2.25f else 1.85f),
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(0.85f)
                                .fillMaxHeight()
                                .clip(sideShape)
                                .background(sideBrush)
                                .border(0.85.dp, sideBorder, sideShape),
                        ) {
                            HistoryContent(
                                history = state.history,
                                onLoadResult = viewModel::onLoadHistoryResult,
                                onLoadExpression = viewModel::onLoadHistoryExpression,
                                onCopyResult = onCopyResult,
                                onDeleteItem = viewModel::onDeleteHistoryItem,
                                onRequestClearAll = viewModel::onRequestClearHistory,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }

                    if (state.showClearHistoryConfirm) {
                        AlertDialog(
                            onDismissRequest = viewModel::onDismissClearHistoryDialog,
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            title = { Text(stringResource(R.string.label_clear_history_dialog_title)) },
                            text = {
                                Text(
                                    text = stringResource(R.string.label_clear_history_dialog_body),
                                    color = keyColors.secondaryText,
                                )
                            },
                            confirmButton = {
                                TextButton(
                                    onClick = viewModel::onConfirmClearHistory,
                                    modifier = Modifier.testTag("confirm_clear_history_button"),
                                ) {
                                    Text(
                                        text = stringResource(R.string.action_confirm_clear),
                                        color = MaterialTheme.colorScheme.error,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            },
                            dismissButton = {
                                TextButton(
                                    onClick = viewModel::onDismissClearHistoryDialog,
                                    modifier = Modifier.testTag("cancel_clear_history_button"),
                                ) {
                                    Text(stringResource(R.string.action_cancel))
                                }
                            },
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 560.dp)
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            CalculatorTopBar(
                                isScientificExpanded = state.isScientificExpanded,
                                isDarkTheme = isDarkTheme,
                                showHistoryButton = true,
                                onToggleScientific = viewModel::onToggleScientific,
                                onOpenConverter = viewModel::onOpenConverter,
                                onOpenHistory = viewModel::onOpenHistory,
                                onToggleTheme = viewModel::onToggleTheme,
                            )

                            CalculatorDisplay(
                                expression = state.expression,
                                previewResult = state.previewResult,
                                previewError = state.previewError,
                                committedError = state.committedError,
                                justEvaluated = state.justEvaluated,
                                isScientificExpanded = state.isScientificExpanded,
                                angleUnit = state.angleUnit,
                                lastHistoryText = lastHistoryText,
                                onCopyResult = onCopyResult,
                                onToggleSign = viewModel::onToggleSign,
                                onOpenHistory = viewModel::onOpenHistory,
                                compact = state.isScientificExpanded || isShort,
                                modifier = Modifier.weight(
                                    if (state.isScientificExpanded) 0.88f else 1.05f
                                ),
                            )

                            CalculatorKeypad(
                                isScientificExpanded = state.isScientificExpanded,
                                isSecondPage = state.isSecondPage,
                                angleUnit = state.angleUnit,
                                actions = keypadActions,
                                keySpacing = if (state.isScientificExpanded) 8.dp else 12.dp,
                                compact = isShort,
                                modifier = Modifier.weight(
                                    if (state.isScientificExpanded) 2.35f else 1.95f
                                ),
                            )

                            Spacer(modifier = Modifier.height(2.dp))
                        }
                    }

                    if (state.showHistorySheet) {
                        HistorySheet(
                            history = state.history,
                            showClearConfirm = state.showClearHistoryConfirm,
                            onDismiss = viewModel::onDismissHistory,
                            onLoadResult = viewModel::onLoadHistoryResult,
                            onLoadExpression = viewModel::onLoadHistoryExpression,
                            onCopyResult = onCopyResult,
                            onDeleteItem = viewModel::onDeleteHistoryItem,
                            onRequestClearAll = viewModel::onRequestClearHistory,
                            onDismissClearConfirm = viewModel::onDismissClearHistoryDialog,
                            onConfirmClearAll = viewModel::onConfirmClearHistory,
                        )
                    }
                }

                if (state.showConverterSheet) {
                    val seed = if (state.previewResult.isNotEmpty()) {
                        state.previewResult
                    } else {
                        state.expression
                    }
                    UnitConverterSheet(
                        initialInput = seed,
                        onDismiss = viewModel::onDismissConverter,
                        onCopyResult = onCopyResult,
                    )
                }
            }
        }
    }
}

@Composable
private fun CalculatorTopBar(
    isScientificExpanded: Boolean,
    isDarkTheme: Boolean,
    showHistoryButton: Boolean,
    onToggleScientific: () -> Unit,
    onOpenConverter: () -> Unit,
    onOpenHistory: () -> Unit,
    onToggleTheme: () -> Unit,
) {
    val keyColors = LocalCalculatorKeyColors.current
    val primaryColor = MaterialTheme.colorScheme.primary
    val toggleBg by animateColorAsState(
        targetValue = if (isScientificExpanded) keyColors.accentTint else keyColors.digitKey,
        animationSpec = tween(160),
        label = "scientific_toggle_bg",
    )
    val toggleFg by animateColorAsState(
        targetValue = if (isScientificExpanded) primaryColor else keyColors.digitKeyText,
        animationSpec = tween(160),
        label = "scientific_toggle_fg",
    )
    val rimBrush = remember(keyColors) {
        Brush.linearGradient(
            colors = listOf(keyColors.glassRimStart, keyColors.glassRimEnd),
            start = Offset.Zero,
            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
        )
    }
    val activeBorderBrush = remember(primaryColor) {
        Brush.linearGradient(
            colors = listOf(
                primaryColor.copy(alpha = 0.65f),
                primaryColor.copy(alpha = 0.25f),
            )
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(toggleBg)
                .border(
                    width = 0.85.dp,
                    brush = if (isScientificExpanded) activeBorderBrush else rimBrush,
                    shape = CircleShape,
                )
                .clickable(role = Role.Button, onClick = onToggleScientific)
                .testTag("scientific_mode_toggle"),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Functions,
                    contentDescription = stringResource(R.string.cd_scientific_toggle),
                    tint = toggleFg,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = if (isScientificExpanded) {
                        stringResource(R.string.label_scientific)
                    } else {
                        stringResource(R.string.label_basic)
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = toggleFg,
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            GlassIconBubble(
                icon = Icons.Rounded.Straighten,
                contentDescription = stringResource(R.string.cd_converter),
                rimBrush = rimBrush,
                testTag = "converter_button",
                onClick = onOpenConverter,
            )

            if (showHistoryButton) {
                GlassIconBubble(
                    icon = Icons.Rounded.History,
                    contentDescription = stringResource(R.string.cd_history),
                    rimBrush = rimBrush,
                    testTag = "history_button",
                    onClick = onOpenHistory,
                )
            }

            GlassIconBubble(
                icon = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                contentDescription = stringResource(R.string.cd_theme_toggle),
                rimBrush = rimBrush,
                testTag = "theme_toggle_button",
                onClick = onToggleTheme,
            )
        }
    }
}

@Composable
private fun GlassIconBubble(
    icon: ImageVector,
    contentDescription: String,
    rimBrush: Brush,
    testTag: String,
    onClick: () -> Unit,
) {
    val keyColors = LocalCalculatorKeyColors.current

    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(keyColors.digitKey)
            .border(0.85.dp, rimBrush, CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.size(21.dp),
        )
    }
}
