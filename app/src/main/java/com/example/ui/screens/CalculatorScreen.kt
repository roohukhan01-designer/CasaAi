package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.DoorFront
import androidx.compose.material.icons.rounded.Shower
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DoorItem
import com.example.data.SanitaryItem
import com.example.data.TileItem
import com.example.domain.QuoteCalculator
import com.example.ui.ComputedQuoteSnapshot
import com.example.ui.QuoteDraftState
import com.example.ui.components.QuantityStepper
import com.example.ui.components.SectionHeader
import com.example.ui.components.SelectablePill
import com.example.ui.components.ShowroomCard
import com.example.ui.components.SwatchCircle
import com.example.ui.theme.MonoFontFamily

@Composable
fun CalculatorScreen(
    draft: QuoteDraftState,
    snapshot: ComputedQuoteSnapshot,
    tiles: List<TileItem>,
    sanitaryItems: List<SanitaryItem>,
    doors: List<DoorItem>,
    onLengthChange: (String) -> Unit,
    onWidthChange: (String) -> Unit,
    onWallHeightChange: (String) -> Unit,
    onIncludeWallChange: (Boolean) -> Unit,
    onOpeningsChange: (String) -> Unit,
    onWastagePreset: (Int) -> Unit,
    onEnableCustomWastage: () -> Unit,
    onCustomWastageChange: (String) -> Unit,
    onTilesPerBoxChange: (Int) -> Unit,
    onSelectTile: (TileItem) -> Unit,
    onSetSanitaryQty: (Long, Int) -> Unit,
    onSetDoorQty: (Long, Int) -> Unit,
    onGoToQuote: () -> Unit
) {
    val calc = snapshot.calculation

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("calculator_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Live Result Summary Card (Dark Charcoal Showroom Ledger)
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "LIVE MATERIAL ESTIMATE",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primaryContainer
                            )
                            Text(
                                text = snapshot.selectedTile?.name ?: "Select a Tile",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    // 2x2 KPI Grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CalcKpiTile(
                            label = "NET AREA",
                            value = "${QuoteCalculator.formatNumber(calc.netAreaSqFt)} sq.ft",
                            modifier = Modifier.weight(1f)
                        )
                        CalcKpiTile(
                            label = "W/ ${calc.wastagePercent}% WASTAGE",
                            value = "${QuoteCalculator.formatNumber(calc.totalAreaWithWastageSqFt)} sq.ft",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CalcKpiTile(
                            label = "EXACT TILES",
                            value = "${calc.exactTilesNeeded} pcs",
                            sub = snapshot.selectedTile?.dimensionLabel ?: "",
                            modifier = Modifier.weight(1f)
                        )
                        CalcKpiTile(
                            label = "BOXES NEEDED",
                            value = "${calc.boxesNeeded} boxes",
                            sub = "${calc.tilesPerBox} tiles/box",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(Modifier.height(14.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.16f))
                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "TILE SUBTOTAL",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.7f)
                            )
                            Text(
                                text = QuoteCalculator.formatPkr(calc.tileSubtotalPkr),
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = MonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.primaryContainer
                            )
                        }
                        Button(
                            onClick = onGoToQuote,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.testTag("calculator_view_quote_button")
                        ) {
                            Text("View Quote")
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        // Dimensions Input Card
        item {
            ShowroomCard {
                SectionHeader(eyebrow = "DIMENSIONS (FEET)", title = "Room Measurements")
                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = draft.lengthInput,
                        onValueChange = onLengthChange,
                        label = { Text("Length (ft)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_room_length")
                    )
                    OutlinedTextField(
                        value = draft.widthInput,
                        onValueChange = onWidthChange,
                        label = { Text("Width (ft)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_room_width")
                    )
                }

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Include Wall Tiles", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Adds perimeter wall area (2 × (L + W) × H)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = draft.includeWallTiles,
                        onCheckedChange = onIncludeWallChange,
                        modifier = Modifier.testTag("toggle_wall_tiles")
                    )
                }

                AnimatedVisibility(visible = draft.includeWallTiles) {
                    OutlinedTextField(
                        value = draft.wallHeightInput,
                        onValueChange = onWallHeightChange,
                        label = { Text("Wall Height (ft)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp)
                            .testTag("input_wall_height")
                    )
                }

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = draft.openingsInput,
                    onValueChange = onOpeningsChange,
                    label = { Text("Subtract Openings — Doors / Windows (sq. ft.)") },
                    supportingText = { Text("Tip: standard 3 × 7 ft door = 21 sq. ft.") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_openings_sqft")
                )

                Spacer(Modifier.height(14.dp))
                HorizontalDivider()
                Spacer(Modifier.height(14.dp))

                // Wastage Selector
                Text("Wastage Allowance", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SelectablePill(
                        label = "0%",
                        selected = !draft.useCustomWastage && draft.wastagePercent == 0,
                        onClick = { onWastagePreset(0) },
                        modifier = Modifier.weight(1f).testTag("wastage_0")
                    )
                    SelectablePill(
                        label = "10% Std",
                        selected = !draft.useCustomWastage && draft.wastagePercent == 10,
                        onClick = { onWastagePreset(10) },
                        modifier = Modifier.weight(1.25f).testTag("wastage_10")
                    )
                    SelectablePill(
                        label = "15% Diag",
                        selected = !draft.useCustomWastage && draft.wastagePercent == 15,
                        onClick = { onWastagePreset(15) },
                        modifier = Modifier.weight(1.25f).testTag("wastage_15")
                    )
                    SelectablePill(
                        label = "Custom",
                        selected = draft.useCustomWastage,
                        onClick = onEnableCustomWastage,
                        modifier = Modifier.weight(1.1f).testTag("wastage_custom")
                    )
                }

                AnimatedVisibility(visible = draft.useCustomWastage) {
                    OutlinedTextField(
                        value = draft.customWastageInput,
                        onValueChange = onCustomWastageChange,
                        label = { Text("Custom Wastage (%)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp)
                    )
                }

                Spacer(Modifier.height(14.dp))

                // Tiles Per Box Stepper
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Tiles Per Box", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Editable packing count for box rounding",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    QuantityStepper(
                        value = draft.tilesPerBoxOverride,
                        minValue = 1,
                        onDecrement = { onTilesPerBoxChange(draft.tilesPerBoxOverride - 1) },
                        onIncrement = { onTilesPerBoxChange(draft.tilesPerBoxOverride + 1) },
                        modifier = Modifier.testTag("tiles_per_box_stepper")
                    )
                }
            }
        }

        // Quick tile picker
        item {
            ShowroomCard {
                SectionHeader(eyebrow = "ACTIVE TILE", title = "Switch Tile Selection")
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    tiles.forEach { tile ->
                        val isSelected = snapshot.selectedTile?.id == tile.id
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSelectTile(tile) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f),
                            border = BorderStroke(
                                if (isSelected) 1.5.dp else 1.dp,
                                if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                SwatchCircle(hexColor = tile.swatchHex, size = 30.dp)
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(tile.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        "${tile.dimensionLabel} · ${tile.tilesPerBox}/box",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "${QuoteCalculator.formatPkr(tile.pricePerSqFt)}/sq.ft",
                                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Sanitary Ware Add-ons
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Shower, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                Text("Sanitary Ware Add-Ons", style = MaterialTheme.typography.headlineSmall)
            }
        }
        items(sanitaryItems, key = { "calc_san_${it.id}" }) { item ->
            val qty = draft.sanitaryQuantities[item.id] ?: 0
            AddonStepperRow(
                swatchHex = item.finishHex,
                title = item.name,
                subtitle = "${item.category} · ${item.model}",
                priceLabel = QuoteCalculator.formatPkr(item.unitPrice),
                qty = qty,
                onToggle = { onSetSanitaryQty(item.id, if (qty > 0) 0 else 1) },
                onQtyChange = { onSetSanitaryQty(item.id, it) }
            )
        }

        // Doors Add-ons
        item {
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.DoorFront, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                Text("Door Add-Ons", style = MaterialTheme.typography.headlineSmall)
            }
        }
        items(doors, key = { "calc_door_${it.id}" }) { item ->
            val qty = draft.doorQuantities[item.id] ?: 0
            AddonStepperRow(
                swatchHex = item.finishHex,
                title = item.name,
                subtitle = "${item.material} · ${item.sizeLabel}",
                priceLabel = QuoteCalculator.formatPkr(item.unitPrice),
                qty = qty,
                onToggle = { onSetDoorQty(item.id, if (qty > 0) 0 else 1) },
                onQtyChange = { onSetDoorQty(item.id, it) }
            )
        }

        // Bottom Grand Total Preview Strip
        item {
            ShowroomCard(borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "ESTIMATED GRAND TOTAL",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = QuoteCalculator.formatPkr(snapshot.grandTotal),
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Button(onClick = onGoToQuote) {
                        Text("Build Quote")
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun CalcKpiTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    sub: String? = null
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.08f)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.72f)
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSecondary
            )
            if (!sub.isNullOrBlank()) {
                Text(
                    text = sub,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
                )
            }
        }
    }
}

@Composable
private fun AddonStepperRow(
    swatchHex: String,
    title: String,
    subtitle: String,
    priceLabel: String,
    qty: Int,
    onToggle: () -> Unit,
    onQtyChange: (Int) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (qty > 0) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            if (qty > 0) 1.5.dp else 1.dp,
            if (qty > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = qty > 0,
                onCheckedChange = { onToggle() }
            )
            SwatchCircle(hexColor = swatchHex, size = 34.dp)
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = priceLabel,
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                    color = MaterialTheme.colorScheme.primary
                )
            }
            if (qty > 0) {
                QuantityStepper(
                    value = qty,
                    minValue = 0,
                    onDecrement = { onQtyChange(qty - 1) },
                    onIncrement = { onQtyChange(qty + 1) }
                )
            }
        }
    }
}
