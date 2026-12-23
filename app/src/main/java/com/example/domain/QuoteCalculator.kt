package com.example.domain

import com.example.data.AddOnLineItem
import com.example.data.SavedQuote
import com.example.data.TileItem
import org.json.JSONArray
import org.json.JSONObject
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.roundToLong

data class TileCalculationResult(
    val floorAreaSqFt: Double,
    val wallGrossAreaSqFt: Double,
    val openingsDeductedSqFt: Double,
    val netAreaSqFt: Double,
    val wastagePercent: Int,
    val totalAreaWithWastageSqFt: Double,
    val areaPerTileSqFt: Double,
    val exactTilesNeeded: Int,
    val tilesPerBox: Int,
    val boxesNeeded: Int,
    val tileSubtotalPkr: Long
)

object QuoteCalculator {
    fun calculate(
        lengthFt: Double,
        widthFt: Double,
        wallHeightFt: Double,
        includeWallTiles: Boolean,
        openingsSqFt: Double,
        wastagePercent: Int,
        tile: TileItem?,
        tilesPerBoxOverride: Int
    ): TileCalculationResult {
        val safeLen = lengthFt.coerceAtLeast(0.0)
        val safeWid = widthFt.coerceAtLeast(0.0)
        val safeHeight = if (includeWallTiles) wallHeightFt.coerceAtLeast(0.0) else 0.0
        val safeOpenings = openingsSqFt.coerceAtLeast(0.0)
        val safeWastage = wastagePercent.coerceIn(0, 50)

        val floorArea = safeLen * safeWid
        val wallArea = if (includeWallTiles && safeHeight > 0.0) {
            2.0 * (safeLen + safeWid) * safeHeight
        } else {
            0.0
        }
        val netArea = (floorArea + wallArea - safeOpenings).coerceAtLeast(0.0)
        val totalWithWastage = netArea * (1.0 + safeWastage / 100.0)

        val areaPerTile = tile?.areaPerTileSqFt ?: 4.0
        val exactTiles = if (totalWithWastage > 0.0) ceil(totalWithWastage / areaPerTile).toInt() else 0
        val effectivePerBox = tilesPerBoxOverride.coerceAtLeast(1)
        val boxesNeeded = if (exactTiles > 0) ceil(exactTiles.toDouble() / effectivePerBox).toInt() else 0

        val billedArea = totalWithWastage
        val pricePerSqFt = tile?.pricePerSqFt ?: 0L
        val subtotal = (billedArea * pricePerSqFt).roundToLong()

        return TileCalculationResult(
            floorAreaSqFt = floorArea,
            wallGrossAreaSqFt = wallArea,
            openingsDeductedSqFt = safeOpenings,
            netAreaSqFt = netArea,
            wastagePercent = safeWastage,
            totalAreaWithWastageSqFt = totalWithWastage,
            areaPerTileSqFt = areaPerTile,
            exactTilesNeeded = exactTiles,
            tilesPerBox = effectivePerBox,
            boxesNeeded = boxesNeeded,
            tileSubtotalPkr = subtotal
        )
    }

    fun formatPkr(amount: Long): String {
        val formatter = NumberFormat.getIntegerInstance(Locale.US)
        return "PKR ${formatter.format(amount)}"
    }

    fun formatNumber(value: Double, decimals: Int = 1): String {
        return "%.${decimals}f".format(Locale.US, value)
    }

    fun formatDate(millis: Long): String {
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.US)
        return sdf.format(Date(millis))
    }

    fun generateReferenceNo(): String {
        val sdf = SimpleDateFormat("yyMMdd", Locale.US)
        val suffix = ((System.currentTimeMillis() / 1000L) % 9000L) + 1000L
        return "CT-ISB-${sdf.format(Date())}-$suffix"
    }

    fun serializeAddOns(items: List<AddOnLineItem>): String {
        val array = JSONArray()
        items.forEach { item ->
            val obj = JSONObject()
                .put("category", item.category)
                .put("itemId", item.itemId)
                .put("name", item.name)
                .put("spec", item.spec)
                .put("unitPrice", item.unitPrice)
                .put("quantity", item.quantity)
            array.put(obj)
        }
        return array.toString()
    }

    fun deserializeAddOns(json: String): List<AddOnLineItem> {
        if (json.isBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(json)
            (0 until array.length()).map { idx ->
                val obj = array.getJSONObject(idx)
                AddOnLineItem(
                    category = obj.optString("category", "Sanitary Ware"),
                    itemId = obj.optLong("itemId", 0L),
                    name = obj.optString("name", ""),
                    spec = obj.optString("spec", ""),
                    unitPrice = obj.optLong("unitPrice", 0L),
                    quantity = obj.optInt("quantity", 1)
                )
            }
        }.getOrDefault(emptyList())
    }

    fun formatWhatsAppSummary(
        referenceNo: String,
        dateMillis: Long,
        customerName: String,
        customerPhone: String,
        projectLocation: String,
        roomTypeLabel: String,
        tileName: String,
        tileSize: String,
        tilePricePerSqFt: Long,
        calc: TileCalculationResult,
        addOns: List<AddOnLineItem>,
        deliveryCharges: Long,
        fittingCharges: Long,
        discountAmount: Long,
        grandTotal: Long
    ): String {
        return buildString {
            appendLine("*CASA TILES — ISLAMABAD*")
            appendLine("Plot 14, Sector F-10 Markaz · +92 51 843 2910")
            appendLine("────────────────────────")
            appendLine("*Quote Ref:* $referenceNo")
            appendLine("*Date:* ${formatDate(dateMillis)}")
            if (customerName.isNotBlank()) appendLine("*Customer:* $customerName")
            if (customerPhone.isNotBlank()) appendLine("*Phone:* $customerPhone")
            if (projectLocation.isNotBlank()) appendLine("*Location:* $projectLocation")
            appendLine("*Room:* $roomTypeLabel")
            appendLine()
            appendLine("*1. TILES*")
            appendLine("• $tileName ($tileSize)")
            appendLine("  Net Area: ${formatNumber(calc.netAreaSqFt)} sq. ft.")
            appendLine("  With ${calc.wastagePercent}% wastage: ${formatNumber(calc.totalAreaWithWastageSqFt)} sq. ft.")
            appendLine("  Qty: ${calc.exactTilesNeeded} tiles (${calc.boxesNeeded} boxes @ ${calc.tilesPerBox}/box)")
            appendLine("  Rate: ${formatPkr(tilePricePerSqFt)}/sq. ft.")
            appendLine("  *Subtotal: ${formatPkr(calc.tileSubtotalPkr)}*")

            val sanitary = addOns.filter { it.category == "Sanitary Ware" }
            if (sanitary.isNotEmpty()) {
                appendLine()
                appendLine("*2. SANITARY WARE*")
                sanitary.forEach {
                    appendLine("• ${it.name} (${it.spec}) × ${it.quantity} — ${formatPkr(it.lineTotal)}")
                }
            }

            val doors = addOns.filter { it.category == "Door" }
            if (doors.isNotEmpty()) {
                appendLine()
                appendLine("*3. DOORS*")
                doors.forEach {
                    appendLine("• ${it.name} (${it.spec}) × ${it.quantity} — ${formatPkr(it.lineTotal)}")
                }
            }

            if (deliveryCharges > 0 || fittingCharges > 0 || discountAmount > 0) {
                appendLine()
                appendLine("*CHARGES & ADJUSTMENTS*")
                if (deliveryCharges > 0) appendLine("• Delivery: ${formatPkr(deliveryCharges)}")
                if (fittingCharges > 0) appendLine("• Fitting / Installation: ${formatPkr(fittingCharges)}")
                if (discountAmount > 0) appendLine("• Discount: -${formatPkr(discountAmount)}")
            }

            appendLine()
            appendLine("────────────────────────")
            appendLine("*GRAND TOTAL: ${formatPkr(grandTotal)}*")
            appendLine("────────────────────────")
            appendLine("_Prices valid for 7 days. Thank you for choosing Casa Tiles._")
        }.trim()
    }

    fun formatSavedQuoteForWhatsApp(quote: SavedQuote): String {
        val addOns = deserializeAddOns(quote.addOnsJson)
        val calc = TileCalculationResult(
            floorAreaSqFt = quote.roomLengthFt * quote.roomWidthFt,
            wallGrossAreaSqFt = if (quote.includeWallTiles) 2 * (quote.roomLengthFt + quote.roomWidthFt) * quote.wallHeightFt else 0.0,
            openingsDeductedSqFt = quote.openingsSqFt,
            netAreaSqFt = quote.netAreaSqFt,
            wastagePercent = quote.wastagePercent,
            totalAreaWithWastageSqFt = quote.totalAreaWithWastageSqFt,
            areaPerTileSqFt = if (quote.exactTilesCount > 0) quote.totalAreaWithWastageSqFt / quote.exactTilesCount else 4.0,
            exactTilesNeeded = quote.exactTilesCount,
            tilesPerBox = quote.tilesPerBoxOverride,
            boxesNeeded = quote.boxesNeeded,
            tileSubtotalPkr = quote.tileSubtotal
        )
        return formatWhatsAppSummary(
            referenceNo = quote.referenceNo,
            dateMillis = quote.createdAtMillis,
            customerName = quote.customerName,
            customerPhone = quote.customerPhone,
            projectLocation = quote.projectLocation,
            roomTypeLabel = quote.roomType,
            tileName = quote.selectedTileName,
            tileSize = quote.selectedTileSize,
            tilePricePerSqFt = quote.tilePricePerSqFt,
            calc = calc,
            addOns = addOns,
            deliveryCharges = quote.deliveryCharges,
            fittingCharges = quote.fittingCharges,
            discountAmount = quote.discountAmount,
            grandTotal = quote.grandTotal
        )
    }
}
