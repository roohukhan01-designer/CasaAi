package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.SavedQuote
import com.example.domain.QuoteCalculator
import com.example.domain.QuotePdfGenerator
import com.example.ui.ComputedQuoteSnapshot
import com.example.ui.QuoteDraftState
import com.example.ui.components.SectionHeader
import com.example.ui.components.ShowroomCard
import com.example.ui.theme.MonoFontFamily

@Composable
fun QuoteScreen(
    draft: QuoteDraftState,
    snapshot: ComputedQuoteSnapshot,
    savedQuotes: List<SavedQuote>,
    onCustomerNameChange: (String) -> Unit,
    onCustomerPhoneChange: (String) -> Unit,
    onLocationChange: (String) -> Unit,
    onDeliveryChange: (String) -> Unit,
    onFittingChange: (String) -> Unit,
    onDiscountChange: (String) -> Unit,
    onSaveQuote: () -> Unit,
    onResetNewQuote: () -> Unit,
    onOpenSavedQuote: (SavedQuote) -> Unit,
    onDuplicateSavedQuote: (SavedQuote) -> Unit,
    onDeleteSavedQuote: (SavedQuote) -> Unit,
    onMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val calc = snapshot.calculation
    val tile = snapshot.selectedTile

    fun buildWhatsAppText(): String = QuoteCalculator.formatWhatsAppSummary(
        referenceNo = draft.referenceNo,
        dateMillis = draft.dateMillis,
        customerName = draft.customerName,
        customerPhone = draft.customerPhone,
        projectLocation = draft.projectLocation,
        roomTypeLabel = draft.roomType.label,
        tileName = tile?.name ?: "Selected Tile",
        tileSize = tile?.dimensionLabel ?: "-",
        tilePricePerSqFt = tile?.pricePerSqFt ?: 0L,
        calc = calc,
        addOns = snapshot.addOns,
        deliveryCharges = snapshot.deliveryCharges,
        fittingCharges = snapshot.fittingCharges,
        discountAmount = snapshot.discountAmount,
        grandTotal = snapshot.grandTotal
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("quote_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Branded Invoice Preview Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    // Dark Showroom Branding Header
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.secondary)
                            .padding(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_app_icon_casa),
                                    contentDescription = stringResource(R.string.cd_brand_logo),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                )
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "CASA TILES",
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = MaterialTheme.colorScheme.onSecondary
                                    )
                                    Text(
                                        text = stringResource(R.string.brand_location),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    )
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "QUOTATION",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primaryContainer
                                )
                                Text(
                                    text = draft.referenceNo,
                                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                                    color = MaterialTheme.colorScheme.onSecondary
                                )
                                Text(
                                    text = QuoteCalculator.formatDate(draft.dateMillis),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.72f)
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "${stringResource(R.string.brand_address)}  ·  +92 51 843 2910",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.72f)
                        )
                    }
                    // Brass Accent Bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .background(MaterialTheme.colorScheme.primary)
                    )

                    // Itemized Body
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("ITEM / SPECIFICATION", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("AMOUNT (PKR)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(Modifier.height(8.dp))
                        HorizontalDivider()
                        Spacer(Modifier.height(10.dp))

                        // Tile Line Item
                        InvoiceRow(
                            title = tile?.name ?: "No Tile Selected",
                            subtitle = "${tile?.dimensionLabel ?: "-"} · ${QuoteCalculator.formatNumber(calc.netAreaSqFt)} sq.ft net + ${calc.wastagePercent}% (${calc.exactTilesNeeded} pcs / ${calc.boxesNeeded} boxes)",
                            amount = QuoteCalculator.formatPkr(calc.tileSubtotalPkr)
                        )

                        // Add-on Line Items
                        snapshot.addOns.forEach { addOn ->
                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant)
                            InvoiceRow(
                                title = "${addOn.name} × ${addOn.quantity}",
                                subtitle = "${addOn.category} · ${addOn.spec} @ ${QuoteCalculator.formatPkr(addOn.unitPrice)}",
                                amount = QuoteCalculator.formatPkr(addOn.lineTotal)
                            )
                        }

                        if (snapshot.deliveryCharges > 0 || snapshot.fittingCharges > 0 || snapshot.discountAmount > 0) {
                            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                            if (snapshot.deliveryCharges > 0) {
                                AdjustmentRow("Delivery Charges", QuoteCalculator.formatPkr(snapshot.deliveryCharges))
                            }
                            if (snapshot.fittingCharges > 0) {
                                AdjustmentRow("Fitting / Installation", QuoteCalculator.formatPkr(snapshot.fittingCharges))
                            }
                            if (snapshot.discountAmount > 0) {
                                AdjustmentRow("Discount", "-${QuoteCalculator.formatPkr(snapshot.discountAmount)}", isDiscount = true)
                            }
                        }

                        Spacer(Modifier.height(12.dp))
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "GRAND TOTAL",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = "Inclusive of selected items",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.72f)
                                    )
                                }
                                Text(
                                    text = QuoteCalculator.formatPkr(snapshot.grandTotal),
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontFamily = MonoFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Actions Card
        item {
            ShowroomCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onSaveQuote,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("save_quote_button")
                    ) {
                        Icon(Icons.Rounded.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Save Quote")
                    }
                    OutlinedButton(
                        onClick = {
                            QuotePdfGenerator.generateAndSharePdf(
                                context = context,
                                referenceNo = draft.referenceNo,
                                dateMillis = draft.dateMillis,
                                customerName = draft.customerName,
                                customerPhone = draft.customerPhone,
                                projectLocation = draft.projectLocation,
                                roomTypeLabel = draft.roomType.label,
                                tileName = tile?.name ?: "Selected Tile",
                                tileSize = tile?.dimensionLabel ?: "-",
                                tilePricePerSqFt = tile?.pricePerSqFt ?: 0L,
                                calc = calc,
                                addOns = snapshot.addOns,
                                deliveryCharges = snapshot.deliveryCharges,
                                fittingCharges = snapshot.fittingCharges,
                                discountAmount = snapshot.discountAmount,
                                grandTotal = snapshot.grandTotal
                            ).onFailure { err ->
                                onMessage(err.localizedMessage ?: "Failed to create PDF.")
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("print_pdf_button")
                    ) {
                        Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Save / PDF")
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            val text = buildWhatsAppText()
                            copyToClipboard(context, "Casa Tiles Quote", text)
                            onMessage("Quote summary copied for WhatsApp.")
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary
                        ),
                        modifier = Modifier
                            .weight(1.3f)
                            .testTag("copy_whatsapp_button")
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Copy for WhatsApp", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = {
                            val text = buildWhatsAppText()
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, text)
                                putExtra(Intent.EXTRA_SUBJECT, "Casa Tiles Quote ${draft.referenceNo}")
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "Share Quote"))
                        },
                        modifier = Modifier
                            .weight(0.8f)
                            .testTag("share_quote_button")
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Share")
                    }
                }
            }
        }

        // Customer Details & Optional Charges
        item {
            ShowroomCard {
                SectionHeader(
                    eyebrow = "CLIENT & ADJUSTMENTS",
                    title = "Quote Details",
                    trailing = {
                        TextButton(onClick = onResetNewQuote) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(stringResource(R.string.action_new_quote))
                        }
                    }
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = draft.customerName,
                    onValueChange = onCustomerNameChange,
                    label = { Text("Customer Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("input_customer_name")
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = draft.customerPhone,
                        onValueChange = onCustomerPhoneChange,
                        label = { Text("Phone (WhatsApp)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("input_customer_phone")
                    )
                    OutlinedTextField(
                        value = draft.projectLocation,
                        onValueChange = onLocationChange,
                        label = { Text("Project Location") },
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("input_project_location")
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = draft.deliveryChargesInput,
                        onValueChange = onDeliveryChange,
                        label = { Text("Delivery") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = draft.fittingChargesInput,
                        onValueChange = onFittingChange,
                        label = { Text("Fitting") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = draft.discountInput,
                        onValueChange = onDiscountChange,
                        label = { Text("Discount") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Saved Quotes Section
        item {
            SectionHeader(
                eyebrow = "DEVICE ARCHIVE",
                title = "Saved Quotes (${savedQuotes.size})"
            )
        }

        if (savedQuotes.isEmpty()) {
            item {
                ShowroomCard {
                    Text(
                        text = "No saved quotes yet. Tap \"Save Quote\" above to keep a copy here.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
                    )
                }
            }
        } else {
            items(savedQuotes, key = { "sq_${it.id}" }) { quote ->
                SavedQuoteCard(
                    quote = quote,
                    onOpen = { onOpenSavedQuote(quote) },
                    onDuplicate = { onDuplicateSavedQuote(quote) },
                    onCopyWhatsApp = {
                        copyToClipboard(
                            context,
                            quote.referenceNo,
                            QuoteCalculator.formatSavedQuoteForWhatsApp(quote)
                        )
                        onMessage("Copied ${quote.referenceNo} for WhatsApp.")
                    },
                    onDelete = { onDeleteSavedQuote(quote) }
                )
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun InvoiceRow(
    title: String,
    subtitle: String,
    amount: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = amount,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.SemiBold
            ),
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun AdjustmentRow(
    label: String,
    value: String,
    isDiscount: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = MonoFontFamily),
            color = if (isDiscount) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun SavedQuoteCard(
    quote: SavedQuote,
    onOpen: () -> Unit,
    onDuplicate: () -> Unit,
    onCopyWhatsApp: () -> Unit,
    onDelete: () -> Unit
) {
    ShowroomCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = quote.referenceNo,
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = quote.customerName,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${quote.projectLocation} · ${quote.roomType} · ${QuoteCalculator.formatDate(quote.createdAtMillis)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = QuoteCalculator.formatPkr(quote.grandTotal),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.secondary
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = "${quote.selectedTileName} · ${QuoteCalculator.formatNumber(quote.totalAreaWithWastageSqFt)} sq.ft (${quote.boxesNeeded} boxes)",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = onOpen) {
                    Icon(Icons.Rounded.FolderOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Open")
                }
                TextButton(onClick = onDuplicate) {
                    Text("Duplicate")
                }
            }
            Row {
                IconButton(onClick = onCopyWhatsApp) {
                    Icon(
                        Icons.Rounded.ContentCopy,
                        contentDescription = "Copy quote for WhatsApp",
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Rounded.DeleteOutline,
                        contentDescription = stringResource(R.string.cd_delete_item),
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

private fun copyToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
}
