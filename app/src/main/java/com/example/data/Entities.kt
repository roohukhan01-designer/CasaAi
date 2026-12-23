package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class RoomType(val label: String) {
    BATHROOM("Bathroom"),
    KITCHEN("Kitchen"),
    LIVING_ROOM("Living Room")
}

enum class CatalogCategory(val label: String) {
    TILES("Tiles"),
    SANITARY("Sanitary Ware"),
    DOORS("Doors")
}

@Entity(tableName = "tiles")
data class TileItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val application: String, // "Floor", "Wall", "Floor & Wall"
    val finish: String,
    val widthInches: Double,
    val heightInches: Double,
    val pricePerSqFt: Long, // PKR
    val tilesPerBox: Int,
    val swatchHex: String,
    val textureNote: String = ""
) {
    val areaPerTileSqFt: Double
        get() = ((widthInches * heightInches) / 144.0).coerceAtLeast(0.05)

    val dimensionLabel: String
        get() {
            val w = if (widthInches % 1.0 == 0.0) widthInches.toInt().toString() else "%.1f".format(widthInches)
            val h = if (heightInches % 1.0 == 0.0) heightInches.toInt().toString() else "%.1f".format(heightInches)
            return "$w × $h in"
        }

    val dimensionFeetLabel: String
        get() {
            val wf = widthInches / 12.0
            val hf = heightInches / 12.0
            return "${"%.2f".format(wf).trimEnd('0').trimEnd('.')} × ${"%.2f".format(hf).trimEnd('0').trimEnd('.')} ft"
        }
}

@Entity(tableName = "sanitary_items")
data class SanitaryItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String, // "Commode", "Vanity / Basin", "Shower Set", "Faucet"
    val model: String,
    val unitPrice: Long, // PKR
    val finishHex: String = "#EAE6DF"
)

@Entity(tableName = "doors")
data class DoorItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val material: String, // "Wooden", "PVC/WPC", "Glass"
    val sizeLabel: String, // e.g., "3 × 7 ft"
    val unitPrice: Long, // PKR
    val finishHex: String = "#6E4F37"
)

@Entity(tableName = "saved_quotes")
data class SavedQuote(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val referenceNo: String,
    val createdAtMillis: Long,
    val customerName: String,
    val customerPhone: String,
    val projectLocation: String,
    val roomType: String,
    val roomLengthFt: Double,
    val roomWidthFt: Double,
    val wallHeightFt: Double,
    val includeWallTiles: Boolean,
    val openingsSqFt: Double,
    val wastagePercent: Int,
    val tilesPerBoxOverride: Int,
    val selectedTileId: Long?,
    val selectedTileName: String,
    val selectedTileSize: String,
    val tilePricePerSqFt: Long,
    val netAreaSqFt: Double,
    val totalAreaWithWastageSqFt: Double,
    val exactTilesCount: Int,
    val boxesNeeded: Int,
    val tileSubtotal: Long,
    val addOnsJson: String, // JSON array of AddOnLineItem
    val deliveryCharges: Long,
    val fittingCharges: Long,
    val discountAmount: Long,
    val grandTotal: Long
)

data class AddOnLineItem(
    val category: String, // "Sanitary Ware" or "Door"
    val itemId: Long,
    val name: String,
    val spec: String,
    val unitPrice: Long,
    val quantity: Int
) {
    val lineTotal: Long get() = unitPrice * quantity
}
