package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.ClockGridDensity
import com.example.model.ClockPreferences
import com.example.model.DialCalendarConfig
import com.example.model.DialSlot
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import org.json.JSONObject

private val Context.clockDataStore: DataStore<Preferences> by
  preferencesDataStore(name = "meridian_clock_prefs")

class ClockPreferencesRepository(private val context: Context) {

  private object Keys {
    val SELECTED_ZONE_IDS = stringPreferencesKey("selected_zone_ids_ordered")
    val SHOW_SECONDS_HAND = booleanPreferencesKey("show_seconds_hand")
    val SHOW_DIGITAL_TIME = booleanPreferencesKey("show_digital_time")
    val USE_24_HOUR = booleanPreferencesKey("use_24_hour")
    val GRID_DENSITY = stringPreferencesKey("grid_density")
    val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
    val OLED_DESK_PROTECTION = booleanPreferencesKey("oled_desk_protection")
    val USE_SOLAR_DAY_NIGHT = booleanPreferencesKey("use_solar_day_night")
    val CUSTOM_NAMES = stringPreferencesKey("custom_clock_names_v1")
    val SHOW_DIAL_DAY = booleanPreferencesKey("show_dial_day")
    val SHOW_DIAL_DATE = booleanPreferencesKey("show_dial_date")
    val SHOW_DIAL_MONTH = booleanPreferencesKey("show_dial_month")
    val DIAL_DAY_SLOT = stringPreferencesKey("dial_day_slot")
    val DIAL_DATE_SLOT = stringPreferencesKey("dial_date_slot")
    val DIAL_MONTH_SLOT = stringPreferencesKey("dial_month_slot")
  }

  val preferencesFlow: Flow<ClockPreferences> =
    context.clockDataStore.data
      .catch { exception ->
        if (exception is IOException) {
          emit(emptyPreferences())
        } else {
          throw exception
        }
      }
      .map { prefs ->
        val rawZones = prefs[Keys.SELECTED_ZONE_IDS]
        val zoneIds =
          if (rawZones == null) {
            RegionCatalog.defaultZoneIds()
          } else if (rawZones.isBlank()) {
            emptyList()
          } else {
            rawZones.split("|").filter { it.isNotBlank() }.distinct()
          }

        val density =
          prefs[Keys.GRID_DENSITY]?.let { name ->
            ClockGridDensity.entries.firstOrNull { it.name == name }
          } ?: ClockGridDensity.AUTO_MAX

        val dialConfig =
          DialCalendarConfig(
            showDay = prefs[Keys.SHOW_DIAL_DAY] ?: true,
            showDate = prefs[Keys.SHOW_DIAL_DATE] ?: true,
            showMonth = prefs[Keys.SHOW_DIAL_MONTH] ?: true,
            daySlot = parseSlot(prefs[Keys.DIAL_DAY_SLOT], DialSlot.LEFT),
            dateSlot = parseSlot(prefs[Keys.DIAL_DATE_SLOT], DialSlot.RIGHT),
            monthSlot = parseSlot(prefs[Keys.DIAL_MONTH_SLOT], DialSlot.BOTTOM),
          )

        ClockPreferences(
          selectedZoneIds = zoneIds,
          showSecondsHand = prefs[Keys.SHOW_SECONDS_HAND] ?: true,
          showDigitalTime = prefs[Keys.SHOW_DIGITAL_TIME] ?: true,
          use24HourFormat = prefs[Keys.USE_24_HOUR] ?: false,
          gridDensity = density,
          keepScreenOn = prefs[Keys.KEEP_SCREEN_ON] ?: false,
          oledDeskProtection = prefs[Keys.OLED_DESK_PROTECTION] ?: false,
          useSolarDayNight = prefs[Keys.USE_SOLAR_DAY_NIGHT] ?: true,
          customNames = decodeNames(prefs[Keys.CUSTOM_NAMES]),
          dialCalendarConfig = dialConfig,
        )
      }

  suspend fun toggleRegion(zoneId: String) {
    context.clockDataStore.edit { prefs ->
      val current = readZoneList(prefs)
      val updated =
        if (zoneId in current) {
          current - zoneId
        } else {
          current + zoneId
        }
      prefs[Keys.SELECTED_ZONE_IDS] = updated.joinToString("|")
    }
  }

  suspend fun removeRegion(zoneId: String) {
    context.clockDataStore.edit { prefs ->
      val current = readZoneList(prefs)
      prefs[Keys.SELECTED_ZONE_IDS] = (current - zoneId).joinToString("|")
    }
  }

  suspend fun moveRegion(zoneId: String, delta: Int) {
    context.clockDataStore.edit { prefs ->
      val current = readZoneList(prefs).toMutableList()
      val idx = current.indexOf(zoneId)
      if (idx == -1) return@edit
      val target = (idx + delta).coerceIn(0, current.lastIndex)
      if (target != idx) {
        val item = current.removeAt(idx)
        current.add(target, item)
        prefs[Keys.SELECTED_ZONE_IDS] = current.joinToString("|")
      }
    }
  }

  suspend fun setCustomName(zoneId: String, name: String) {
    context.clockDataStore.edit { prefs ->
      val map = decodeNames(prefs[Keys.CUSTOM_NAMES]).toMutableMap()
      val trimmed = name.trim()
      if (trimmed.isEmpty()) {
        map.remove(zoneId)
      } else {
        map[zoneId] = trimmed
      }
      prefs[Keys.CUSTOM_NAMES] = encodeNames(map)
    }
  }

  suspend fun restoreDefaults() {
    context.clockDataStore.edit { prefs ->
      prefs[Keys.SELECTED_ZONE_IDS] = RegionCatalog.defaultZoneIds().joinToString("|")
    }
  }

  suspend fun setGridDensity(density: ClockGridDensity) {
    context.clockDataStore.edit { prefs -> prefs[Keys.GRID_DENSITY] = density.name }
  }

  suspend fun setShowSecondsHand(enabled: Boolean) {
    context.clockDataStore.edit { prefs -> prefs[Keys.SHOW_SECONDS_HAND] = enabled }
  }

  suspend fun setShowDigitalTime(enabled: Boolean) {
    context.clockDataStore.edit { prefs -> prefs[Keys.SHOW_DIGITAL_TIME] = enabled }
  }

  suspend fun setUse24HourFormat(enabled: Boolean) {
    context.clockDataStore.edit { prefs -> prefs[Keys.USE_24_HOUR] = enabled }
  }

  suspend fun setKeepScreenOn(enabled: Boolean) {
    context.clockDataStore.edit { prefs -> prefs[Keys.KEEP_SCREEN_ON] = enabled }
  }

  suspend fun setOledDeskProtection(enabled: Boolean) {
    context.clockDataStore.edit { prefs -> prefs[Keys.OLED_DESK_PROTECTION] = enabled }
  }

  suspend fun setUseSolarDayNight(enabled: Boolean) {
    context.clockDataStore.edit { prefs -> prefs[Keys.USE_SOLAR_DAY_NIGHT] = enabled }
  }

  suspend fun updateDialCalendarConfig(config: DialCalendarConfig) {
    context.clockDataStore.edit { prefs ->
      prefs[Keys.SHOW_DIAL_DAY] = config.showDay
      prefs[Keys.SHOW_DIAL_DATE] = config.showDate
      prefs[Keys.SHOW_DIAL_MONTH] = config.showMonth
      prefs[Keys.DIAL_DAY_SLOT] = config.daySlot.name
      prefs[Keys.DIAL_DATE_SLOT] = config.dateSlot.name
      prefs[Keys.DIAL_MONTH_SLOT] = config.monthSlot.name
    }
  }

  private fun parseSlot(raw: String?, fallback: DialSlot): DialSlot {
    return raw?.let { name -> DialSlot.entries.firstOrNull { it.name == name } } ?: fallback
  }

  private fun readZoneList(prefs: Preferences): List<String> {
    val raw = prefs[Keys.SELECTED_ZONE_IDS] ?: return RegionCatalog.defaultZoneIds()
    if (raw.isBlank()) return emptyList()
    return raw.split("|").filter { it.isNotBlank() }.distinct()
  }

  private fun decodeNames(raw: String?): Map<String, String> {
    if (raw.isNullOrBlank()) return emptyMap()
    return try {
      val obj = JSONObject(raw)
      val result = LinkedHashMap<String, String>()
      val keys = obj.keys()
      while (keys.hasNext()) {
        val key = keys.next()
        val value = obj.optString(key, "").trim()
        if (value.isNotEmpty()) {
          result[key] = value
        }
      }
      result
    } catch (_: Exception) {
      emptyMap()
    }
  }

  private fun encodeNames(map: Map<String, String>): String {
    val obj = JSONObject()
    map.forEach { (k, v) -> obj.put(k, v) }
    return obj.toString()
  }
}
