package com.example.data

import com.example.domain.QuoteCalculator
import kotlinx.coroutines.flow.Flow

class CasaTilesRepository(private val dao: CasaTilesDao) {
    val tiles: Flow<List<TileItem>> = dao.observeTiles()
    val sanitaryItems: Flow<List<SanitaryItem>> = dao.observeSanitaryItems()
    val doors: Flow<List<DoorItem>> = dao.observeDoors()
    val savedQuotes: Flow<List<SavedQuote>> = dao.observeSavedQuotes()

    suspend fun ensureSeeded() {
        if (dao.countTiles() == 0) {
            dao.insertTiles(CasaSeedData.defaultTiles)
        }
        if (dao.countSanitaryItems() == 0) {
            dao.insertSanitaryItems(CasaSeedData.defaultSanitary)
        }
        if (dao.countDoors() == 0) {
            dao.insertDoors(CasaSeedData.defaultDoors)
        }
        if (dao.countQuotes() == 0) {
            val sampleAddOns = listOf(
                AddOnLineItem(
                    category = "Sanitary Ware",
                    itemId = 1,
                    name = "Porta One-Piece Commode",
                    spec = "PR-820 Soft-Close",
                    unitPrice = 42500,
                    quantity = 1
                ),
                AddOnLineItem(
                    category = "Sanitary Ware",
                    itemId = 5,
                    name = "Brushed Brass Rain Shower Set",
                    spec = "CT-SHW-BR2 Thermostatic",
                    unitPrice = 36000,
                    quantity = 1
                ),
                AddOnLineItem(
                    category = "Door",
                    itemId = 3,
                    name = "Moisture-Shield WPC Bath Door",
                    spec = "2.5 × 7 ft",
                    unitPrice = 22500,
                    quantity = 1
                )
            )
            val netArea = 108.0
            val withWastage = netArea * 1.10
            val exactTiles = kotlin.math.ceil(withWastage / 4.0).toInt()
            val boxes = kotlin.math.ceil(exactTiles / 4.0).toInt()
            val tileSubtotal = kotlin.math.round(withWastage * 440).toLong()
            val delivery = 4500L
            val fitting = 0L
            val discount = 0L
            val addOnsTotal = sampleAddOns.sumOf { it.lineTotal }
            dao.insertQuote(
                SavedQuote(
                    referenceNo = "CT-ISB-2026-1001",
                    createdAtMillis = System.currentTimeMillis() - 86_400_000L,
                    customerName = "Tariq Mahmood",
                    customerPhone = "+92 321 550 8821",
                    projectLocation = "Sector F-7/2, Islamabad",
                    roomType = RoomType.BATHROOM.label,
                    roomLengthFt = 12.0,
                    roomWidthFt = 9.0,
                    wallHeightFt = 0.0,
                    includeWallTiles = false,
                    openingsSqFt = 0.0,
                    wastagePercent = 10,
                    tilesPerBoxOverride = 4,
                    selectedTileId = 2,
                    selectedTileName = "Roman Travertine Matte",
                    selectedTileSize = "24 × 24 in",
                    tilePricePerSqFt = 440,
                    netAreaSqFt = netArea,
                    totalAreaWithWastageSqFt = withWastage,
                    exactTilesCount = exactTiles,
                    boxesNeeded = boxes,
                    tileSubtotal = tileSubtotal,
                    addOnsJson = QuoteCalculator.serializeAddOns(sampleAddOns),
                    deliveryCharges = delivery,
                    fittingCharges = fitting,
                    discountAmount = discount,
                    grandTotal = tileSubtotal + addOnsTotal + delivery + fitting - discount
                )
            )
        }
    }

    suspend fun saveTile(item: TileItem): Long =
        if (item.id == 0L) dao.insertTile(item) else { dao.updateTile(item); item.id }

    suspend fun deleteTile(item: TileItem) = dao.deleteTile(item)

    suspend fun saveSanitary(item: SanitaryItem): Long =
        if (item.id == 0L) dao.insertSanitaryItem(item) else { dao.updateSanitaryItem(item); item.id }

    suspend fun deleteSanitary(item: SanitaryItem) = dao.deleteSanitaryItem(item)

    suspend fun saveDoor(item: DoorItem): Long =
        if (item.id == 0L) dao.insertDoor(item) else { dao.updateDoor(item); item.id }

    suspend fun deleteDoor(item: DoorItem) = dao.deleteDoor(item)

    suspend fun saveQuote(quote: SavedQuote): Long = dao.insertQuote(quote)

    suspend fun deleteQuote(quote: SavedQuote) = dao.deleteQuote(quote)
}
