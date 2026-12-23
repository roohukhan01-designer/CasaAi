package com.example.ui.components

import android.graphics.Bitmap
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import kotlin.math.roundToInt

@Composable
fun BeforeAfterRoomSlider(
    @DrawableRes sampleDrawableRes: Int?,
    uploadedPhotoUri: String?,
    generatedPreview: Bitmap?,
    modifier: Modifier = Modifier,
    sliderPosition: Float? = null,
    onSliderChange: ((Float) -> Unit)? = null
) {
    var internalSplit by remember { mutableFloatStateOf(0.5f) }
    val split = sliderPosition ?: internalSplit
    val updateSplit: (Float) -> Unit = { newValue ->
        val clamped = newValue.coerceIn(0.05f, 0.95f)
        if (onSliderChange != null) onSliderChange(clamped) else internalSplit = clamped
    }

    BoxWithConstraints(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .pointerInput(generatedPreview != null) {
                if (generatedPreview != null) {
                    detectHorizontalDragGestures { change, _ ->
                        change.consume()
                        val newFraction = change.position.x / size.width.toFloat().coerceAtLeast(1f)
                        updateSplit(newFraction)
                    }
                }
            }
            .testTag("room_before_after_slider")
    ) {
        val fullWidthPx = with(LocalDensity.current) { maxWidth.toPx() }
        val handleX = (fullWidthPx * split).roundToInt()

        // Base layer: Original Room Photo ("Before")
        if (!uploadedPhotoUri.isNullOrBlank()) {
            AsyncImage(
                model = uploadedPhotoUri,
                contentDescription = stringResource(R.string.cd_room_photo),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else if (sampleDrawableRes != null) {
            Image(
                painter = painterResource(id = sampleDrawableRes),
                contentDescription = stringResource(R.string.cd_room_photo),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Overlay layer: AI Preview ("After") clipped to the right of the divider
        if (generatedPreview != null) {
            Image(
                bitmap = generatedPreview.asImageBitmap(),
                contentDescription = "AI room preview mockup",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .drawWithContent {
                        clipRect(left = size.width * split, top = 0f, right = size.width, bottom = size.height) {
                            this@drawWithContent.drawContent()
                        }
                    }
            )

            // Vertical divider line
            Box(
                modifier = Modifier
                    .offset { IntOffset(handleX - 1, 0) }
                    .width(2.5.dp)
                    .fillMaxHeight()
                    .background(Color.White.copy(alpha = 0.95f))
            )

            // Draggable circular handle
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .offset { IntOffset(handleX - 24.dp.roundToPx(), 0) }
                    .size(48.dp)
                    .clip(CircleShape)
                    .testTag("before_after_handle"),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.92f),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .size(38.dp)
                        .border(2.dp, Color.White, CircleShape)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.CompareArrows,
                            contentDescription = stringResource(R.string.cd_before_after_handle),
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Corner Labels
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.78f),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        text = "BEFORE",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.92f),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        text = "AI PREVIEW",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}
