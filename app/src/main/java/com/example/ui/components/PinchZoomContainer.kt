package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ButtonBackground
import com.example.ui.theme.ButtonTextMint
import com.example.ui.theme.CardBorder
import kotlin.math.roundToInt

/**
 * Supports 2-finger pinch-to-zoom (1.0x to 2.2x) without hijacking single-finger vertical/horizontal scrolling.
 * Also displays a compact Zoom Reset chip when zoomed in.
 */
@Composable
fun PinchZoomContainer(
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  var scale by remember { mutableFloatStateOf(1f) }
  var offset by remember { mutableStateOf(Offset.Zero) }

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .pointerInput(Unit) {
          awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false)
            do {
              val event = awaitPointerEvent()
              val pressedCount = event.changes.count { it.pressed }
              if (pressedCount >= 2) {
                val zoomChange = event.calculateZoom()
                val panChange = event.calculatePan()
                val newScale = (scale * zoomChange).coerceIn(1f, 2.2f)
                scale = newScale
                if (newScale > 1.01f) {
                  val maxX = (size.width * (newScale - 1f)) / 2f
                  val maxY = (size.height * (newScale - 1f)) / 2f
                  offset =
                    Offset(
                      x = (offset.x + panChange.x).coerceIn(-maxX, maxX),
                      y = (offset.y + panChange.y).coerceIn(-maxY, maxY),
                    )
                } else {
                  offset = Offset.Zero
                }
                event.changes.forEach { it.consume() }
              }
            } while (event.changes.any { it.pressed })
          }
        },
  ) {
    Box(
      modifier =
        Modifier.fillMaxSize().graphicsLayer {
          scaleX = scale
          scaleY = scale
          translationX = offset.x
          translationY = offset.y
        },
    ) {
      content()
    }

    if (scale > 1.03f) {
      val percent = (scale * 100f).roundToInt()
      Box(
        modifier =
          Modifier
            .align(Alignment.TopEnd)
            .padding(top = 8.dp, end = 12.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(ButtonBackground.copy(alpha = 0.94f))
            .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
            .clickable {
              scale = 1f
              offset = Offset.Zero
            }
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .testTag("reset_zoom_chip"),
      ) {
        Text(
          text = "Zoom $percent% ✕",
          color = ButtonTextMint,
          fontSize = 12.sp,
          fontWeight = FontWeight.SemiBold,
        )
      }
    }
  }
}
