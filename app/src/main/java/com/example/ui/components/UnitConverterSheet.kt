package com.example.ui.components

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.calculator.ExpressionEngine
import com.example.converter.ConverterCategory
import com.example.converter.UnitConverterEngine
import com.example.converter.UnitDef
import com.example.ui.theme.LocalCalculatorKeyColors
import com.example.ui.theme.SpaceGroteskFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnitConverterSheet(
    initialInput: String,
    onDismiss: () -> Unit,
    onCopyResult: (String) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val keyColors = LocalCalculatorKeyColors.current

    var selectedCategory by rememberSaveable { mutableStateOf(ConverterCategory.LENGTH) }
    var fromUnitId by rememberSaveable(selectedCategory) {
        mutableStateOf(
            when (selectedCategory) {
                ConverterCategory.LENGTH -> "cm"
                ConverterCategory.WEIGHT -> "kg"
                ConverterCategory.TEMPERATURE -> "c"
                ConverterCategory.AREA -> "ping"
                ConverterCategory.VOLUME -> "l"
                ConverterCategory.SPEED -> "kmh"
                ConverterCategory.DATA -> "mb"
            }
        )
    }
    var toUnitId by rememberSaveable(selectedCategory) {
        mutableStateOf(
            when (selectedCategory) {
                ConverterCategory.LENGTH -> "m"
                ConverterCategory.WEIGHT -> "tw_jin"
                ConverterCategory.TEMPERATURE -> "f"
                ConverterCategory.AREA -> "m2"
                ConverterCategory.VOLUME -> "ml"
                ConverterCategory.SPEED -> "ms"
                ConverterCategory.DATA -> "gb"
            }
        )
    }
    var inputText by rememberSaveable {
        val cleaned = initialInput.replace(",", "").replace("−", "-")
        mutableStateOf(if (cleaned.toDoubleOrNull() != null) cleaned else "1")
    }

    val fromUnit = selectedCategory.units.firstOrNull { it.id == fromUnitId } ?: selectedCategory.units.first()
    val toUnit = selectedCategory.units.firstOrNull { it.id == toUnitId } ?: selectedCategory.units.last()

    val numericInput = inputText.toDoubleOrNull()
    val convertedText = remember(numericInput, selectedCategory, fromUnit, toUnit) {
        if (numericInput == null) {
            "—"
        } else {
            val res = UnitConverterEngine.convert(numericInput, selectedCategory, fromUnit, toUnit)
            ExpressionEngine.formatNumber(res)
        }
    }

    val rimBrush = remember(keyColors) {
        Brush.linearGradient(
            colors = listOf(keyColors.glassRimStart, keyColors.glassRimEnd),
            start = Offset.Zero,
            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
        )
    }
    val cardFill = remember(keyColors) {
        Brush.linearGradient(
            colors = listOf(
                keyColors.digitKey.copy(alpha = if (keyColors.isDark) 0.16f else 0.72f),
                keyColors.digitKey.copy(alpha = if (keyColors.isDark) 0.06f else 0.40f),
            ),
            start = Offset.Zero,
            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        modifier = Modifier.testTag("unit_converter_sheet"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = 20.dp),
        ) {
            // Header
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
                        imageVector = Icons.Rounded.Straighten,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = stringResource(R.string.label_converter_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_converter_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_close_converter),
                        tint = keyColors.secondaryText,
                    )
                }
            }

            HorizontalDivider(color = keyColors.glassRimEnd.copy(alpha = 0.55f))

            Spacer(modifier = Modifier.height(14.dp))

            // Category Pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ConverterCategory.entries.forEach { category ->
                    val selected = category == selectedCategory
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (selected) keyColors.accentTint else keyColors.utilityKey)
                            .border(
                                width = 0.85.dp,
                                brush = if (selected) {
                                    Brush.linearGradient(
                                        listOf(
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                                        )
                                    )
                                } else {
                                    rimBrush
                                },
                                shape = CircleShape,
                            )
                            .clickable(role = Role.Tab) {
                                selectedCategory = category
                            }
                            .testTag("converter_cat_${category.name.lowercase()}"),
                    ) {
                        Text(
                            text = stringResource(category.labelRes),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                keyColors.utilityKeyText
                            },
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // FROM card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(cardFill)
                    .border(0.85.dp, rimBrush, RoundedCornerShape(22.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.label_converter_from),
                        style = MaterialTheme.typography.labelMedium,
                        color = keyColors.secondaryText,
                    )
                    UnitPickerButton(
                        selected = fromUnit,
                        units = selectedCategory.units,
                        onSelect = { fromUnitId = it.id },
                        testTag = "from_unit_picker",
                    )
                }

                OutlinedTextField(
                    value = inputText,
                    onValueChange = { raw ->
                        val filtered = raw.filter { it.isDigit() || it == '.' || it == '-' }
                        if (filtered.count { it == '.' } <= 1 && filtered.count { it == '-' } <= 1) {
                            inputText = filtered
                        }
                    },
                    placeholder = { Text(stringResource(R.string.label_converter_input_hint)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    textStyle = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = keyColors.glassRimEnd,
                        focusedContainerColor = keyColors.displaySurface,
                        unfocusedContainerColor = keyColors.displaySurface,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("converter_input"),
                )
            }

            // Circular Glass Swap Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(keyColors.operatorKey)
                        .border(0.85.dp, rimBrush, CircleShape)
                        .clickable(role = Role.Button) {
                            val oldFrom = fromUnitId
                            fromUnitId = toUnitId
                            toUnitId = oldFrom
                        }
                        .testTag("swap_units_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SwapVert,
                        contentDescription = stringResource(R.string.cd_swap_units),
                        tint = keyColors.operatorKeyText,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            // TO card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(cardFill)
                    .border(0.85.dp, rimBrush, RoundedCornerShape(22.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.label_converter_to),
                        style = MaterialTheme.typography.labelMedium,
                        color = keyColors.secondaryText,
                    )
                    UnitPickerButton(
                        selected = toUnit,
                        units = selectedCategory.units,
                        onSelect = { toUnitId = it.id },
                        testTag = "to_unit_picker",
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = convertedText,
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 32.sp,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("converter_result"),
                    )

                    if (convertedText != "—") {
                        IconButton(
                            onClick = { onCopyResult(convertedText) },
                            modifier = Modifier.testTag("copy_converter_result"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = stringResource(R.string.cd_copy_result),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UnitPickerButton(
    selected: UnitDef,
    units: List<UnitDef>,
    onSelect: (UnitDef) -> Unit,
    testTag: String,
) {
    val keyColors = LocalCalculatorKeyColors.current
    var expanded by remember { mutableStateOf(false) }

    Box {
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(keyColors.utilityKey)
                .border(0.75.dp, keyColors.glassRimStart.copy(alpha = 0.6f), CircleShape)
                .clickable(role = Role.DropdownList) { expanded = true }
                .testTag(testTag),
        ) {
            Text(
                text = "${selected.label} ▾",
                style = MaterialTheme.typography.labelLarge,
                color = keyColors.utilityKeyText,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ) {
            units.forEach { unit ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = unit.label,
                            fontWeight = if (unit.id == selected.id) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (unit.id == selected.id) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onBackground
                            },
                        )
                    },
                    onClick = {
                        expanded = false
                        onSelect(unit)
                    },
                )
            }
        }
    }
}
