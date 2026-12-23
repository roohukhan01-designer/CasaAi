package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.TipsAndUpdates
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ai.RoomStylingSummary
import com.example.data.CatalogCategory
import com.example.data.DoorItem
import com.example.data.RoomType
import com.example.data.SanitaryItem
import com.example.data.TileItem
import com.example.domain.QuoteCalculator
import com.example.ui.PreviewImageUiState
import com.example.ui.QuoteDraftState
import com.example.ui.StylingSummaryUiState
import com.example.ui.components.BeforeAfterRoomSlider
import com.example.ui.components.SectionHeader
import com.example.ui.components.SelectablePill
import com.example.ui.components.ShowroomCard
import com.example.ui.components.SmallBrassBadge
import com.example.ui.components.SwatchCircle
import com.example.ui.theme.MonoFontFamily

@Composable
fun VisualizerScreen(
    draft: QuoteDraftState,
    tiles: List<TileItem>,
    sanitaryItems: List<SanitaryItem>,
    doors: List<DoorItem>,
    selectedTile: TileItem?,
    previewImageState: PreviewImageUiState,
    stylingSummaryState: StylingSummaryUiState,
    onSelectRoomType: (RoomType) -> Unit,
    onPhotoUploaded: (android.net.Uri?) -> Unit,
    onSelectTile: (TileItem) -> Unit,
    onToggleSanitary: (Long) -> Unit,
    onToggleDoor: (Long) -> Unit,
    onGeneratePreview: () -> Unit,
    onGenerateSummary: () -> Unit,
    onDismissPreviewError: () -> Unit,
    onOpenCatalogManager: () -> Unit,
    onGoToCalculator: () -> Unit
) {
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        onPhotoUploaded(uri)
    }

    var catalogTab by remember { mutableIntStateOf(0) }
    var beforeAfterSplit by remember { mutableFloatStateOf(0.5f) }

    val previewBitmap = (previewImageState as? PreviewImageUiState.Success)?.bitmap

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("visualizer_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Room Preview Hero Card
        item {
            ShowroomCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ROOM STUDIO",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Visualize Your Space",
                            style = MaterialTheme.typography.headlineMedium
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("upload_room_photo_button")
                    ) {
                        Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Upload", style = MaterialTheme.typography.labelLarge)
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Interactive Room Canvas with Before/After Slider
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(4f / 3f)
                ) {
                    BeforeAfterRoomSlider(
                        sampleDrawableRes = draft.sampleDrawableRes,
                        uploadedPhotoUri = draft.uploadedPhotoUri,
                        generatedPreview = previewBitmap,
                        sliderPosition = beforeAfterSplit,
                        onSliderChange = { beforeAfterSplit = it },
                        modifier = Modifier.fillMaxSize()
                    )

                    if (previewImageState is PreviewImageUiState.Loading) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(18.dp))
                                .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.72f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(24.dp)
                            ) {
                                CircularProgressIndicator(color = Color.White, strokeWidth = 3.dp)
                                Spacer(Modifier.height(12.dp))
                                Text(
                                    text = "Rendering AI Room Preview…",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White
                                )
                                Text(
                                    text = "Applying ${selectedTile?.name ?: "selected finish"} (up to 60s)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.82f)
                                )
                            }
                        }
                    }
                }

                // Scrubber toggle slider when AI Preview is ready
                AnimatedVisibility(visible = previewBitmap != null) {
                    Column(modifier = Modifier.padding(top = 8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Before (Original)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("Drag to compare", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            Text("After (Preview)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Slider(
                            value = beforeAfterSplit,
                            onValueChange = { beforeAfterSplit = it },
                            valueRange = 0.05f..0.95f,
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.secondary
                            ),
                            modifier = Modifier.testTag("before_after_scrubber")
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Room type / Built-in Sample Room selector
                Text(
                    text = "Sample Rooms & Room Type",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RoomType.entries.forEach { room ->
                        val isSelected = draft.roomType == room && draft.uploadedPhotoUri == null
                        val thumbRes = when (room) {
                            RoomType.BATHROOM -> R.drawable.img_room_bathroom
                            RoomType.KITCHEN -> R.drawable.img_room_kitchen
                            RoomType.LIVING_ROOM -> R.drawable.img_room_living
                        }
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSelectRoomType(room) }
                                .testTag("sample_room_${room.name.lowercase()}"),
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            border = BorderStroke(
                                if (isSelected) 1.5.dp else 1.dp,
                                if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(end = 10.dp, start = 5.dp, top = 5.dp, bottom = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Image(
                                    painter = painterResource(id = thumbRes),
                                    contentDescription = "${room.label} sample room",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(RoundedCornerShape(7.dp))
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = room.label,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = MaterialTheme.typography.labelLarge.fontFamily
                                    ),
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Selected look snapshot
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SwatchCircle(hexColor = selectedTile?.swatchHex ?: "#D8CBB8", size = 32.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = selectedTile?.name ?: "Select a tile below",
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val sanCount = draft.sanitaryQuantities.values.count { it > 0 }
                            val doorCount = draft.doorQuantities.values.count { it > 0 }
                            Text(
                                text = "${selectedTile?.finish ?: "-"} · $sanCount sanitary · $doorCount door(s)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(onClick = onGoToCalculator) {
                            Text("Calculate →")
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                // AI Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onGeneratePreview,
                        enabled = previewImageState !is PreviewImageUiState.Loading,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary
                        ),
                        modifier = Modifier
                            .weight(1.25f)
                            .testTag("generate_ai_preview_button")
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (previewImageState is PreviewImageUiState.Loading) "Rendering…" else "AI Preview",
                            maxLines = 1
                        )
                    }
                    OutlinedButton(
                        onClick = onGenerateSummary,
                        enabled = stylingSummaryState !is StylingSummaryUiState.Loading,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("generate_styling_summary_button")
                    ) {
                        Icon(Icons.Rounded.TipsAndUpdates, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Style Note",
                            maxLines = 1
                        )
                    }
                }

                // Compact, transparent error feedback banner for image preview
                if (previewImageState is PreviewImageUiState.Error) {
                    var showTechnicalDetails by remember(previewImageState.technicalDetails) { mutableStateOf(false) }
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("preview_error_banner")
                    ) {
                        Column(modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp)) {
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(
                                    imageVector = Icons.Rounded.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Image Preview Unavailable",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = previewImageState.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                }
                                IconButton(onClick = onDismissPreviewError) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Dismiss error",
                                        tint = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            if (!previewImageState.technicalDetails.isNullOrBlank()) {
                                TextButton(
                                    onClick = { showTechnicalDetails = !showTechnicalDetails },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = if (showTechnicalDetails) "Hide details" else "View technical details",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                                AnimatedVisibility(visible = showTechnicalDetails) {
                                    Text(
                                        text = previewImageState.technicalDetails,
                                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
                                        color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.85f),
                                        modifier = Modifier.padding(start = 8.dp, end = 12.dp, bottom = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // AI Styling Summary Card
        if (stylingSummaryState !is StylingSummaryUiState.Idle) {
            item {
                StylingSummaryCard(state = stylingSummaryState)
            }
        }

        // Curated Catalog Section
        item {
            SectionHeader(
                eyebrow = "CURATED COLLECTION",
                title = "Showroom Catalog",
                trailing = {
                    TextButton(
                        onClick = onOpenCatalogManager,
                        modifier = Modifier.testTag("inline_manage_catalog_button")
                    ) {
                        Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Edit Prices")
                    }
                }
            )
            Spacer(Modifier.height(8.dp))
            SecondaryTabRow(
                selectedTabIndex = catalogTab,
                containerColor = MaterialTheme.colorScheme.background
            ) {
                CatalogCategory.entries.forEachIndexed { idx, cat ->
                    Tab(
                        selected = catalogTab == idx,
                        onClick = { catalogTab = idx },
                        modifier = Modifier.testTag("catalog_tab_${cat.name.lowercase()}"),
                        text = {
                            Text(
                                text = cat.label,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    )
                }
            }
        }

        when (catalogTab) {
            0 -> items(tiles, key = { "vis_tile_${it.id}" }) { tile ->
                val isSelected = selectedTile?.id == tile.id
                TileCatalogCard(
                    tile = tile,
                    selected = isSelected,
                    onClick = { onSelectTile(tile) }
                )
            }
            1 -> items(sanitaryItems, key = { "vis_san_${it.id}" }) { item ->
                val qty = draft.sanitaryQuantities[item.id] ?: 0
                AddonCatalogCard(
                    swatchHex = item.finishHex,
                    title = item.name,
                    badge = item.category,
                    spec = item.model,
                    priceLabel = QuoteCalculator.formatPkr(item.unitPrice),
                    selected = qty > 0,
                    qty = qty,
                    onClick = { onToggleSanitary(item.id) }
                )
            }
            else -> items(doors, key = { "vis_door_${it.id}" }) { item ->
                val qty = draft.doorQuantities[item.id] ?: 0
                AddonCatalogCard(
                    swatchHex = item.finishHex,
                    title = item.name,
                    badge = item.material,
                    spec = "Size: ${item.sizeLabel}",
                    priceLabel = QuoteCalculator.formatPkr(item.unitPrice),
                    selected = qty > 0,
                    qty = qty,
                    onClick = { onToggleDoor(item.id) }
                )
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun StylingSummaryCard(state: StylingSummaryUiState) {
    ShowroomCard(borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.EditNote,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = "CONSULTANT STYLING SUMMARY",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = when (state) {
                        is StylingSummaryUiState.Success -> state.summary.headline
                        is StylingSummaryUiState.Loading -> "Preparing showroom recommendation…"
                        is StylingSummaryUiState.Error -> "Could not load summary"
                        StylingSummaryUiState.Idle -> ""
                    },
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        when (state) {
            is StylingSummaryUiState.Loading -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(10.dp))
                    Text("Analyzing room lighting, palette, and finishes…", style = MaterialTheme.typography.bodySmall)
                }
            }
            is StylingSummaryUiState.Success -> {
                SummaryBody(state.summary)
            }
            is StylingSummaryUiState.Error -> {
                Text(
                    text = state.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
            StylingSummaryUiState.Idle -> Unit
        }
    }
}

@Composable
private fun SummaryBody(summary: RoomStylingSummary) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (summary.tilePlacement.isNotBlank()) {
            SummaryLine("Tile Placement", summary.tilePlacement)
        }
        if (summary.fixtureAndDoorHarmony.isNotBlank()) {
            SummaryLine("Fixtures & Doors", summary.fixtureAndDoorHarmony)
        }
        if (summary.lightingAndGroutTip.isNotBlank()) {
            SummaryLine("Grout & Lighting", summary.lightingAndGroutTip)
        }
        if (summary.designerNote.isNotBlank()) {
            HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
            Text(
                text = summary.designerNote,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SummaryLine(label: String, text: String) {
    Column {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun TileCatalogCard(
    tile: TileItem,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("tile_card_${tile.id}"),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            if (selected) 1.5.dp else 1.dp,
            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SwatchCircle(hexColor = tile.swatchHex, size = 48.dp)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = tile.name,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    SmallBrassBadge(tile.application)
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${tile.finish} · ${tile.dimensionLabel} (${tile.dimensionFeetLabel})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "${QuoteCalculator.formatPkr(tile.pricePerSqFt)} / sq.ft",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${tile.tilesPerBox} tiles/box",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Selected tile",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
private fun AddonCatalogCard(
    swatchHex: String,
    title: String,
    badge: String,
    spec: String,
    priceLabel: String,
    selected: Boolean,
    qty: Int,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            if (selected) 1.5.dp else 1.dp,
            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SwatchCircle(hexColor = swatchHex, size = 44.dp)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    SmallBrassBadge(badge)
                }
                Text(
                    text = spec,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = priceLabel,
                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily),
                    color = MaterialTheme.colorScheme.primary
                )
            }
            if (selected) {
                SelectablePill(
                    label = "Added ($qty)",
                    selected = true,
                    onClick = onClick
                )
            } else {
                SelectablePill(
                    label = "+ Add",
                    selected = false,
                    onClick = onClick
                )
            }
        }
    }
}
