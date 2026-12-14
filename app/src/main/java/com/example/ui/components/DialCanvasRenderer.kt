package com.example.ui.components

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.model.DialCalendarConfig
import com.example.model.DialSlot
import com.example.ui.theme.DayClockPalette
import com.example.ui.theme.NightClockPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Shared pure-Android Canvas renderer for the classic analog dial, supporting Day/Night color
 * schemes, configurable Day/Date/Month watch aperture windows, and 3D metallic center cap.
 *
 * Used by both Jetpack Compose [AnalogClockFace] and the resizable Home-Screen AppWidget.
 */
object DialCanvasRenderer {

  fun loadNumeralTypeface(context: Context): Typeface {
    return ResourcesCompat.getFont(context, R.font.inter) ?: Typeface.SANS_SERIF
  }

  fun drawDial(
    canvas: Canvas,
    width: Float,
    height: Float,
    hour12: Int,
    minute: Int,
    second: Int,
    isDaytime: Boolean,
    showSecondsHand: Boolean,
    dayOfWeekShort: String,
    dayOfMonth: Int,
    monthShort: String,
    calendarConfig: DialCalendarConfig,
    numeralTypeface: Typeface,
    oledDimmed: Boolean = false,
  ) {
    val diameter = min(width, height)
    if (diameter <= 2f) return
    val radius = diameter / 2f
    val cx = width / 2f
    val cy = height / 2f

    val dialCenterColor = (if (isDaytime) DayClockPalette.dialCenter else NightClockPalette.dialCenter).toArgb()
    val dialEdgeColor = (if (isDaytime) DayClockPalette.dialEdge else NightClockPalette.dialEdge).toArgb()
    val dialBorderColor = (if (isDaytime) DayClockPalette.dialBorder else NightClockPalette.dialBorder).toArgb()
    val hourTickColor = (if (isDaytime) DayClockPalette.hourTick else NightClockPalette.hourTick).toArgb()
    val minuteTickColor = (if (isDaytime) DayClockPalette.minuteTick else NightClockPalette.minuteTick).toArgb()
    val numeralColor = (if (isDaytime) DayClockPalette.numerals else NightClockPalette.numerals).toArgb()
    val hourHandColor = (if (isDaytime) DayClockPalette.hourHand else NightClockPalette.hourHand).toArgb()
    val minuteHandColor = (if (isDaytime) DayClockPalette.minuteHand else NightClockPalette.minuteHand).toArgb()
    val secondHandColor = (if (isDaytime) DayClockPalette.secondHand else NightClockPalette.secondHand).toArgb()

    val pinHighlight = (if (isDaytime) DayClockPalette.pinHighlight else NightClockPalette.pinHighlight).toArgb()
    val pinMid = (if (isDaytime) DayClockPalette.pinMid else NightClockPalette.pinMid).toArgb()
    val pinShadow = (if (isDaytime) DayClockPalette.pinShadow else NightClockPalette.pinShadow).toArgb()
    val pinOutline = (if (isDaytime) DayClockPalette.pinOutline else NightClockPalette.pinOutline).toArgb()

    val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    // 1. Dial background with subtle radial depth
    paint.style = Paint.Style.FILL
    paint.shader =
      RadialGradient(
        cx,
        cy,
        radius,
        intArrayOf(dialCenterColor, dialEdgeColor),
        floatArrayOf(0f, 1f),
        Shader.TileMode.CLAMP,
      )
    canvas.drawCircle(cx, cy, radius, paint)
    paint.shader = null

    // Outer hairline ring
    paint.style = Paint.Style.STROKE
    paint.color = dialBorderColor
    paint.strokeWidth = (radius * 0.014f).coerceAtLeast(1f)
    canvas.drawCircle(cx, cy, radius - (radius * 0.008f), paint)

    // 2. 60 Perimeter Tick Marks (12 bold hour ticks + 48 fine minute ticks)
    val outerTickR = radius * 0.945f
    paint.style = Paint.Style.STROKE
    paint.strokeCap = Paint.Cap.BUTT
    for (tick in 0 until 60) {
      val angleRad = (tick * 6.0 - 90.0) * (PI / 180.0)
      val cosA = cos(angleRad).toFloat()
      val sinA = sin(angleRad).toFloat()

      val isHourMark = tick % 5 == 0
      val innerTickR = if (isHourMark) radius * 0.855f else radius * 0.880f
      paint.strokeWidth =
        if (isHourMark) (radius * 0.032f).coerceAtLeast(1.8f) else (radius * 0.011f).coerceAtLeast(0.9f)
      paint.color = if (isHourMark) hourTickColor else minuteTickColor

      canvas.drawLine(
        cx + innerTickR * cosA,
        cy + innerTickR * sinA,
        cx + outerTickR * cosA,
        cy + outerTickR * sinA,
        paint,
      )
    }

    // 3. Upright Arabic Numerals 1..12
    val numeralRadius = radius * 0.715f
    paint.style = Paint.Style.FILL
    paint.color = numeralColor
    paint.textAlign = Paint.Align.CENTER
    paint.typeface = numeralTypeface
    paint.textSize = radius * 0.21f
    val fm = paint.fontMetrics
    val baselineOffset = -(fm.ascent + fm.descent) / 2f

    for (hour in 1..12) {
      val angleRad = (hour * 30.0 - 90.0) * (PI / 180.0)
      val x = cx + numeralRadius * cos(angleRad).toFloat()
      val y = cy + numeralRadius * sin(angleRad).toFloat() + baselineOffset
      canvas.drawText(hour.toString(), x, y, paint)
    }

    // 4. Classic Watch Calendar Apertures (Day / Date / Month) placed underneath hands
    if (radius >= 38f) {
      drawCalendarWindows(
        canvas = canvas,
        cx = cx,
        cy = cy,
        radius = radius,
        isDaytime = isDaytime,
        dayOfWeekShort = dayOfWeekShort,
        dayOfMonth = dayOfMonth,
        monthShort = monthShort,
        config = calendarConfig,
        typeface = numeralTypeface,
      )
    }

    // 5. Hour, Minute, and Second Hands
    val secondFraction = if (showSecondsHand) second / 60f else 0f
    val minuteExact = minute + secondFraction
    val hourExact = (hour12 % 12) + minuteExact / 60f

    val hourAngleRad = (hourExact * 30.0 - 90.0) * (PI / 180.0)
    val minuteAngleRad = (minuteExact * 6.0 - 90.0) * (PI / 180.0)
    val secondAngleRad = (second * 6.0 - 90.0) * (PI / 180.0)

    paint.style = Paint.Style.STROKE
    paint.strokeCap = Paint.Cap.ROUND

    // Hour hand
    val hourCos = cos(hourAngleRad).toFloat()
    val hourSin = sin(hourAngleRad).toFloat()
    paint.color = hourHandColor
    paint.strokeWidth = (radius * 0.036f).coerceAtLeast(2.2f)
    canvas.drawLine(
      cx - radius * 0.04f * hourCos,
      cy - radius * 0.04f * hourSin,
      cx + radius * 0.52f * hourCos,
      cy + radius * 0.52f * hourSin,
      paint,
    )

    // Minute hand
    val minCos = cos(minuteAngleRad).toFloat()
    val minSin = sin(minuteAngleRad).toFloat()
    paint.color = minuteHandColor
    paint.strokeWidth = (radius * 0.026f).coerceAtLeast(1.6f)
    canvas.drawLine(
      cx - radius * 0.05f * minCos,
      cy - radius * 0.05f * minSin,
      cx + radius * 0.80f * minCos,
      cy + radius * 0.80f * minSin,
      paint,
    )

    // Second hand
    if (showSecondsHand) {
      val secCos = cos(secondAngleRad).toFloat()
      val secSin = sin(secondAngleRad).toFloat()
      paint.color = secondHandColor
      paint.strokeWidth = (radius * 0.011f).coerceAtLeast(1.0f)
      canvas.drawLine(
        cx - radius * 0.16f * secCos,
        cy - radius * 0.16f * secSin,
        cx + radius * 0.78f * secCos,
        cy + radius * 0.78f * secSin,
        paint,
      )
    }

    // 6. 3D Metallic Center Pin Cap
    val pinRadius = (radius * 0.048f).coerceAtLeast(3.0f)
    paint.style = Paint.Style.FILL
    paint.shader =
      RadialGradient(
        cx - pinRadius * 0.3f,
        cy - pinRadius * 0.3f,
        pinRadius * 1.4f,
        intArrayOf(pinHighlight, pinMid, pinShadow),
        floatArrayOf(0f, 0.55f, 1f),
        Shader.TileMode.CLAMP,
      )
    canvas.drawCircle(cx, cy, pinRadius, paint)
    paint.shader = null

    paint.style = Paint.Style.STROKE
    paint.color = pinOutline
    paint.alpha = 190
    paint.strokeWidth = (radius * 0.008f).coerceAtLeast(0.8f)
    canvas.drawCircle(cx, cy, pinRadius, paint)

    // Optional soft OLED desk dim overlay on dial (set color before alpha, or atomic ARGB)
    if (oledDimmed) {
      paint.style = Paint.Style.FILL
      paint.color = android.graphics.Color.argb(90, 0, 0, 0)
      canvas.drawCircle(cx, cy, radius, paint)
    }
  }

  private fun drawCalendarWindows(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    radius: Float,
    isDaytime: Boolean,
    dayOfWeekShort: String,
    dayOfMonth: Int,
    monthShort: String,
    config: DialCalendarConfig,
    typeface: Typeface,
  ) {
    val slotItems = LinkedHashMap<DialSlot, MutableList<String>>()
    if (config.showDay) {
      slotItems.getOrPut(config.daySlot) { mutableListOf() }.add(dayOfWeekShort)
    }
    if (config.showMonth) {
      slotItems.getOrPut(config.monthSlot) { mutableListOf() }.add(monthShort)
    }
    if (config.showDate) {
      slotItems.getOrPut(config.dateSlot) { mutableListOf() }.add(dayOfMonth.toString())
    }
    if (slotItems.isEmpty()) return

    val windowFill = if (isDaytime) 0xFFF1F5F9.toInt() else 0xFF19243B.toInt()
    val windowBorder = if (isDaytime) 0xFFCBD5E1.toInt() else 0xFF334155.toInt()
    val windowText = (if (isDaytime) DayClockPalette.numerals else NightClockPalette.numerals).toArgb()

    val boxPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    val textPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = windowText
        textAlign = Paint.Align.CENTER
        this.typeface = Typeface.create(typeface, Typeface.BOLD)
      }

    val corner = radius * 0.032f
    val borderW = (radius * 0.010f).coerceAtLeast(1f)

    slotItems.forEach { (slot, items) ->
      val isSideSlot = slot == DialSlot.LEFT || slot == DialSlot.RIGHT
      val itemCount = items.size

      val fontSize =
        when {
          isSideSlot && itemCount >= 3 -> radius * 0.072f
          isSideSlot && itemCount == 2 -> radius * 0.082f
          else -> radius * 0.095f
        }
      textPaint.textSize = fontSize
      val fm = textPaint.fontMetrics
      val textCenterOffset = -(fm.ascent + fm.descent) / 2f

      val cellH = fontSize * 1.48f
      val cellWidths =
        items.map { label ->
          val measured = textPaint.measureText(label)
          val minW = if (label.length <= 2) radius * 0.145f else radius * 0.195f
          (measured + radius * 0.065f).coerceAtLeast(minW)
        }
      val totalW = cellWidths.sum()

      val slotCenterX =
        when (slot) {
          DialSlot.LEFT -> cx - (if (itemCount >= 2) radius * 0.345f else radius * 0.355f)
          DialSlot.RIGHT -> cx + (if (itemCount >= 2) radius * 0.345f else radius * 0.355f)
          DialSlot.TOP, DialSlot.BOTTOM -> cx
        }
      val slotCenterY =
        when (slot) {
          DialSlot.TOP -> cy - radius * 0.335f
          DialSlot.BOTTOM -> cy + radius * 0.345f
          DialSlot.LEFT, DialSlot.RIGHT -> cy
        }

      val left = slotCenterX - totalW / 2f
      val top = slotCenterY - cellH / 2f
      val rect = RectF(left, top, left + totalW, top + cellH)

      // Recessed watch window background
      boxPaint.style = Paint.Style.FILL
      boxPaint.color = windowFill
      canvas.drawRoundRect(rect, corner, corner, boxPaint)

      // Crisp inner bezel frame
      boxPaint.style = Paint.Style.STROKE
      boxPaint.color = windowBorder
      boxPaint.strokeWidth = borderW
      canvas.drawRoundRect(rect, corner, corner, boxPaint)

      // Draw items and divider lines inside the aperture
      var cursorX = left
      items.forEachIndexed { idx, label ->
        val cw = cellWidths[idx]
        if (idx > 0) {
          canvas.drawLine(cursorX, top + borderW, cursorX, top + cellH - borderW, boxPaint)
        }
        canvas.drawText(label, cursorX + cw / 2f, slotCenterY + textCenterOffset, textPaint)
        cursorX += cw
      }
    }
  }
}
