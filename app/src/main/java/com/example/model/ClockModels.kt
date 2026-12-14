package com.example.model

enum class WorldContinent(val label: String) {
  ALL("All"),
  AMERICAS("Americas"),
  EUROPE("Europe"),
  ASIA("Asia"),
  MIDDLE_EAST_AFRICA("Middle East & Africa"),
  OCEANIA("Oceania"),
}

enum class DialSlot(val label: String, val clockPositionLabel: String) {
  TOP("Top", "12 o'clock"),
  RIGHT("Right", "3 o'clock"),
  BOTTOM("Bottom", "6 o'clock"),
  LEFT("Left", "9 o'clock"),
}

data class DialCalendarConfig(
  val showDay: Boolean = true,
  val showDate: Boolean = true,
  val showMonth: Boolean = true,
  val daySlot: DialSlot = DialSlot.LEFT,
  val dateSlot: DialSlot = DialSlot.RIGHT,
  val monthSlot: DialSlot = DialSlot.BOTTOM,
)

data class WorldRegion(
  val zoneId: String,
  val city: String,
  val countryOrArea: String,
  val continent: WorldContinent,
  val searchAliases: String = "",
  val latitude: Double? = null,
  val longitude: Double? = null,
)

data class ClockSnapshot(
  val region: WorldRegion,
  val hour24: Int,
  val hour12: Int,
  val minute: Int,
  val second: Int,
  val dayOfWeekShort: String,
  val dayOfMonth: Int,
  val monthShort: String,
  val isDaytime: Boolean,
  val formattedDigital12: String,
  val formattedDigital24: String,
  val shortDate: String,
  val dayRelation: String,
  val offsetFromLocalText: String,
  val utcOffsetText: String,
  val isLocalZone: Boolean,
  val customName: String? = null,
  val sunriseText: String? = null,
  val sunsetText: String? = null,
) {
  val displayTitle: String
    get() = customName?.takeIf { it.isNotBlank() } ?: region.city
}

enum class ClockGridDensity(val label: String, val minCardWidthDp: Int) {
  AUTO_MAX("Auto Max", 132),
  COMPACT("Compact", 112),
  COZY("Cozy", 172),
}

data class ClockPreferences(
  val selectedZoneIds: List<String>,
  val showSecondsHand: Boolean = true,
  val showDigitalTime: Boolean = true,
  val use24HourFormat: Boolean = false,
  val gridDensity: ClockGridDensity = ClockGridDensity.AUTO_MAX,
  val keepScreenOn: Boolean = false,
  val oledDeskProtection: Boolean = false,
  val useSolarDayNight: Boolean = true,
  val customNames: Map<String, String> = emptyMap(),
  val dialCalendarConfig: DialCalendarConfig = DialCalendarConfig(),
)
