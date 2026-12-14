package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.model.DialCalendarConfig

@Composable
fun AnalogClockFace(
  hour12: Int,
  minute: Int,
  second: Int,
  isDaytime: Boolean,
  showSecondsHand: Boolean,
  clockDescription: String,
  modifier: Modifier = Modifier,
  dayOfWeekShort: String = "MON",
  dayOfMonth: Int = 14,
  monthShort: String = "DEC",
  calendarConfig: DialCalendarConfig = DialCalendarConfig(),
  oledDimmed: Boolean = false,
) {
  val context = LocalContext.current
  val numeralTypeface = remember(context) { DialCanvasRenderer.loadNumeralTypeface(context) }

  Canvas(
    modifier =
      modifier
        .aspectRatio(1f)
        .semantics { contentDescription = clockDescription }
  ) {
    drawIntoCanvas { canvas ->
      DialCanvasRenderer.drawDial(
        canvas = canvas.nativeCanvas,
        width = size.width,
        height = size.height,
        hour12 = hour12,
        minute = minute,
        second = second,
        isDaytime = isDaytime,
        showSecondsHand = showSecondsHand,
        dayOfWeekShort = dayOfWeekShort,
        dayOfMonth = dayOfMonth,
        monthShort = monthShort,
        calendarConfig = calendarConfig,
        numeralTypeface = numeralTypeface,
        oledDimmed = oledDimmed,
      )
    }
  }
}
