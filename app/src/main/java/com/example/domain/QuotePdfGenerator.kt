package com.example.domain

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.data.AddOnLineItem
import java.io.File
import java.io.FileOutputStream

object QuotePdfGenerator {
    fun generateAndSharePdf(
        context: Context,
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
    ): Result<File> = runCatching {
        val pdfDocument = PdfDocument()
        val pageWidth = 595 // A4 points
        val pageHeight = 842
        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas

        val margin = 40f
        val rightEdge = pageWidth - margin
        var y = 48f

        val inkDark = Color.rgb(31, 33, 37)
        val inkMuted = Color.rgb(86, 90, 98)
        val brass = Color.rgb(166, 120, 51)
        val hairline = Color.rgb(218, 209, 194)
        val warmBg = Color.rgb(244, 241, 235)

        // Header banner
        val bannerPaint = Paint().apply { color = inkDark }
        canvas.drawRect(0f, 0f, pageWidth.toFloat(), 112f, bannerPaint)

        val brassBarPaint = Paint().apply { color = brass }
        canvas.drawRect(0f, 112f, pageWidth.toFloat(), 116f, brassBarPaint)

        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 26f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        canvas.drawText("CASA TILES", margin, 54f, brandPaint)

        val subBrandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(220, 212, 198)
            textSize = 10.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        canvas.drawText("Plot 14, Sector F-10 Markaz, Islamabad, Pakistan", margin, 76f, subBrandPaint)
        canvas.drawText("+92 51 843 2910  |  Tiles · Sanitary Ware · Architectural Doors", margin, 93f, subBrandPaint)

        val quoteTagPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = brass
            textSize = 11f
            textAlign = Paint.Align.RIGHT
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText("QUOTATION", rightEdge, 50f, quoteTagPaint)

        val refPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 12f
            textAlign = Paint.Align.RIGHT
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        canvas.drawText(referenceNo, rightEdge, 70f, refPaint)

        val datePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(220, 212, 198)
            textSize = 10.5f
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText(QuoteCalculator.formatDate(dateMillis), rightEdge, 88f, datePaint)

        y = 148f

        // Customer info card
        val cardPaint = Paint().apply { color = warmBg }
        canvas.drawRect(margin, y - 16f, rightEdge, y + 54f, cardPaint)

        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkMuted
            textSize = 9.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkDark
            textSize = 11.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }

        canvas.drawText("PREPARED FOR", margin + 14f, y, labelPaint)
        canvas.drawText(customerName.ifBlank { "Walk-In Customer" }, margin + 14f, y + 18f, valuePaint)
        canvas.drawText(customerPhone.ifBlank { "Phone: N/A" }, margin + 14f, y + 36f, valuePaint)

        canvas.drawText("PROJECT DETAILS", pageWidth / 2f + 10f, y, labelPaint)
        canvas.drawText(projectLocation.ifBlank { "Islamabad" }, pageWidth / 2f + 10f, y + 18f, valuePaint)
        canvas.drawText("Room Type: $roomTypeLabel", pageWidth / 2f + 10f, y + 36f, valuePaint)

        y += 84f

        // Table Header
        val linePaint = Paint().apply {
            color = hairline
            strokeWidth = 1f
        }
        val tableHeaderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkMuted
            textSize = 9.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val rightHeaderPaint = Paint(tableHeaderPaint).apply { textAlign = Paint.Align.RIGHT }

        canvas.drawText("ITEM & SPECIFICATION", margin, y, tableHeaderPaint)
        canvas.drawText("QTY", 365f, y, rightHeaderPaint)
        canvas.drawText("RATE", 445f, y, rightHeaderPaint)
        canvas.drawText("AMOUNT", rightEdge, y, rightHeaderPaint)
        y += 8f
        canvas.drawLine(margin, y, rightEdge, y, linePaint)
        y += 22f

        val rowTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkDark
            textSize = 11.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val rowSubPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkMuted
            textSize = 9.5f
        }
        val rowNumPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkDark
            textSize = 10.5f
            textAlign = Paint.Align.RIGHT
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
        }

        // Tile Row
        canvas.drawText(tileName, margin, y, rowTitlePaint)
        canvas.drawText("${QuoteCalculator.formatNumber(calc.totalAreaWithWastageSqFt)} sq.ft", 365f, y, rowNumPaint)
        canvas.drawText(QuoteCalculator.formatPkr(tilePricePerSqFt), 445f, y, rowNumPaint)
        canvas.drawText(QuoteCalculator.formatPkr(calc.tileSubtotalPkr), rightEdge, y, rowNumPaint)
        y += 15f
        canvas.drawText(
            "$tileSize · Net ${QuoteCalculator.formatNumber(calc.netAreaSqFt)} sq.ft + ${calc.wastagePercent}% wastage · ${calc.exactTilesNeeded} tiles (${calc.boxesNeeded} boxes)",
            margin, y, rowSubPaint
        )
        y += 14f
        canvas.drawLine(margin, y, rightEdge, y, linePaint)
        y += 20f

        // Add-on rows
        addOns.forEach { item ->
            if (y > 700f) return@forEach
            canvas.drawText(item.name, margin, y, rowTitlePaint)
            canvas.drawText("${item.quantity}", 365f, y, rowNumPaint)
            canvas.drawText(QuoteCalculator.formatPkr(item.unitPrice), 445f, y, rowNumPaint)
            canvas.drawText(QuoteCalculator.formatPkr(item.lineTotal), rightEdge, y, rowNumPaint)
            y += 15f
            canvas.drawText("${item.category} · ${item.spec}", margin, y, rowSubPaint)
            y += 14f
            canvas.drawLine(margin, y, rightEdge, y, linePaint)
            y += 20f
        }

        // Charges
        y += 10f
        fun drawChargeRow(label: String, value: String, highlight: Boolean = false) {
            val lPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (highlight) inkDark else inkMuted
                textSize = if (highlight) 12.5f else 11f
                typeface = Typeface.create(Typeface.SANS_SERIF, if (highlight) Typeface.BOLD else Typeface.NORMAL)
            }
            val vPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (highlight) brass else inkDark
                textSize = if (highlight) 14f else 11f
                textAlign = Paint.Align.RIGHT
                typeface = Typeface.create(Typeface.MONOSPACE, if (highlight) Typeface.BOLD else Typeface.NORMAL)
            }
            canvas.drawText(label, 330f, y, lPaint)
            canvas.drawText(value, rightEdge, y, vPaint)
            y += if (highlight) 26f else 19f
        }

        if (deliveryCharges > 0) drawChargeRow("Delivery Charges", QuoteCalculator.formatPkr(deliveryCharges))
        if (fittingCharges > 0) drawChargeRow("Fitting / Installation", QuoteCalculator.formatPkr(fittingCharges))
        if (discountAmount > 0) drawChargeRow("Discount", "-${QuoteCalculator.formatPkr(discountAmount)}")

        y += 6f
        val totalBoxPaint = Paint().apply { color = warmBg }
        canvas.drawRect(310f, y - 18f, rightEdge, y + 18f, totalBoxPaint)
        drawChargeRow("GRAND TOTAL", QuoteCalculator.formatPkr(grandTotal), highlight = true)

        // Footer
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkMuted
            textSize = 9.5f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawLine(margin, 775f, rightEdge, 775f, linePaint)
        canvas.drawText(
            "Quotation valid for 7 days from issue date · Subject to showroom stock availability.",
            pageWidth / 2f,
            795f,
            footerPaint
        )
        canvas.drawText(
            "Thank you for choosing Casa Tiles, Islamabad.",
            pageWidth / 2f,
            812f,
            footerPaint
        )

        pdfDocument.finishPage(page)

        val quotesDir = File(context.cacheDir, "quotes").apply { mkdirs() }
        val safeRef = referenceNo.replace(Regex("[^A-Za-z0-9_-]"), "_")
        val file = File(quotesDir, "$safeRef.pdf")
        FileOutputStream(file).use { out ->
            pdfDocument.writeTo(out)
        }
        pdfDocument.close()

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Casa Tiles Quote $referenceNo")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Print or Save Quote PDF"))
        file
    }
}
