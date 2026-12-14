package com.example

import androidx.compose.ui.unit.dp
import com.example.data.RegionCatalog
import com.example.data.SolarCalculator
import com.example.model.ClockGridDensity
import com.example.model.DialCalendarConfig
import com.example.model.DialSlot
import com.example.ui.calculateOptimalFullScreenGrid
import com.example.ui.calculateParallelClockColumns
import java.util.Calendar
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

  @Test
  fun dayAndNightDetection_distinguishesOppositeTimezones() {
    val utcZone = TimeZone.getTimeZone("UTC")
    val utcNoon =
      Calendar.getInstance(utcZone).apply {
        set(2026, Calendar.JUNE, 15, 12, 0, 0)
        set(Calendar.MILLISECOND, 0)
      }.timeInMillis

    val london = RegionCatalog.fromZoneId("Europe/London")
    val tokyo = RegionCatalog.fromZoneId("Asia/Tokyo")
    val newYork = RegionCatalog.fromZoneId("America/New_York")

    val londonSnap = RegionCatalog.computeClockSnapshot(london, utcNoon, utcZone)
    val tokyoSnap = RegionCatalog.computeClockSnapshot(tokyo, utcNoon, utcZone)
    val nySnap = RegionCatalog.computeClockSnapshot(newYork, utcNoon, utcZone)

    // At 12:00 UTC: London is 13:00 (Day), NY is 08:00 (Day), Tokyo is 21:00 (Night)
    assertTrue(londonSnap.isDaytime)
    assertTrue(nySnap.isDaytime)
    assertFalse(tokyoSnap.isDaytime)
    assertEquals("+9h", tokyoSnap.offsetFromLocalText)
  }

  @Test
  fun solarCalculator_reflectsSeasonalDaylightShift() {
    val londonZone = TimeZone.getTimeZone("Europe/London")
    val summerMorning =
      Calendar.getInstance(londonZone).apply {
        set(2026, Calendar.JUNE, 21, 5, 30, 0)
        set(Calendar.MILLISECOND, 0)
      }.timeInMillis
    val winterMorning =
      Calendar.getInstance(londonZone).apply {
        set(2026, Calendar.DECEMBER, 21, 5, 30, 0)
        set(Calendar.MILLISECOND, 0)
      }.timeInMillis

    val summerSolar = SolarCalculator.computeSolarTimes(51.5074, -0.1278, summerMorning, londonZone)
    val winterSolar = SolarCalculator.computeSolarTimes(51.5074, -0.1278, winterMorning, londonZone)

    // At 05:30 BST in London: June 21 sunrise (~04:43) has passed (daytime), Dec 21 sunrise (~08:04) has not (night)
    assertTrue(summerSolar.isDaylightAt(5, 30))
    assertFalse(winterSolar.isDaylightAt(5, 30))
    assertTrue(summerSolar.sunriseMinuteOfDay < winterSolar.sunriseMinuteOfDay)
    assertTrue(summerSolar.sunsetMinuteOfDay > winterSolar.sunsetMinuteOfDay)
  }

  @Test
  fun clockSnapshot_populatesDialCalendarFieldsAndSunriseText() {
    val utcZone = TimeZone.getTimeZone("UTC")
    val sampleTime =
      Calendar.getInstance(utcZone).apply {
        set(2026, Calendar.OCTOBER, 5, 14, 25, 0)
        set(Calendar.MILLISECOND, 0)
      }.timeInMillis

    val tokyo = RegionCatalog.fromZoneId("Asia/Tokyo")
    val snap = RegionCatalog.computeClockSnapshot(tokyo, sampleTime, utcZone, useSolarDayNight = true)

    assertEquals("MON", snap.dayOfWeekShort)
    assertEquals(5, snap.dayOfMonth)
    assertEquals("OCT", snap.monthShort)
    assertNotNull(snap.sunriseText)
    assertNotNull(snap.sunsetText)
    assertTrue(snap.sunriseText!!.contains(":"))
    assertTrue(snap.sunsetText!!.contains(":"))

    val defaultConfig = DialCalendarConfig()
    assertTrue(defaultConfig.showDay)
    assertTrue(defaultConfig.showDate)
    assertTrue(defaultConfig.showMonth)
    assertEquals(DialSlot.LEFT, defaultConfig.daySlot)
    assertEquals(DialSlot.RIGHT, defaultConfig.dateSlot)
    assertEquals(DialSlot.BOTTOM, defaultConfig.monthSlot)
  }

  @Test
  fun parallelColumnCalculation_scalesWithScreenWidthAndDensity() {
    assertEquals(2, calculateParallelClockColumns(360.dp, ClockGridDensity.AUTO_MAX))
    assertEquals(3, calculateParallelClockColumns(412.dp, ClockGridDensity.AUTO_MAX))
    assertEquals(4, calculateParallelClockColumns(600.dp, ClockGridDensity.AUTO_MAX))
    assertEquals(6, calculateParallelClockColumns(840.dp, ClockGridDensity.AUTO_MAX))

    assertEquals(3, calculateParallelClockColumns(360.dp, ClockGridDensity.COMPACT))
    assertEquals(2, calculateParallelClockColumns(412.dp, ClockGridDensity.COZY))
  }

  @Test
  fun fullScreenAdaptiveGrid_maximizesSpaceForContentCount() {
    val singlePortrait = calculateOptimalFullScreenGrid(400.dp, 850.dp, clockCount = 1)
    assertEquals(1, singlePortrait.columns)
    assertEquals(1, singlePortrait.rows)
    assertTrue(singlePortrait.fitsWithoutScroll)

    val threePortrait = calculateOptimalFullScreenGrid(400.dp, 850.dp, clockCount = 3)
    assertEquals(1, threePortrait.columns)
    assertEquals(3, threePortrait.rows)
    assertTrue(threePortrait.fitsWithoutScroll)

    val threeLandscape = calculateOptimalFullScreenGrid(850.dp, 400.dp, clockCount = 3)
    assertEquals(3, threeLandscape.columns)
    assertEquals(1, threeLandscape.rows)
    assertTrue(threeLandscape.fitsWithoutScroll)

    val fourPortrait = calculateOptimalFullScreenGrid(400.dp, 850.dp, clockCount = 4)
    assertEquals(2, fourPortrait.columns)
    assertEquals(2, fourPortrait.rows)
    assertTrue(fourPortrait.fitsWithoutScroll)
  }

  @Test
  fun customClockName_overridesCityDisplayTitle() {
    val region = RegionCatalog.fromZoneId("Asia/Tokyo")
    val named = RegionCatalog.computeClockSnapshot(region, 1_700_000_000_000L, customName = "  Tokyo HQ  ")
    val blank = RegionCatalog.computeClockSnapshot(region, 1_700_000_000_000L, customName = "   ")

    assertEquals("Tokyo HQ", named.displayTitle)
    assertEquals("Tokyo", blank.displayTitle)
  }
}
