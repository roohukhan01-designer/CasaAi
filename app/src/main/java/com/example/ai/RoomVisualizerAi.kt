package com.example.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import com.example.data.DoorItem
import com.example.data.SanitaryItem
import com.example.data.TileItem
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.ImagePart
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import kotlin.math.max

private const val TAG = "RoomVisualizerAi"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val IMAGE_GEN_TIMEOUT_MS = 60_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class RoomStylingSummary(
    val headline: String,
    val tilePlacement: String,
    val fixtureAndDoorHarmony: String,
    val lightingAndGroutTip: String,
    val designerNote: String
)

class RoomVisualizerAi {
    private val stylingSummarySchema = Schema.obj(
        properties = mapOf(
            "headline" to Schema.string(description = "Short editorial title for the redesigned room look"),
            "tilePlacement" to Schema.string(description = "How the selected tile finish and dimensions should be laid out on floors/walls"),
            "fixtureAndDoorHarmony" to Schema.string(description = "How the selected sanitary ware and door complement the tile palette"),
            "lightingAndGroutTip" to Schema.string(description = "Practical grout color, joint width, and warm/cool lighting recommendation"),
            "designerNote" to Schema.string(description = "Concise showroom styling summary tailored for an Islamabad home")
        )
    )

    private fun summaryConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = stylingSummarySchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primarySummaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = summaryConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackSummaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = summaryConfig(ThinkingLevel.MINIMAL)
        )
    }

    private val imageEditModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-nano-banana-2.1",
            generationConfig = generationConfig {
                responseModalities = listOf(ResponseModality.IMAGE)
            }
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun generateRoomPreviewImage(
        inputBitmap: Bitmap,
        roomTypeLabel: String,
        tile: TileItem?,
        sanitary: List<SanitaryItem>,
        doors: List<DoorItem>
    ): Bitmap {
        val scaledBitmap = scaleDownBitmap(inputBitmap, maxDimension = 1024)
        val prompt = buildString {
            appendLine("Redesign this $roomTypeLabel photograph photorealistically while preserving the exact room geometry, perspective, camera angle, windows, and natural daylight.")
            if (tile != null) {
                appendLine("Replace the tiled surfaces (${tile.application.lowercase()}) with ${tile.name} (${tile.finish}, size ${tile.dimensionLabel}, hex tone ${tile.swatchHex}${if (tile.textureNote.isNotBlank()) ", texture: ${tile.textureNote}" else ""}) with realistic crisp grout lines and reflections matching the lighting.")
            }
            if (sanitary.isNotEmpty()) {
                val sanitaryDesc = sanitary.joinToString("; ") { "${it.name} (${it.category}, ${it.model})" }
                appendLine("Where appropriate in this room, incorporate these sanitary ware finishes: $sanitaryDesc.")
            }
            if (doors.isNotEmpty()) {
                val doorDesc = doors.joinToString("; ") { "${it.name} (${it.material}, ${it.sizeLabel})" }
                appendLine("Style any visible doorway with: $doorDesc.")
            }
            appendLine("Output a crisp, realistic architectural showroom photograph with no text, logos, watermarks, or labels.")
        }

        val response = withTimeout(IMAGE_GEN_TIMEOUT_MS) {
            imageEditModel.generateContent(
                content {
                    image(scaledBitmap)
                    text(prompt)
                }
            )
        }

        val imagePart = response.candidates.firstOrNull()
            ?.content?.parts?.filterIsInstance<ImagePart>()
            ?.firstOrNull()

        return imagePart?.image
            ?: throw IllegalStateException("No preview image was returned by the model.")
    }

    suspend fun generateStylingSummary(
        inputBitmap: Bitmap?,
        roomTypeLabel: String,
        tile: TileItem?,
        sanitary: List<SanitaryItem>,
        doors: List<DoorItem>
    ): RoomStylingSummary {
        val promptText = buildString {
            appendLine("You are the senior interior showroom consultant at Casa Tiles in Islamabad, Pakistan.")
            appendLine("Provide a concise, refined architectural styling recommendation for a $roomTypeLabel.")
            if (tile != null) {
                appendLine("Selected Tile: ${tile.name} — ${tile.application}, ${tile.finish}, ${tile.dimensionLabel}, ${tile.textureNote}, PKR ${tile.pricePerSqFt}/sq. ft.")
            } else {
                appendLine("Selected Tile: None specified yet.")
            }
            if (sanitary.isNotEmpty()) {
                appendLine("Selected Sanitary Ware: ${sanitary.joinToString(", ") { "${it.name} (${it.model})" }}.")
            }
            if (doors.isNotEmpty()) {
                appendLine("Selected Doors: ${doors.joinToString(", ") { "${it.name} (${it.material}, ${it.sizeLabel})" }}.")
            }
            if (inputBitmap != null) {
                appendLine("Reference the attached room photo's existing daylight, layout, and proportions in your advice.")
            }
            appendLine("Keep each field concise (1 to 2 crisp sentences) with practical Islamabad showroom guidance.")
        }

        val inputContent = content {
            if (inputBitmap != null) {
                image(scaleDownBitmap(inputBitmap, maxDimension = 768))
            }
            text(promptText)
        }

        val jsonString = runWithFallback(
            primary = primarySummaryModel,
            fallback = fallbackSummaryModel
        ) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(inputContent).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("Styling summary returned an empty response.")
        }

        val json = JSONObject(jsonString)
        return RoomStylingSummary(
            headline = json.optString("headline", "Refined Showroom Direction"),
            tilePlacement = json.optString("tilePlacement", ""),
            fixtureAndDoorHarmony = json.optString("fixtureAndDoorHarmony", ""),
            lightingAndGroutTip = json.optString("lightingAndGroutTip", ""),
            designerNote = json.optString("designerNote", "")
        )
    }

    suspend fun loadBitmapFromDrawable(context: Context, resId: Int): Bitmap =
        withContext(Dispatchers.IO) {
            BitmapFactory.decodeResource(context.resources, resId)
                ?: throw IllegalStateException("Could not decode sample room image.")
        }

    suspend fun loadBitmapFromUri(context: Context, uri: Uri): Bitmap =
        withContext(Dispatchers.IO) {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream)
            } ?: throw IllegalStateException("Could not read the selected photo.")
        }

    private fun scaleDownBitmap(bitmap: Bitmap, maxDimension: Int): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        val largest = max(width, height)
        if (largest <= maxDimension) return bitmap
        val ratio = maxDimension.toFloat() / largest.toFloat()
        val newW = (width * ratio).toInt().coerceAtLeast(1)
        val newH = (height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, newW, newH, true)
    }
}
