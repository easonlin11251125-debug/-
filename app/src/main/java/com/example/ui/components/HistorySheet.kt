package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.calculator.HistoryEntry
import com.example.ui.theme.LocalCalculatorKeyColors
import com.example.ui.theme.SpaceGroteskFontFamily
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistorySheet(
    history: List<HistoryEntry>,
    showClearConfirm: Boolean,
    onDismiss: () -> Unit,
    onLoadResult: (HistoryEntry) -> Unit,
    onLoadExpression: (HistoryEntry) -> Unit,
    onCopyResult: (String) -> Unit,
    onDeleteItem: (Long) -> Unit,
    onRequestClearAll: () -> Unit,
    onDismissClearConfirm: () -> Unit,
    onConfirmClearAll: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        modifier = Modifier.testTag("history_sheet"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding(),
        ) {
            HistoryContent(
                history = history,
                onLoadResult = onLoadResult,
                onLoadExpression = onLoadExpression,
                onCopyResult = onCopyResult,
                onDeleteItem = onDeleteItem,
                onRequestClearAll = onRequestClearAll,
                onClose = onDismiss,
                showCloseButton = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(480.dp),
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = onDismissClearConfirm,
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            title = {
                Text(
                    text = stringResource(R.string.label_clear_history_dialog_title),
                    style = MaterialTheme.typography.titleLarge,
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.label_clear_history_dialog_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = LocalCalculatorKeyColors.current.secondaryText,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = onConfirmClearAll,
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
                    onClick = onDismissClearConfirm,
                    modifier = Modifier.testTag("cancel_clear_history_button"),
                ) {
                    Text(text = stringResource(R.string.action_cancel))
                }
            },
        )
    }
}

private sealed interface HistoryRow {
    data class Header(val key: String, val label: String) : HistoryRow
    data class Item(val entry: HistoryEntry, val timeText: String) : HistoryRow
}

@Composable
fun HistoryContent(
    history: List<HistoryEntry>,
    onLoadResult: (HistoryEntry) -> Unit,
    onLoadExpression: (HistoryEntry) -> Unit,
    onCopyResult: (String) -> Unit,
    onDeleteItem: (Long) -> Unit,
    onRequestClearAll: () -> Unit,
    modifier: Modifier = Modifier,
    onClose: (() -> Unit)? = null,
    showCloseButton: Boolean = false,
) {
    val keyColors = LocalCalculatorKeyColors.current
    val todayLabel = stringResource(R.string.label_today)
    val yesterdayLabel = stringResource(R.string.label_yesterday)
    val timeFormatter = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    val dateFormatter = remember { SimpleDateFormat("M月d日", Locale.TRADITIONAL_CHINESE) }

    val rows = remember(history, todayLabel, yesterdayLabel) {
        buildGroupedRows(
            history = history,
            todayLabel = todayLabel,
            yesterdayLabel = yesterdayLabel,
            timeFormatter = timeFormatter,
            dateFormatter = dateFormatter,
        )
    }

    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 8.dp, top = 4.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.History,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = stringResource(R.string.label_history_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                if (history.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(keyColors.utilityKey)
                            .border(0.75.dp, keyColors.glassRimStart.copy(alpha = 0.5f), CircleShape),
                    ) {
                        Text(
                            text = history.size.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            color = keyColors.secondaryText,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (history.isNotEmpty()) {
                    TextButton(
                        onClick = onRequestClearAll,
                        modifier = Modifier.testTag("clear_history_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteSweep,
                            contentDescription = stringResource(R.string.cd_clear_history),
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.size(4.dp))
                        Text(
                            text = stringResource(R.string.label_clear_all),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
                if (showCloseButton && onClose != null) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("close_history_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.cd_close_history),
                            tint = keyColors.secondaryText,
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = keyColors.glassRimEnd.copy(alpha = 0.6f))

        if (history.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(keyColors.utilityKey)
                            .border(0.85.dp, keyColors.glassRimStart.copy(alpha = 0.6f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            tint = keyColors.secondaryText,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                    Text(
                        text = stringResource(R.string.label_history_empty_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = stringResource(R.string.label_history_empty_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = keyColors.secondaryText,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        } else {
            val cardShape = remember { RoundedCornerShape(22.dp) }
            val cardFillBrush = remember(keyColors) {
                Brush.linearGradient(
                    colors = listOf(
                        keyColors.digitKey.copy(alpha = if (keyColors.isDark) 0.16f else 0.72f),
                        keyColors.digitKey.copy(alpha = if (keyColors.isDark) 0.06f else 0.42f),
                    ),
                    start = Offset.Zero,
                    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
                )
            }
            val cardBorderBrush = remember(keyColors) {
                Brush.linearGradient(
                    colors = listOf(keyColors.glassRimStart, keyColors.glassRimEnd),
                    start = Offset.Zero,
                    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
                )
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("history_list"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(
                    items = rows,
                    key = { row ->
                        when (row) {
                            is HistoryRow.Header -> "hdr_${row.key}"
                            is HistoryRow.Item -> row.entry.id
                        }
                    },
                    contentType = { row ->
                        when (row) {
                            is HistoryRow.Header -> "header"
                            is HistoryRow.Item -> "history_card"
                        }
                    },
                ) { row ->
                    when (row) {
                        is HistoryRow.Header -> {
                            Text(
                                text = row.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = keyColors.secondaryText,
                                modifier = Modifier.padding(start = 4.dp, top = 4.dp),
                            )
                        }

                        is HistoryRow.Item -> {
                            HistoryEntryCard(
                                entry = row.entry,
                                timeText = row.timeText,
                                shape = cardShape,
                                fillBrush = cardFillBrush,
                                borderBrush = cardBorderBrush,
                                onLoadResult = { onLoadResult(row.entry) },
                                onLoadExpression = { onLoadExpression(row.entry) },
                                onCopyResult = { onCopyResult(row.entry.result) },
                                onDelete = { onDeleteItem(row.entry.id) },
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun buildGroupedRows(
    history: List<HistoryEntry>,
    todayLabel: String,
    yesterdayLabel: String,
    timeFormatter: SimpleDateFormat,
    dateFormatter: SimpleDateFormat,
): List<HistoryRow> {
    if (history.isEmpty()) return emptyList()
    val todayCal = Calendar.getInstance()
    val yesterdayCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
    val itemCal = Calendar.getInstance()

    val output = mutableListOf<HistoryRow>()
    var lastHeader: String? = null

    history.forEach { entry ->
        val ts = entry.timestampMillis
        val headerLabel = if (ts > 0L) {
            itemCal.timeInMillis = ts
            when {
                sameDay(itemCal, todayCal) -> todayLabel
                sameDay(itemCal, yesterdayCal) -> yesterdayLabel
                else -> dateFormatter.format(Date(ts))
            }
        } else {
            todayLabel
        }
        if (headerLabel != lastHeader) {
            output.add(HistoryRow.Header(key = headerLabel, label = headerLabel))
            lastHeader = headerLabel
        }
        val timeText = if (ts > 0L) timeFormatter.format(Date(ts)) else ""
        output.add(HistoryRow.Item(entry = entry, timeText = timeText))
    }
    return output
}

private fun sameDay(a: Calendar, b: Calendar): Boolean {
    return a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
        a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)
}

@Composable
private fun HistoryEntryCard(
    entry: HistoryEntry,
    timeText: String,
    shape: RoundedCornerShape,
    fillBrush: Brush,
    borderBrush: Brush,
    onLoadResult: () -> Unit,
    onLoadExpression: () -> Unit,
    onCopyResult: () -> Unit,
    onDelete: () -> Unit,
) {
    val keyColors = LocalCalculatorKeyColors.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(fillBrush)
            .border(0.85.dp, borderBrush, shape)
            .clickable(onClick = onLoadResult)
            .testTag("history_item_${entry.id}"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = entry.expression,
                        style = MaterialTheme.typography.bodyLarge,
                        color = keyColors.secondaryText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "= ${entry.result}",
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onCopyResult,
                        modifier = Modifier.testTag("copy_history_${entry.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = stringResource(R.string.cd_copy_result),
                            tint = keyColors.secondaryText,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("delete_history_${entry.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_delete_item),
                            tint = keyColors.secondaryText,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = timeText,
                    style = MaterialTheme.typography.labelSmall,
                    color = keyColors.secondaryText.copy(alpha = 0.78f),
                )
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(keyColors.utilityKey)
                        .border(0.75.dp, keyColors.glassRimStart.copy(alpha = 0.6f), CircleShape)
                        .clickable(onClick = onLoadExpression)
                        .testTag("load_expr_${entry.id}"),
                ) {
                    Text(
                        text = stringResource(R.string.action_load_expression),
                        style = MaterialTheme.typography.labelMedium,
                        color = keyColors.utilityKeyText,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }
        }
    }
}
