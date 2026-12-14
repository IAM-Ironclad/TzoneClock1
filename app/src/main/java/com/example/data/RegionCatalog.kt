package com.example.data

import com.example.model.ClockSnapshot
import com.example.model.WorldContinent
import com.example.model.WorldRegion
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

object RegionCatalog {

  val curatedRegions: List<WorldRegion> =
    listOf(
      // Americas
      WorldRegion("America/New_York", "New York", "United States", WorldContinent.AMERICAS, "EST EDT NYC USA", 40.7128, -74.0060),
      WorldRegion("America/Chicago", "Chicago", "United States", WorldContinent.AMERICAS, "CST CDT USA", 41.8781, -87.6298),
      WorldRegion("America/Denver", "Denver", "United States", WorldContinent.AMERICAS, "MST MDT USA", 39.7392, -104.9903),
      WorldRegion("America/Los_Angeles", "Los Angeles", "United States", WorldContinent.AMERICAS, "PST PDT San Francisco Seattle USA", 34.0522, -118.2437),
      WorldRegion("America/Anchorage", "Anchorage", "United States", WorldContinent.AMERICAS, "Alaska AKST USA", 61.2181, -149.9003),
      WorldRegion("Pacific/Honolulu", "Honolulu", "United States", WorldContinent.AMERICAS, "Hawaii HST USA", 21.3069, -157.8583),
      WorldRegion("America/Toronto", "Toronto", "Canada", WorldContinent.AMERICAS, "Montreal Ottawa Canada", 43.6532, -79.3832),
      WorldRegion("America/Vancouver", "Vancouver", "Canada", WorldContinent.AMERICAS, "Canada", 49.2827, -123.1207),
      WorldRegion("America/Mexico_City", "Mexico City", "Mexico", WorldContinent.AMERICAS, "CDMX", 19.4326, -99.1332),
      WorldRegion("America/Bogota", "Bogota", "Colombia", WorldContinent.AMERICAS, "South America", 4.7110, -74.0721),
      WorldRegion("America/Lima", "Lima", "Peru", WorldContinent.AMERICAS, "South America", -12.0464, -77.0428),
      WorldRegion("America/Santiago", "Santiago", "Chile", WorldContinent.AMERICAS, "South America", -33.4489, -70.6693),
      WorldRegion("America/Sao_Paulo", "Sao Paulo", "Brazil", WorldContinent.AMERICAS, "Rio de Janeiro Brazil", -23.5505, -46.6333),
      WorldRegion("America/Argentina/Buenos_Aires", "Buenos Aires", "Argentina", WorldContinent.AMERICAS, "South America", -34.6037, -58.3816),
      WorldRegion("America/St_Johns", "St. John's", "Canada", WorldContinent.AMERICAS, "Newfoundland", 47.5615, -52.7126),

      // Europe
      WorldRegion("Europe/London", "London", "United Kingdom", WorldContinent.EUROPE, "GMT BST UK England", 51.5072, -0.1276),
      WorldRegion("Europe/Dublin", "Dublin", "Ireland", WorldContinent.EUROPE, "Ireland", 53.3498, -6.2603),
      WorldRegion("Europe/Lisbon", "Lisbon", "Portugal", WorldContinent.EUROPE, "Portugal", 38.7223, -9.1393),
      WorldRegion("Atlantic/Reykjavik", "Reykjavik", "Iceland", WorldContinent.EUROPE, "UTC Iceland", 64.1466, -21.9426),
      WorldRegion("Europe/Paris", "Paris", "France", WorldContinent.EUROPE, "CET CEST France", 48.8566, 2.3522),
      WorldRegion("Europe/Berlin", "Berlin", "Germany", WorldContinent.EUROPE, "Frankfurt Munich Germany", 52.5200, 13.4050),
      WorldRegion("Europe/Amsterdam", "Amsterdam", "Netherlands", WorldContinent.EUROPE, "Holland", 52.3676, 4.9041),
      WorldRegion("Europe/Brussels", "Brussels", "Belgium", WorldContinent.EUROPE, "Belgium", 50.8503, 4.3517),
      WorldRegion("Europe/Zurich", "Zurich", "Switzerland", WorldContinent.EUROPE, "Geneva Switzerland", 47.3769, 8.5417),
      WorldRegion("Europe/Madrid", "Madrid", "Spain", WorldContinent.EUROPE, "Barcelona Spain", 40.4168, -3.7038),
      WorldRegion("Europe/Rome", "Rome", "Italy", WorldContinent.EUROPE, "Milan Italy", 41.9028, 12.4964),
      WorldRegion("Europe/Vienna", "Vienna", "Austria", WorldContinent.EUROPE, "Austria", 48.2082, 16.3738),
      WorldRegion("Europe/Stockholm", "Stockholm", "Sweden", WorldContinent.EUROPE, "Sweden", 59.3293, 18.0686),
      WorldRegion("Europe/Oslo", "Oslo", "Norway", WorldContinent.EUROPE, "Norway", 59.9139, 10.7522),
      WorldRegion("Europe/Warsaw", "Warsaw", "Poland", WorldContinent.EUROPE, "Poland", 52.2297, 21.0122),
      WorldRegion("Europe/Athens", "Athens", "Greece", WorldContinent.EUROPE, "EET EEST Greece", 37.9838, 23.7275),
      WorldRegion("Europe/Bucharest", "Bucharest", "Romania", WorldContinent.EUROPE, "Romania", 44.4268, 26.1025),
      WorldRegion("Europe/Helsinki", "Helsinki", "Finland", WorldContinent.EUROPE, "Finland", 60.1699, 24.9384),
      WorldRegion("Europe/Istanbul", "Istanbul", "Turkey", WorldContinent.EUROPE, "Ankara Turkey", 41.0082, 28.9784),
      WorldRegion("Europe/Moscow", "Moscow", "Russia", WorldContinent.EUROPE, "MSK Russia", 55.7558, 37.6173),

      // Middle East & Africa
      WorldRegion("Africa/Casablanca", "Casablanca", "Morocco", WorldContinent.MIDDLE_EAST_AFRICA, "Morocco", 33.5731, -7.5898),
      WorldRegion("Africa/Lagos", "Lagos", "Nigeria", WorldContinent.MIDDLE_EAST_AFRICA, "WAT Nigeria", 6.5244, 3.3792),
      WorldRegion("Africa/Cairo", "Cairo", "Egypt", WorldContinent.MIDDLE_EAST_AFRICA, "Egypt", 30.0444, 31.2357),
      WorldRegion("Africa/Johannesburg", "Johannesburg", "South Africa", WorldContinent.MIDDLE_EAST_AFRICA, "Cape Town SAST", -26.2041, 28.0473),
      WorldRegion("Africa/Nairobi", "Nairobi", "Kenya", WorldContinent.MIDDLE_EAST_AFRICA, "EAT Kenya", -1.2921, 36.8219),
      WorldRegion("Asia/Jerusalem", "Jerusalem", "Israel", WorldContinent.MIDDLE_EAST_AFRICA, "Tel Aviv", 31.7683, 35.2137),
      WorldRegion("Asia/Riyadh", "Riyadh", "Saudi Arabia", WorldContinent.MIDDLE_EAST_AFRICA, "AST Saudi", 24.7136, 46.6753),
      WorldRegion("Asia/Dubai", "Dubai", "United Arab Emirates", WorldContinent.MIDDLE_EAST_AFRICA, "Abu Dhabi UAE GST", 25.2048, 55.2708),
      WorldRegion("Asia/Qatar", "Doha", "Qatar", WorldContinent.MIDDLE_EAST_AFRICA, "Qatar", 25.2854, 51.5310),
      WorldRegion("Asia/Tehran", "Tehran", "Iran", WorldContinent.MIDDLE_EAST_AFRICA, "IRST Iran", 35.6892, 51.3890),

      // Asia
      WorldRegion("Asia/Karachi", "Karachi", "Pakistan", WorldContinent.ASIA, "Lahore Islamabad PKT Pakistan", 24.8607, 67.0011),
      WorldRegion("Asia/Kolkata", "Mumbai", "India", WorldContinent.ASIA, "New Delhi Bengaluru IST Kolkata India", 19.0760, 72.8777),
      WorldRegion("Asia/Colombo", "Colombo", "Sri Lanka", WorldContinent.ASIA, "Sri Lanka", 6.9271, 79.8612),
      WorldRegion("Asia/Kathmandu", "Kathmandu", "Nepal", WorldContinent.ASIA, "Nepal NPT", 27.7172, 85.3240),
      WorldRegion("Asia/Dhaka", "Dhaka", "Bangladesh", WorldContinent.ASIA, "BST Bangladesh", 23.8103, 90.4125),
      WorldRegion("Asia/Yangon", "Yangon", "Myanmar", WorldContinent.ASIA, "Myanmar", 16.8409, 96.1735),
      WorldRegion("Asia/Bangkok", "Bangkok", "Thailand", WorldContinent.ASIA, "ICT Thailand", 13.7563, 100.5018),
      WorldRegion("Asia/Ho_Chi_Minh", "Ho Chi Minh", "Vietnam", WorldContinent.ASIA, "Hanoi Vietnam", 10.8231, 106.6297),
      WorldRegion("Asia/Jakarta", "Jakarta", "Indonesia", WorldContinent.ASIA, "WIB Indonesia", -6.2088, 106.8456),
      WorldRegion("Asia/Singapore", "Singapore", "Singapore", WorldContinent.ASIA, "SGT Singapore", 1.3521, 103.8198),
      WorldRegion("Asia/Kuala_Lumpur", "Kuala Lumpur", "Malaysia", WorldContinent.ASIA, "Malaysia", 3.1390, 101.6869),
      WorldRegion("Asia/Hong_Kong", "Hong Kong", "Hong Kong", WorldContinent.ASIA, "HKT", 22.3193, 114.1694),
      WorldRegion("Asia/Shanghai", "Shanghai", "China", WorldContinent.ASIA, "Beijing Shenzhen CST China", 31.2304, 121.4737),
      WorldRegion("Asia/Taipei", "Taipei", "Taiwan", WorldContinent.ASIA, "Taiwan", 25.0330, 121.5654),
      WorldRegion("Asia/Manila", "Manila", "Philippines", WorldContinent.ASIA, "PHT Philippines", 14.5995, 120.9842),
      WorldRegion("Asia/Seoul", "Seoul", "South Korea", WorldContinent.ASIA, "KST Korea", 37.5665, 126.9780),
      WorldRegion("Asia/Tokyo", "Tokyo", "Japan", WorldContinent.ASIA, "Osaka Kyoto JST Japan", 35.6762, 139.6503),

      // Oceania
      WorldRegion("Australia/Perth", "Perth", "Australia", WorldContinent.OCEANIA, "AWST Australia", -31.9505, 115.8605),
      WorldRegion("Australia/Darwin", "Darwin", "Australia", WorldContinent.OCEANIA, "ACST Australia", -12.4634, 130.8456),
      WorldRegion("Australia/Adelaide", "Adelaide", "Australia", WorldContinent.OCEANIA, "Australia", -34.9285, 138.6007),
      WorldRegion("Australia/Brisbane", "Brisbane", "Australia", WorldContinent.OCEANIA, "AEST Australia", -27.4705, 153.0260),
      WorldRegion("Australia/Sydney", "Sydney", "Australia", WorldContinent.OCEANIA, "Melbourne AEDT AEST Australia", -33.8688, 151.2093),
      WorldRegion("Pacific/Auckland", "Auckland", "New Zealand", WorldContinent.OCEANIA, "Wellington NZST NZDT", -36.8485, 174.7633),
      WorldRegion("Pacific/Fiji", "Suva", "Fiji", WorldContinent.OCEANIA, "Fiji", -18.1416, 178.4419),
    )

  private val curatedByZoneId: Map<String, WorldRegion> =
    curatedRegions.associateBy { it.zoneId }

  val allSearchableRegions: List<WorldRegion> by lazy {
    val curatedIds = curatedByZoneId.keys
    val extraSystemZones =
      TimeZone.getAvailableIDs()
        .asSequence()
        .filter { id ->
          id.contains("/") &&
            !id.startsWith("Etc/") &&
            !id.startsWith("SystemV/") &&
            id !in curatedIds
        }
        .sorted()
        .map { id -> fromZoneId(id) }
        .toList()
    curatedRegions + extraSystemZones
  }

  fun fromZoneId(zoneId: String): WorldRegion {
    curatedByZoneId[zoneId]?.let { return it }
    val parts = zoneId.split("/")
    val city = parts.lastOrNull()?.replace('_', ' ') ?: zoneId
    val area =
      if (parts.size >= 2) {
        parts.dropLast(1).joinToString(" / ").replace('_', ' ')
      } else {
        "UTC"
      }
    val continent =
      when {
        zoneId.startsWith("America/") -> WorldContinent.AMERICAS
        zoneId.startsWith("Europe/") -> WorldContinent.EUROPE
        zoneId.startsWith("Africa/") -> WorldContinent.MIDDLE_EAST_AFRICA
        zoneId.startsWith("Australia/") || zoneId.startsWith("Pacific/") -> WorldContinent.OCEANIA
        zoneId.startsWith("Asia/") -> WorldContinent.ASIA
        else -> WorldContinent.ALL
      }
    return WorldRegion(zoneId = zoneId, city = city, countryOrArea = area, continent = continent)
  }

  fun defaultZoneIds(localZoneId: String = TimeZone.getDefault().id): List<String> {
    val base =
      listOf(
        localZoneId,
        "America/New_York",
        "Europe/London",
        "Asia/Dubai",
        "Asia/Tokyo",
        "Australia/Sydney",
      )
    return base.distinct().take(6)
  }

  /**
   * Computes a snapshot for [region] at [nowMillis] using legacy-safe [TimeZone] and [Calendar].
   * Compatible with all Android API levels (API 1+).
   */
  fun computeClockSnapshot(
    region: WorldRegion,
    nowMillis: Long,
    localTimeZone: TimeZone = TimeZone.getDefault(),
    customName: String? = null,
    useSolarDayNight: Boolean = true,
    use24HourFormat: Boolean = false,
  ): ClockSnapshot {
    val targetZone = TimeZone.getTimeZone(region.zoneId)
    val targetCal = Calendar.getInstance(targetZone).apply { timeInMillis = nowMillis }
    val localCal = Calendar.getInstance(localTimeZone).apply { timeInMillis = nowMillis }

    val hour24 = targetCal.get(Calendar.HOUR_OF_DAY)
    val hour12 = targetCal.get(Calendar.HOUR) // 0..11
    val minute = targetCal.get(Calendar.MINUTE)
    val second = targetCal.get(Calendar.SECOND)
    val dayOfMonth = targetCal.get(Calendar.DAY_OF_MONTH)

    val date = Date(nowMillis)
    val dayOfWeekShort =
      SimpleDateFormat("EEE", Locale.US).apply { timeZone = targetZone }.format(date).uppercase(Locale.US)
    val monthShort =
      SimpleDateFormat("MMM", Locale.US).apply { timeZone = targetZone }.format(date).uppercase(Locale.US)

    val solarTimes =
      if (region.latitude != null && region.longitude != null) {
        SolarCalculator.computeSolarTimes(
          latitude = region.latitude,
          longitude = region.longitude,
          nowMillis = nowMillis,
          timeZone = targetZone,
        )
      } else {
        null
      }

    val isDaytime =
      if (useSolarDayNight && solarTimes != null) {
        solarTimes.isDaylightAt(hour24, minute)
      } else {
        hour24 in 6..17
      }

    val sunriseText = solarTimes?.let { formatMinuteOfDay(it.sunriseMinuteOfDay, use24HourFormat, it.isPolarDay, it.isPolarNight) }
    val sunsetText = solarTimes?.let { formatMinuteOfDay(it.sunsetMinuteOfDay, use24HourFormat, it.isPolarDay, it.isPolarNight) }

    val fmt12 =
      SimpleDateFormat("h:mm a", Locale.getDefault()).apply { timeZone = targetZone }
    val fmt24 =
      SimpleDateFormat("HH:mm", Locale.getDefault()).apply { timeZone = targetZone }
    val fmtDate =
      SimpleDateFormat("EEE, MMM d", Locale.getDefault()).apply { timeZone = targetZone }

    val targetDayOrdinal =
      targetCal.get(Calendar.YEAR) * 400 + targetCal.get(Calendar.DAY_OF_YEAR)
    val localDayOrdinal =
      localCal.get(Calendar.YEAR) * 400 + localCal.get(Calendar.DAY_OF_YEAR)
    val dayRelation =
      when {
        targetDayOrdinal > localDayOrdinal -> "Tomorrow"
        targetDayOrdinal < localDayOrdinal -> "Yesterday"
        else -> "Today"
      }

    val targetOffsetMs = targetZone.getOffset(nowMillis)
    val localOffsetMs = localTimeZone.getOffset(nowMillis)
    val diffMinutes = (targetOffsetMs - localOffsetMs) / 60_000
    val isLocal = targetZone.id == localTimeZone.id || (diffMinutes == 0 && region.zoneId == localTimeZone.id)

    val offsetFromLocalText =
      when {
        isLocal -> "Local time"
        diffMinutes == 0 -> "Same time"
        else -> {
          val sign = if (diffMinutes > 0) "+" else "-"
          val absMin = abs(diffMinutes)
          val hrs = absMin / 60
          val mins = absMin % 60
          if (mins == 0) "${sign}${hrs}h" else "${sign}${hrs}h ${mins}m"
        }
      }

    val utcOffsetMin = targetOffsetMs / 60_000
    val utcSign = if (utcOffsetMin >= 0) "+" else "-"
    val utcAbs = abs(utcOffsetMin)
    val utcOffsetText =
      String.format(Locale.US, "UTC%s%02d:%02d", utcSign, utcAbs / 60, utcAbs % 60)

    return ClockSnapshot(
      region = region,
      hour24 = hour24,
      hour12 = hour12,
      minute = minute,
      second = second,
      dayOfWeekShort = dayOfWeekShort,
      dayOfMonth = dayOfMonth,
      monthShort = monthShort,
      isDaytime = isDaytime,
      formattedDigital12 = fmt12.format(date),
      formattedDigital24 = fmt24.format(date),
      shortDate = fmtDate.format(date),
      dayRelation = dayRelation,
      offsetFromLocalText = offsetFromLocalText,
      utcOffsetText = utcOffsetText,
      isLocalZone = isLocal,
      customName = customName?.trim()?.takeIf { it.isNotEmpty() },
      sunriseText = sunriseText,
      sunsetText = sunsetText,
    )
  }

  private fun formatMinuteOfDay(
    minuteOfDay: Int,
    use24Hour: Boolean,
    isPolarDay: Boolean,
    isPolarNight: Boolean,
  ): String {
    if (isPolarDay) return "24h Day"
    if (isPolarNight) return "24h Night"
    val h = (minuteOfDay / 60).coerceIn(0, 23)
    val m = (minuteOfDay % 60).coerceIn(0, 59)
    return if (use24Hour) {
      String.format(Locale.US, "%02d:%02d", h, m)
    } else {
      val h12 = if (h % 12 == 0) 12 else h % 12
      val amPm = if (h < 12) "AM" else "PM"
      String.format(Locale.US, "%d:%02d %s", h12, m, amPm)
    }
  }
}
