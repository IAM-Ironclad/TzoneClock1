package com.example.data

import java.util.Calendar
import java.util.TimeZone
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

data class SolarTimes(
  val sunriseMinuteOfDay: Int,
  val sunsetMinuteOfDay: Int,
  val isPolarDay: Boolean = false,
  val isPolarNight: Boolean = false,
) {
  fun isDaylightAt(hour24: Int, minute: Int): Boolean {
    if (isPolarDay) return true
    if (isPolarNight) return false
    val currentMinute = hour24 * 60 + minute
    return if (sunriseMinuteOfDay <= sunsetMinuteOfDay) {
      currentMinute in sunriseMinuteOfDay until sunsetMinuteOfDay
    } else {
      // Edge case where UTC offset wraps midnight
      currentMinute >= sunriseMinuteOfDay || currentMinute < sunsetMinuteOfDay
    }
  }
}

/**
 * Pure offline astronomical sunrise/sunset calculator (NOAA/USNO standard solar equations)
 * using legacy-compatible [Calendar] and [TimeZone] APIs.
 */
object SolarCalculator {

  private const val ZENITH_OFFICIAL = 90.833 // Official sunrise/sunset zenith (degrees)
  private const val DEG_TO_RAD = Math.PI / 180.0
  private const val RAD_TO_DEG = 180.0 / Math.PI

  fun computeSolarTimes(
    latitude: Double,
    longitude: Double,
    nowMillis: Long,
    timeZone: TimeZone,
  ): SolarTimes {
    val cal = Calendar.getInstance(timeZone).apply { timeInMillis = nowMillis }
    val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)
    val localOffsetHours = timeZone.getOffset(nowMillis) / 3_600_000.0

    val sunriseUtcHours = calculateEventUtcHours(dayOfYear, latitude, longitude, isSunrise = true)
    val sunsetUtcHours = calculateEventUtcHours(dayOfYear, latitude, longitude, isSunrise = false)

    if (sunriseUtcHours == null || sunsetUtcHours == null) {
      // Polar day or polar night: check solar declination vs latitude
      val approxDeclination = 23.44 * sin(DEG_TO_RAD * (360.0 / 365.0) * (dayOfYear - 81))
      val isPolarDay = (latitude >= 0 && approxDeclination > 0) || (latitude < 0 && approxDeclination < 0)
      return SolarTimes(
        sunriseMinuteOfDay = 0,
        sunsetMinuteOfDay = if (isPolarDay) 1440 else 0,
        isPolarDay = isPolarDay,
        isPolarNight = !isPolarDay,
      )
    }

    val sunriseLocalHours = normalizeHours(sunriseUtcHours + localOffsetHours)
    val sunsetLocalHours = normalizeHours(sunsetUtcHours + localOffsetHours)

    return SolarTimes(
      sunriseMinuteOfDay = (sunriseLocalHours * 60.0).toInt().coerceIn(0, 1439),
      sunsetMinuteOfDay = (sunsetLocalHours * 60.0).toInt().coerceIn(0, 1439),
    )
  }

  private fun calculateEventUtcHours(
    dayOfYear: Int,
    latitude: Double,
    longitude: Double,
    isSunrise: Boolean,
  ): Double? {
    val lngHour = longitude / 15.0
    val t =
      if (isSunrise) {
        dayOfYear + ((6.0 - lngHour) / 24.0)
      } else {
        dayOfYear + ((18.0 - lngHour) / 24.0)
      }

    // Sun's mean anomaly
    val m = (0.9856 * t) - 3.289

    // Sun's true longitude
    val lRaw =
      m +
        (1.916 * sin(m * DEG_TO_RAD)) +
        (0.020 * sin(2.0 * m * DEG_TO_RAD)) +
        282.634
    val l = normalizeDegrees(lRaw)

    // Sun's right ascension
    var ra = RAD_TO_DEG * atan(0.91764 * tan(l * DEG_TO_RAD))
    ra = normalizeDegrees(ra)

    // RA must be in the same quadrant as L
    val lQuadrant = floor(l / 90.0) * 90.0
    val raQuadrant = floor(ra / 90.0) * 90.0
    ra = (ra + (lQuadrant - raQuadrant)) / 15.0

    // Sun's declination
    val sinDec = 0.39782 * sin(l * DEG_TO_RAD)
    val cosDec = cos(asin(sinDec))

    // Sun's local hour angle
    val cosH =
      (cos(ZENITH_OFFICIAL * DEG_TO_RAD) - (sinDec * sin(latitude * DEG_TO_RAD))) /
        (cosDec * cos(latitude * DEG_TO_RAD))

    if (cosH > 1.0 || cosH < -1.0) {
      return null // Sun never rises or never sets on this day
    }

    val hDeg =
      if (isSunrise) {
        360.0 - RAD_TO_DEG * acos(cosH)
      } else {
        RAD_TO_DEG * acos(cosH)
      }
    val hHours = hDeg / 15.0

    // Local mean time of rising/setting
    val localMeanTime = hHours + ra - (0.06571 * t) - 6.622

    // Adjust back to UTC
    return normalizeHours(localMeanTime - lngHour)
  }

  private fun normalizeDegrees(deg: Double): Double {
    var d = deg % 360.0
    if (d < 0.0) d += 360.0
    return d
  }

  private fun normalizeHours(hours: Double): Double {
    var h = hours % 24.0
    if (h < 0.0) h += 24.0
    return h
  }
}
