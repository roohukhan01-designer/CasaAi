package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.annotation.DrawableRes
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.ai.RoomStylingSummary
import com.example.ai.RoomVisualizerAi
import com.example.data.AddOnLineItem
import com.example.data.CasaTilesDatabase
import com.example.data.CasaTilesRepository
import com.example.data.DoorItem
import com.example.data.RoomType
import com.example.data.SanitaryItem
import com.example.data.SavedQuote
import com.example.data.TileItem
import com.example.domain.QuoteCalculator
import com.example.domain.TileCalculationResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "CasaTilesVM"

sealed interface PreviewImageUiState {
    data object Idle : PreviewImageUiState
    data object Loading : PreviewImageUiState
    data class Success(val bitmap: Bitmap) : PreviewImageUiState
    data class Error(
        val message: String,
        val technicalDetails: String? = null
    ) : PreviewImageUiState
}

sealed interface StylingSummaryUiState {
    data object Idle : StylingSummaryUiState
    data object Loading : StylingSummaryUiState
    data class Success(val summary: RoomStylingSummary) : StylingSummaryUiState
    data class Error(val message: String) : StylingSummaryUiState
}

data class QuoteDraftState(
    val referenceNo: String = QuoteCalculator.generateReferenceNo(),
    val dateMillis: Long = System.currentTimeMillis(),
    val roomType: RoomType = RoomType.BATHROOM,
    val uploadedPhotoUri: String? = null,
    val selectedTileId: Long? = null,
    val sanitaryQuantities: Map<Long, Int> = emptyMap(),
    val doorQuantities: Map<Long, Int> = emptyMap(),
    val lengthInput: String = "12",
    val widthInput: String = "10",
    val wallHeightInput: String = "8",
    val includeWallTiles: Boolean = false,
    val openingsInput: String = "21",
    val wastagePercent: Int = 10,
    val customWastageInput: String = "12",
    val useCustomWastage: Boolean = false,
    val tilesPerBoxOverride: Int = 4,
    val customerName: String = "",
    val customerPhone: String = "",
    val projectLocation: String = "Islamabad",
    val deliveryChargesInput: String = "4500",
    val fittingChargesInput: String = "0",
    val discountInput: String = "0"
) {
    @get:DrawableRes
    val sampleDrawableRes: Int
        get() = when (roomType) {
            RoomType.BATHROOM -> R.drawable.img_room_bathroom
            RoomType.KITCHEN -> R.drawable.img_room_kitchen
            RoomType.LIVING_ROOM -> R.drawable.img_room_living
        }
}

data class ComputedQuoteSnapshot(
    val selectedTile: TileItem?,
    val calculation: TileCalculationResult,
    val addOns: List<AddOnLineItem>,
    val deliveryCharges: Long,
    val fittingCharges: Long,
    val discountAmount: Long,
    val addOnsTotal: Long,
    val grandTotal: Long
)

class CasaTilesViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = CasaTilesDatabase.getInstance(application).casaTilesDao()
    private val repository = CasaTilesRepository(dao)
    private val ai = RoomVisualizerAi()

    val tiles: StateFlow<List<TileItem>> = repository.tiles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val sanitaryItems: StateFlow<List<SanitaryItem>> = repository.sanitaryItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val doors: StateFlow<List<DoorItem>> = repository.doors
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedQuotes: StateFlow<List<SavedQuote>> = repository.savedQuotes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _draft = MutableStateFlow(QuoteDraftState())
    val draft: StateFlow<QuoteDraftState> = _draft.asStateFlow()

    private val _previewImageState = MutableStateFlow<PreviewImageUiState>(PreviewImageUiState.Idle)
    val previewImageState: StateFlow<PreviewImageUiState> = _previewImageState.asStateFlow()

    private val _stylingSummaryState = MutableStateFlow<StylingSummaryUiState>(StylingSummaryUiState.Idle)
    val stylingSummaryState: StateFlow<StylingSummaryUiState> = _stylingSummaryState.asStateFlow()

    private val _showCatalogManager = MutableStateFlow(false)
    val showCatalogManager: StateFlow<Boolean> = _showCatalogManager.asStateFlow()

    private val _userMessage = MutableStateFlow<String?>(null)
    val userMessage: StateFlow<String?> = _userMessage.asStateFlow()

    val computedSnapshot: StateFlow<ComputedQuoteSnapshot> = combine(
        _draft,
        tiles,
        sanitaryItems,
        doors
    ) { draft, tileList, sanitaryList, doorList ->
        val tile = tileList.find { it.id == draft.selectedTileId } ?: tileList.firstOrNull()
        val effectiveWastage = if (draft.useCustomWastage) {
            draft.customWastageInput.toIntOrNull()?.coerceIn(0, 50) ?: 10
        } else {
            draft.wastagePercent
        }
        val calc = QuoteCalculator.calculate(
            lengthFt = draft.lengthInput.toDoubleOrNull() ?: 0.0,
            widthFt = draft.widthInput.toDoubleOrNull() ?: 0.0,
            wallHeightFt = draft.wallHeightInput.toDoubleOrNull() ?: 0.0,
            includeWallTiles = draft.includeWallTiles,
            openingsSqFt = draft.openingsInput.toDoubleOrNull() ?: 0.0,
            wastagePercent = effectiveWastage,
            tile = tile,
            tilesPerBoxOverride = draft.tilesPerBoxOverride.coerceAtLeast(1)
        )
        val sanitaryAddOns = sanitaryList.mapNotNull { item ->
            val qty = draft.sanitaryQuantities[item.id] ?: 0
            if (qty > 0) {
                AddOnLineItem(
                    category = "Sanitary Ware",
                    itemId = item.id,
                    name = item.name,
                    spec = item.model,
                    unitPrice = item.unitPrice,
                    quantity = qty
                )
            } else null
        }
        val doorAddOns = doorList.mapNotNull { item ->
            val qty = draft.doorQuantities[item.id] ?: 0
            if (qty > 0) {
                AddOnLineItem(
                    category = "Door",
                    itemId = item.id,
                    name = item.name,
                    spec = "${item.material} · ${item.sizeLabel}",
                    unitPrice = item.unitPrice,
                    quantity = qty
                )
            } else null
        }
        val addOns = sanitaryAddOns + doorAddOns
        val addOnsTotal = addOns.sumOf { it.lineTotal }
        val delivery = draft.deliveryChargesInput.toLongOrNull()?.coerceAtLeast(0L) ?: 0L
        val fitting = draft.fittingChargesInput.toLongOrNull()?.coerceAtLeast(0L) ?: 0L
        val discount = draft.discountInput.toLongOrNull()?.coerceAtLeast(0L) ?: 0L
        val grandTotal = (calc.tileSubtotalPkr + addOnsTotal + delivery + fitting - discount).coerceAtLeast(0L)

        ComputedQuoteSnapshot(
            selectedTile = tile,
            calculation = calc,
            addOns = addOns,
            deliveryCharges = delivery,
            fittingCharges = fitting,
            discountAmount = discount,
            addOnsTotal = addOnsTotal,
            grandTotal = grandTotal
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ComputedQuoteSnapshot(
            selectedTile = null,
            calculation = QuoteCalculator.calculate(12.0, 10.0, 8.0, false, 21.0, 10, null, 4),
            addOns = emptyList(),
            deliveryCharges = 4500L,
            fittingCharges = 0L,
            discountAmount = 0L,
            addOnsTotal = 0L,
            grandTotal = 4500L
        )
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
        // Automatically align initial tile selection & box size once tiles load
        viewModelScope.launch {
            tiles.collect { list ->
                if (list.isNotEmpty() && _draft.value.selectedTileId == null) {
                    val first = list.first()
                    _draft.update {
                        it.copy(
                            selectedTileId = first.id,
                            tilesPerBoxOverride = first.tilesPerBox
                        )
                    }
                }
            }
        }
    }

    fun selectRoomType(type: RoomType, clearUploadedPhoto: Boolean = true) {
        _draft.update {
            it.copy(
                roomType = type,
                uploadedPhotoUri = if (clearUploadedPhoto) null else it.uploadedPhotoUri
            )
        }
        _previewImageState.value = PreviewImageUiState.Idle
        _stylingSummaryState.value = StylingSummaryUiState.Idle
    }

    fun onPhotoUploaded(uri: Uri?) {
        if (uri != null) {
            _draft.update { it.copy(uploadedPhotoUri = uri.toString()) }
            _previewImageState.value = PreviewImageUiState.Idle
            _stylingSummaryState.value = StylingSummaryUiState.Idle
        }
    }

    fun selectTile(tile: TileItem) {
        _draft.update {
            it.copy(
                selectedTileId = tile.id,
                tilesPerBoxOverride = tile.tilesPerBox
            )
        }
    }

    fun setSanitaryQuantity(itemId: Long, quantity: Int) {
        _draft.update { current ->
            val updated = current.sanitaryQuantities.toMutableMap()
            val clamped = quantity.coerceIn(0, 99)
            if (clamped == 0) updated.remove(itemId) else updated[itemId] = clamped
            current.copy(sanitaryQuantities = updated)
        }
    }

    fun toggleSanitaryItem(itemId: Long) {
        val current = _draft.value.sanitaryQuantities[itemId] ?: 0
        setSanitaryQuantity(itemId, if (current > 0) 0 else 1)
    }

    fun setDoorQuantity(itemId: Long, quantity: Int) {
        _draft.update { current ->
            val updated = current.doorQuantities.toMutableMap()
            val clamped = quantity.coerceIn(0, 99)
            if (clamped == 0) updated.remove(itemId) else updated[itemId] = clamped
            current.copy(doorQuantities = updated)
        }
    }

    fun toggleDoorItem(itemId: Long) {
        val current = _draft.value.doorQuantities[itemId] ?: 0
        setDoorQuantity(itemId, if (current > 0) 0 else 1)
    }

    fun updateLength(value: String) = _draft.update { it.copy(lengthInput = value) }
    fun updateWidth(value: String) = _draft.update { it.copy(widthInput = value) }
    fun updateWallHeight(value: String) = _draft.update { it.copy(wallHeightInput = value) }
    fun updateIncludeWallTiles(include: Boolean) = _draft.update { it.copy(includeWallTiles = include) }
    fun updateOpenings(value: String) = _draft.update { it.copy(openingsInput = value) }
    fun setWastagePreset(percent: Int) = _draft.update {
        it.copy(wastagePercent = percent, useCustomWastage = false)
    }
    fun enableCustomWastage() = _draft.update { it.copy(useCustomWastage = true) }
    fun updateCustomWastage(value: String) = _draft.update {
        it.copy(customWastageInput = value, useCustomWastage = true)
    }
    fun updateTilesPerBox(value: Int) = _draft.update {
        it.copy(tilesPerBoxOverride = value.coerceIn(1, 100))
    }

    fun updateCustomerName(value: String) = _draft.update { it.copy(customerName = value) }
    fun updateCustomerPhone(value: String) = _draft.update { it.copy(customerPhone = value) }
    fun updateProjectLocation(value: String) = _draft.update { it.copy(projectLocation = value) }
    fun updateDeliveryCharges(value: String) = _draft.update { it.copy(deliveryChargesInput = value) }
    fun updateFittingCharges(value: String) = _draft.update { it.copy(fittingChargesInput = value) }
    fun updateDiscount(value: String) = _draft.update { it.copy(discountInput = value) }

    fun setShowCatalogManager(show: Boolean) {
        _showCatalogManager.value = show
    }

    fun clearMessage() {
        _userMessage.value = null
    }

    fun postMessage(message: String) {
        _userMessage.value = message
    }

    fun dismissPreviewError() {
        if (_previewImageState.value is PreviewImageUiState.Error) {
            _previewImageState.value = PreviewImageUiState.Idle
        }
    }

    // AI Room Preview Image Generation (with transparent error + optional styling summary fallback)
    fun generateRoomPreview() {
        val currentDraft = _draft.value
        val selectedTile = computedSnapshot.value.selectedTile
        val selectedSanitary = sanitaryItems.value.filter { (currentDraft.sanitaryQuantities[it.id] ?: 0) > 0 }
        val selectedDoors = doors.value.filter { (currentDraft.doorQuantities[it.id] ?: 0) > 0 }

        viewModelScope.launch {
            _previewImageState.value = PreviewImageUiState.Loading
            var inputBitmap: Bitmap? = null
            try {
                inputBitmap = loadActiveRoomBitmap(currentDraft)
                val preview = ai.generateRoomPreviewImage(
                    inputBitmap = inputBitmap,
                    roomTypeLabel = currentDraft.roomType.label,
                    tile = selectedTile,
                    sanitary = selectedSanitary,
                    doors = selectedDoors
                )
                _previewImageState.value = PreviewImageUiState.Success(preview)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI preview image timed out", e)
                _previewImageState.value = PreviewImageUiState.Error(
                    message = "Image preview timed out after 60s. Generating a styling summary below instead.",
                    technicalDetails = e.localizedMessage
                )
                if (_stylingSummaryState.value !is StylingSummaryUiState.Loading) {
                    generateStylingSummaryInternal(inputBitmap, currentDraft, selectedTile, selectedSanitary, selectedDoors)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI preview image failed", e)
                val raw = e.localizedMessage.orEmpty()
                val lower = raw.lowercase()
                val friendlyMessage = when {
                    "limit: 0" in lower || "free_tier" in lower || "exceeded your current quota" in lower || "billing" in lower ->
                        "AI image previews (gemini-nano-banana-2.1) require the Firebase Blaze pay-as-you-go plan on this project — the free tier limit is 0. A full AI Styling Summary is shown below instead."
                    else ->
                        raw.ifBlank { "Visual preview is unavailable right now. Showing an AI Styling Summary below instead." }
                }
                _previewImageState.value = PreviewImageUiState.Error(
                    message = friendlyMessage,
                    technicalDetails = raw.takeIf { it.isNotBlank() && it != friendlyMessage }
                )
                // Also run real Gemini multimodal text summary fallback so user gets actionable styling guidance
                if (_stylingSummaryState.value !is StylingSummaryUiState.Loading) {
                    generateStylingSummaryInternal(inputBitmap, currentDraft, selectedTile, selectedSanitary, selectedDoors)
                }
            }
        }
    }

    fun generateStylingSummary() {
        val currentDraft = _draft.value
        val selectedTile = computedSnapshot.value.selectedTile
        val selectedSanitary = sanitaryItems.value.filter { (currentDraft.sanitaryQuantities[it.id] ?: 0) > 0 }
        val selectedDoors = doors.value.filter { (currentDraft.doorQuantities[it.id] ?: 0) > 0 }

        viewModelScope.launch {
            val bitmap = runCatching { loadActiveRoomBitmap(currentDraft) }.getOrNull()
            generateStylingSummaryInternal(bitmap, currentDraft, selectedTile, selectedSanitary, selectedDoors)
        }
    }

    private suspend fun generateStylingSummaryInternal(
        bitmap: Bitmap?,
        currentDraft: QuoteDraftState,
        selectedTile: TileItem?,
        selectedSanitary: List<SanitaryItem>,
        selectedDoors: List<DoorItem>
    ) {
        _stylingSummaryState.value = StylingSummaryUiState.Loading
        try {
            val summary = ai.generateStylingSummary(
                inputBitmap = bitmap,
                roomTypeLabel = currentDraft.roomType.label,
                tile = selectedTile,
                sanitary = selectedSanitary,
                doors = selectedDoors
            )
            _stylingSummaryState.value = StylingSummaryUiState.Success(summary)
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Styling summary timed out", e)
            _stylingSummaryState.value = StylingSummaryUiState.Error("Styling summary timed out. Please try again.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Styling summary failed", e)
            _stylingSummaryState.value = StylingSummaryUiState.Error(
                e.localizedMessage ?: "Could not generate styling summary."
            )
        }
    }

    private suspend fun loadActiveRoomBitmap(draft: QuoteDraftState): Bitmap {
        val context = getApplication<Application>()
        return if (!draft.uploadedPhotoUri.isNullOrBlank()) {
            ai.loadBitmapFromUri(context, Uri.parse(draft.uploadedPhotoUri))
        } else {
            ai.loadBitmapFromDrawable(context, draft.sampleDrawableRes)
        }
    }

    // Catalog CRUD
    fun saveTile(item: TileItem) {
        viewModelScope.launch {
            val id = repository.saveTile(item)
            if (_draft.value.selectedTileId == null) {
                _draft.update { it.copy(selectedTileId = id, tilesPerBoxOverride = item.tilesPerBox) }
            }
            _userMessage.value = "Tile saved to catalog."
        }
    }

    fun deleteTile(item: TileItem) {
        viewModelScope.launch {
            repository.deleteTile(item)
            _userMessage.value = "Removed ${item.name}."
        }
    }

    fun saveSanitary(item: SanitaryItem) {
        viewModelScope.launch {
            repository.saveSanitary(item)
            _userMessage.value = "Sanitary ware item saved."
        }
    }

    fun deleteSanitary(item: SanitaryItem) {
        viewModelScope.launch {
            repository.deleteSanitary(item)
            setSanitaryQuantity(item.id, 0)
            _userMessage.value = "Removed ${item.name}."
        }
    }

    fun saveDoor(item: DoorItem) {
        viewModelScope.launch {
            repository.saveDoor(item)
            _userMessage.value = "Door item saved."
        }
    }

    fun deleteDoor(item: DoorItem) {
        viewModelScope.launch {
            repository.deleteDoor(item)
            setDoorQuantity(item.id, 0)
            _userMessage.value = "Removed ${item.name}."
        }
    }

    // Quote Persistence
    fun saveCurrentQuote() {
        val currentDraft = _draft.value
        val snap = computedSnapshot.value
        val tile = snap.selectedTile
        val calc = snap.calculation
        val refNo = currentDraft.referenceNo.ifBlank { QuoteCalculator.generateReferenceNo() }

        viewModelScope.launch {
            val quote = SavedQuote(
                referenceNo = refNo,
                createdAtMillis = System.currentTimeMillis(),
                customerName = currentDraft.customerName.trim().ifBlank { "Walk-In Customer" },
                customerPhone = currentDraft.customerPhone.trim(),
                projectLocation = currentDraft.projectLocation.trim().ifBlank { "Islamabad" },
                roomType = currentDraft.roomType.label,
                roomLengthFt = currentDraft.lengthInput.toDoubleOrNull() ?: 0.0,
                roomWidthFt = currentDraft.widthInput.toDoubleOrNull() ?: 0.0,
                wallHeightFt = currentDraft.wallHeightInput.toDoubleOrNull() ?: 0.0,
                includeWallTiles = currentDraft.includeWallTiles,
                openingsSqFt = currentDraft.openingsInput.toDoubleOrNull() ?: 0.0,
                wastagePercent = calc.wastagePercent,
                tilesPerBoxOverride = calc.tilesPerBox,
                selectedTileId = tile?.id,
                selectedTileName = tile?.name ?: "No Tile Selected",
                selectedTileSize = tile?.dimensionLabel ?: "-",
                tilePricePerSqFt = tile?.pricePerSqFt ?: 0L,
                netAreaSqFt = calc.netAreaSqFt,
                totalAreaWithWastageSqFt = calc.totalAreaWithWastageSqFt,
                exactTilesCount = calc.exactTilesNeeded,
                boxesNeeded = calc.boxesNeeded,
                tileSubtotal = calc.tileSubtotalPkr,
                addOnsJson = QuoteCalculator.serializeAddOns(snap.addOns),
                deliveryCharges = snap.deliveryCharges,
                fittingCharges = snap.fittingCharges,
                discountAmount = snap.discountAmount,
                grandTotal = snap.grandTotal
            )
            repository.saveQuote(quote)
            _draft.update { it.copy(referenceNo = QuoteCalculator.generateReferenceNo(), dateMillis = System.currentTimeMillis()) }
            _userMessage.value = "Quote $refNo saved."
        }
    }

    fun loadSavedQuoteIntoDraft(quote: SavedQuote, asDuplicate: Boolean) {
        val addOns = QuoteCalculator.deserializeAddOns(quote.addOnsJson)
        val sanitaryMap = addOns.filter { it.category == "Sanitary Ware" }
            .associate { it.itemId to it.quantity }
        val doorMap = addOns.filter { it.category == "Door" }
            .associate { it.itemId to it.quantity }
        val matchedRoom = RoomType.entries.find { it.label == quote.roomType } ?: RoomType.BATHROOM
        val presetMatch = quote.wastagePercent in listOf(0, 10, 15)

        _draft.value = QuoteDraftState(
            referenceNo = if (asDuplicate) QuoteCalculator.generateReferenceNo() else quote.referenceNo,
            dateMillis = if (asDuplicate) System.currentTimeMillis() else quote.createdAtMillis,
            roomType = matchedRoom,
            uploadedPhotoUri = null,
            selectedTileId = quote.selectedTileId ?: tiles.value.firstOrNull()?.id,
            sanitaryQuantities = sanitaryMap,
            doorQuantities = doorMap,
            lengthInput = quote.roomLengthFt.toString().removeSuffix(".0"),
            widthInput = quote.roomWidthFt.toString().removeSuffix(".0"),
            wallHeightInput = quote.wallHeightFt.toString().removeSuffix(".0"),
            includeWallTiles = quote.includeWallTiles,
            openingsInput = quote.openingsSqFt.toString().removeSuffix(".0"),
            wastagePercent = if (presetMatch) quote.wastagePercent else 10,
            customWastageInput = quote.wastagePercent.toString(),
            useCustomWastage = !presetMatch,
            tilesPerBoxOverride = quote.tilesPerBoxOverride.coerceAtLeast(1),
            customerName = if (asDuplicate) "${quote.customerName} (Copy)" else quote.customerName,
            customerPhone = quote.customerPhone,
            projectLocation = quote.projectLocation,
            deliveryChargesInput = quote.deliveryCharges.toString(),
            fittingChargesInput = quote.fittingCharges.toString(),
            discountInput = quote.discountAmount.toString()
        )
        _userMessage.value = if (asDuplicate) "Duplicated into a new draft." else "Loaded ${quote.referenceNo}."
    }

    fun deleteSavedQuote(quote: SavedQuote) {
        viewModelScope.launch {
            repository.deleteQuote(quote)
            _userMessage.value = "Deleted ${quote.referenceNo}."
        }
    }

    fun resetNewQuote() {
        val firstTile = tiles.value.firstOrNull()
        _draft.value = QuoteDraftState(
            selectedTileId = firstTile?.id,
            tilesPerBoxOverride = firstTile?.tilesPerBox ?: 4
        )
        _userMessage.value = "Started a fresh quote."
    }
}
