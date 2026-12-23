package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.ViewQuilt
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.ViewQuilt
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.ui.components.ManageCatalogSheet
import com.example.ui.screens.CalculatorScreen
import com.example.ui.screens.QuoteScreen
import com.example.ui.screens.VisualizerScreen

enum class CasaTab(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    VISUALIZER(R.string.nav_visualizer, Icons.Rounded.ViewQuilt, Icons.Outlined.ViewQuilt, "nav_visualizer"),
    CALCULATOR(R.string.nav_calculator, Icons.Rounded.Calculate, Icons.Outlined.Calculate, "nav_calculator"),
    QUOTE(R.string.nav_quote, Icons.Rounded.ReceiptLong, Icons.Outlined.ReceiptLong, "nav_quote")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CasaTilesApp(viewModel: CasaTilesViewModel = viewModel()) {
    val tiles by viewModel.tiles.collectAsStateWithLifecycle()
    val sanitaryItems by viewModel.sanitaryItems.collectAsStateWithLifecycle()
    val doors by viewModel.doors.collectAsStateWithLifecycle()
    val savedQuotes by viewModel.savedQuotes.collectAsStateWithLifecycle()
    val draft by viewModel.draft.collectAsStateWithLifecycle()
    val snapshot by viewModel.computedSnapshot.collectAsStateWithLifecycle()
    val previewImageState by viewModel.previewImageState.collectAsStateWithLifecycle()
    val stylingSummaryState by viewModel.stylingSummaryState.collectAsStateWithLifecycle()
    val showCatalogManager by viewModel.showCatalogManager.collectAsStateWithLifecycle()
    val userMessage by viewModel.userMessage.collectAsStateWithLifecycle()

    var currentTab by rememberSaveable { mutableStateOf(CasaTab.VISUALIZER) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(userMessage) {
        val msg = userMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessage()
        }
    }

    // Back gesture from secondary tabs returns to Visualizer
    BackHandler(enabled = currentTab != CasaTab.VISUALIZER) {
        currentTab = CasaTab.VISUALIZER
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                CenterAlignedTopAppBar(
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(id = R.drawable.img_app_icon_casa),
                                contentDescription = stringResource(R.string.cd_brand_logo),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(horizontalAlignment = Alignment.Start) {
                                Text(
                                    text = stringResource(R.string.app_name),
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Text(
                                    text = stringResource(R.string.brand_location),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { viewModel.setShowCatalogManager(true) },
                            modifier = Modifier.testTag("top_bar_manage_catalog")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = stringResource(R.string.cd_manage_catalog)
                            )
                        }
                    }
                )
            },
            bottomBar = {
                if (!useNavigationRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        CasaTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes), maxLines = 1) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .imePadding()
            ) {
                if (useNavigationRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        CasaTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes), maxLines = 1) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 840.dp)
                    ) {
                        when (currentTab) {
                            CasaTab.VISUALIZER -> VisualizerScreen(
                                draft = draft,
                                tiles = tiles,
                                sanitaryItems = sanitaryItems,
                                doors = doors,
                                selectedTile = snapshot.selectedTile,
                                previewImageState = previewImageState,
                                stylingSummaryState = stylingSummaryState,
                                onSelectRoomType = { viewModel.selectRoomType(it) },
                                onPhotoUploaded = { viewModel.onPhotoUploaded(it) },
                                onSelectTile = { viewModel.selectTile(it) },
                                onToggleSanitary = { viewModel.toggleSanitaryItem(it) },
                                onToggleDoor = { viewModel.toggleDoorItem(it) },
                                onGeneratePreview = { viewModel.generateRoomPreview() },
                                onGenerateSummary = { viewModel.generateStylingSummary() },
                                onDismissPreviewError = { viewModel.dismissPreviewError() },
                                onOpenCatalogManager = { viewModel.setShowCatalogManager(true) },
                                onGoToCalculator = { currentTab = CasaTab.CALCULATOR }
                            )

                            CasaTab.CALCULATOR -> CalculatorScreen(
                                draft = draft,
                                snapshot = snapshot,
                                tiles = tiles,
                                sanitaryItems = sanitaryItems,
                                doors = doors,
                                onLengthChange = viewModel::updateLength,
                                onWidthChange = viewModel::updateWidth,
                                onWallHeightChange = viewModel::updateWallHeight,
                                onIncludeWallChange = viewModel::updateIncludeWallTiles,
                                onOpeningsChange = viewModel::updateOpenings,
                                onWastagePreset = viewModel::setWastagePreset,
                                onEnableCustomWastage = viewModel::enableCustomWastage,
                                onCustomWastageChange = viewModel::updateCustomWastage,
                                onTilesPerBoxChange = viewModel::updateTilesPerBox,
                                onSelectTile = viewModel::selectTile,
                                onSetSanitaryQty = viewModel::setSanitaryQuantity,
                                onSetDoorQty = viewModel::setDoorQuantity,
                                onGoToQuote = { currentTab = CasaTab.QUOTE }
                            )

                            CasaTab.QUOTE -> QuoteScreen(
                                draft = draft,
                                snapshot = snapshot,
                                savedQuotes = savedQuotes,
                                onCustomerNameChange = viewModel::updateCustomerName,
                                onCustomerPhoneChange = viewModel::updateCustomerPhone,
                                onLocationChange = viewModel::updateProjectLocation,
                                onDeliveryChange = viewModel::updateDeliveryCharges,
                                onFittingChange = viewModel::updateFittingCharges,
                                onDiscountChange = viewModel::updateDiscount,
                                onSaveQuote = viewModel::saveCurrentQuote,
                                onResetNewQuote = viewModel::resetNewQuote,
                                onOpenSavedQuote = { viewModel.loadSavedQuoteIntoDraft(it, asDuplicate = false) },
                                onDuplicateSavedQuote = { viewModel.loadSavedQuoteIntoDraft(it, asDuplicate = true) },
                                onDeleteSavedQuote = viewModel::deleteSavedQuote,
                                onMessage = viewModel::postMessage
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCatalogManager) {
        ManageCatalogSheet(
            tiles = tiles,
            sanitaryItems = sanitaryItems,
            doors = doors,
            onSaveTile = viewModel::saveTile,
            onDeleteTile = viewModel::deleteTile,
            onSaveSanitary = viewModel::saveSanitary,
            onDeleteSanitary = viewModel::deleteSanitary,
            onSaveDoor = viewModel::saveDoor,
            onDeleteDoor = viewModel::deleteDoor,
            onDismiss = { viewModel.setShowCatalogManager(false) }
        )
    }
}
