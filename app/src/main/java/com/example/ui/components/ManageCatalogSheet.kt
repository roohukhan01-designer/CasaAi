package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CatalogCategory
import com.example.data.DoorItem
import com.example.data.SanitaryItem
import com.example.data.TileItem
import com.example.domain.QuoteCalculator
import com.example.ui.theme.MonoFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageCatalogSheet(
    tiles: List<TileItem>,
    sanitaryItems: List<SanitaryItem>,
    doors: List<DoorItem>,
    onSaveTile: (TileItem) -> Unit,
    onDeleteTile: (TileItem) -> Unit,
    onSaveSanitary: (SanitaryItem) -> Unit,
    onDeleteSanitary: (SanitaryItem) -> Unit,
    onSaveDoor: (DoorItem) -> Unit,
    onDeleteDoor: (DoorItem) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTab by remember { mutableIntStateOf(0) }

    var editingTile by remember { mutableStateOf<TileItem?>(null) }
    var showTileForm by remember { mutableStateOf(false) }

    var editingSanitary by remember { mutableStateOf<SanitaryItem?>(null) }
    var showSanitaryForm by remember { mutableStateOf(false) }

    var editingDoor by remember { mutableStateOf<DoorItem?>(null) }
    var showDoorForm by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "SHOWROOM INVENTORY",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = stringResource(R.string.action_manage_catalog),
                        style = MaterialTheme.typography.headlineSmall
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close catalog manager")
                }
            }

            Spacer(Modifier.height(12.dp))

            SecondaryTabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.background
            ) {
                CatalogCategory.entries.forEachIndexed { idx, cat ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = { Text(cat.label, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Button(
                onClick = {
                    when (selectedTab) {
                        0 -> { editingTile = null; showTileForm = true }
                        1 -> { editingSanitary = null; showSanitaryForm = true }
                        else -> { editingDoor = null; showDoorForm = true }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("catalog_add_item_button")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Add New ${CatalogCategory.entries[selectedTab].label}")
            }

            Spacer(Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(380.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                when (selectedTab) {
                    0 -> items(tiles, key = { "tile_${it.id}" }) { item ->
                        CatalogRowCard(
                            swatchHex = item.swatchHex,
                            title = item.name,
                            subtitle = "${item.application} · ${item.finish} · ${item.dimensionLabel} · ${item.tilesPerBox}/box",
                            price = "${QuoteCalculator.formatPkr(item.pricePerSqFt)}/sq.ft",
                            onEdit = { editingTile = item; showTileForm = true },
                            onDelete = { onDeleteTile(item) }
                        )
                    }
                    1 -> items(sanitaryItems, key = { "san_${it.id}" }) { item ->
                        CatalogRowCard(
                            swatchHex = item.finishHex,
                            title = item.name,
                            subtitle = "${item.category} · ${item.model}",
                            price = QuoteCalculator.formatPkr(item.unitPrice),
                            onEdit = { editingSanitary = item; showSanitaryForm = true },
                            onDelete = { onDeleteSanitary(item) }
                        )
                    }
                    else -> items(doors, key = { "door_${it.id}" }) { item ->
                        CatalogRowCard(
                            swatchHex = item.finishHex,
                            title = item.name,
                            subtitle = "${item.material} · ${item.sizeLabel}",
                            price = QuoteCalculator.formatPkr(item.unitPrice),
                            onEdit = { editingDoor = item; showDoorForm = true },
                            onDelete = { onDeleteDoor(item) }
                        )
                    }
                }
            }
        }
    }

    if (showTileForm) {
        TileEditDialog(
            initial = editingTile,
            onSave = { onSaveTile(it); showTileForm = false },
            onDismiss = { showTileForm = false }
        )
    }
    if (showSanitaryForm) {
        SanitaryEditDialog(
            initial = editingSanitary,
            onSave = { onSaveSanitary(it); showSanitaryForm = false },
            onDismiss = { showSanitaryForm = false }
        )
    }
    if (showDoorForm) {
        DoorEditDialog(
            initial = editingDoor,
            onSave = { onSaveDoor(it); showDoorForm = false },
            onDismiss = { showDoorForm = false }
        )
    }
}

@Composable
private fun CatalogRowCard(
    swatchHex: String,
    title: String,
    subtitle: String,
    price: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SwatchCircle(hexColor = swatchHex, size = 34.dp)
            Spacer(Modifier.width(12.dp))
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
                    text = price,
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                    color = MaterialTheme.colorScheme.primary
                )
            }
            IconButton(onClick = onEdit) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = stringResource(R.string.cd_edit_item),
                    modifier = Modifier.size(20.dp)
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = stringResource(R.string.cd_delete_item),
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun TileEditDialog(
    initial: TileItem?,
    onSave: (TileItem) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(initial?.name.orEmpty()) }
    var application by remember { mutableStateOf(initial?.application ?: "Floor & Wall") }
    var finish by remember { mutableStateOf(initial?.finish ?: "Matte") }
    var widthIn by remember { mutableStateOf(initial?.widthInches?.toString() ?: "24") }
    var heightIn by remember { mutableStateOf(initial?.heightInches?.toString() ?: "24") }
    var price by remember { mutableStateOf(initial?.pricePerSqFt?.toString() ?: "480") }
    var perBox by remember { mutableStateOf(initial?.tilesPerBox?.toString() ?: "4") }
    var swatchHex by remember { mutableStateOf(initial?.swatchHex ?: "#D8CBB8") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Tile" else "Edit Tile") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Tile Name") }, singleLine = true)
                OutlinedTextField(value = application, onValueChange = { application = it }, label = { Text("Application (Floor / Wall)") }, singleLine = true)
                OutlinedTextField(value = finish, onValueChange = { finish = it }, label = { Text("Finish") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = widthIn,
                        onValueChange = { widthIn = it },
                        label = { Text("Width (in)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = heightIn,
                        onValueChange = { heightIn = it },
                        label = { Text("Height (in)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = price,
                        onValueChange = { price = it },
                        label = { Text("PKR / sq.ft") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = perBox,
                        onValueChange = { perBox = it },
                        label = { Text("Tiles / Box") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }
                OutlinedTextField(value = swatchHex, onValueChange = { swatchHex = it }, label = { Text("Swatch Hex (#RRGGBB)") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanName = name.trim().ifBlank { "Custom Tile" }
                    onSave(
                        TileItem(
                            id = initial?.id ?: 0L,
                            name = cleanName,
                            application = application.trim().ifBlank { "Floor & Wall" },
                            finish = finish.trim().ifBlank { "Matte" },
                            widthInches = widthIn.toDoubleOrNull()?.coerceAtLeast(1.0) ?: 24.0,
                            heightInches = heightIn.toDoubleOrNull()?.coerceAtLeast(1.0) ?: 24.0,
                            pricePerSqFt = price.toLongOrNull()?.coerceAtLeast(0L) ?: 0L,
                            tilesPerBox = perBox.toIntOrNull()?.coerceAtLeast(1) ?: 4,
                            swatchHex = swatchHex.trim().ifBlank { "#D8CBB8" },
                            textureNote = initial?.textureNote.orEmpty()
                        )
                    )
                }
            ) { Text(stringResource(R.string.action_save)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        }
    )
}

@Composable
private fun SanitaryEditDialog(
    initial: SanitaryItem?,
    onSave: (SanitaryItem) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(initial?.name.orEmpty()) }
    var category by remember { mutableStateOf(initial?.category ?: "Commode") }
    var model by remember { mutableStateOf(initial?.model.orEmpty()) }
    var price by remember { mutableStateOf(initial?.unitPrice?.toString() ?: "35000") }
    var finishHex by remember { mutableStateOf(initial?.finishHex ?: "#EFECE6") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Sanitary Ware" else "Edit Sanitary Ware") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Item Name") }, singleLine = true)
                OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Type (Commode / Basin / Shower)") }, singleLine = true)
                OutlinedTextField(value = model, onValueChange = { model = it }, label = { Text("Model Code") }, singleLine = true)
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    label = { Text("Unit Price (PKR)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
                OutlinedTextField(value = finishHex, onValueChange = { finishHex = it }, label = { Text("Finish Hex (#RRGGBB)") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        SanitaryItem(
                            id = initial?.id ?: 0L,
                            name = name.trim().ifBlank { "Custom Sanitary Item" },
                            category = category.trim().ifBlank { "Sanitary Ware" },
                            model = model.trim().ifBlank { "CT-STD" },
                            unitPrice = price.toLongOrNull()?.coerceAtLeast(0L) ?: 0L,
                            finishHex = finishHex.trim().ifBlank { "#EFECE6" }
                        )
                    )
                }
            ) { Text(stringResource(R.string.action_save)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        }
    )
}

@Composable
private fun DoorEditDialog(
    initial: DoorItem?,
    onSave: (DoorItem) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(initial?.name.orEmpty()) }
    var material by remember { mutableStateOf(initial?.material ?: "Wooden") }
    var sizeLabel by remember { mutableStateOf(initial?.sizeLabel ?: "3 × 7 ft") }
    var price by remember { mutableStateOf(initial?.unitPrice?.toString() ?: "42000") }
    var finishHex by remember { mutableStateOf(initial?.finishHex ?: "#6E4F37") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Door" else "Edit Door") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Door Name") }, singleLine = true)
                OutlinedTextField(value = material, onValueChange = { material = it }, label = { Text("Material (Wooden / PVC/WPC / Glass)") }, singleLine = true)
                OutlinedTextField(value = sizeLabel, onValueChange = { sizeLabel = it }, label = { Text("Size (e.g. 3 × 7 ft)") }, singleLine = true)
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    label = { Text("Unit Price (PKR)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(value = finishHex, onValueChange = { finishHex = it }, label = { Text("Finish Hex (#RRGGBB)") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        DoorItem(
                            id = initial?.id ?: 0L,
                            name = name.trim().ifBlank { "Custom Door" },
                            material = material.trim().ifBlank { "Wooden" },
                            sizeLabel = sizeLabel.trim().ifBlank { "3 × 7 ft" },
                            unitPrice = price.toLongOrNull()?.coerceAtLeast(0L) ?: 0L,
                            finishHex = finishHex.trim().ifBlank { "#6E4F37" }
                        )
                    )
                }
            ) { Text(stringResource(R.string.action_save)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        }
    )
}
