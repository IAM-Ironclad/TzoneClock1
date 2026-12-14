package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ClockPreferencesRepository
import com.example.data.RegionCatalog
import com.example.model.ClockGridDensity
import com.example.model.ClockPreferences
import com.example.model.ClockSnapshot
import com.example.model.DialCalendarConfig
import com.example.model.WorldContinent
import com.example.widget.WorldClockWidgetProvider
import java.util.TimeZone
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class WorldClockUiState(
  val snapshots: List<ClockSnapshot> = emptyList(),
  val preferences: ClockPreferences =
    ClockPreferences(selectedZoneIds = RegionCatalog.defaultZoneIds()),
  val nowMillis: Long = System.currentTimeMillis(),
  val searchQuery: String = "",
  val selectedContinent: WorldContinent = WorldContinent.ALL,
  val isFullScreen: Boolean = false,
  val isTimeScrubberVisible: Boolean = false,
  val previewOffsetMinutes: Int = 0,
) {
  val effectiveMillis: Long
    get() = nowMillis + previewOffsetMinutes * 60_000L

  val dayCount: Int
    get() = snapshots.count { it.isDaytime }

  val nightCount: Int
    get() = snapshots.count { !it.isDaytime }
}

private data class TransientUiState(
  val searchQuery: String,
  val selectedContinent: WorldContinent,
  val isFullScreen: Boolean,
  val isTimeScrubberVisible: Boolean,
  val previewOffsetMinutes: Int,
)

class WorldClockViewModel(application: Application) : AndroidViewModel(application) {

  private val repository = ClockPreferencesRepository(application.applicationContext)

  private val searchQueryFlow = MutableStateFlow("")
  private val selectedContinentFlow = MutableStateFlow(WorldContinent.ALL)
  private val isFullScreenFlow = MutableStateFlow(false)
  private val isTimeScrubberVisibleFlow = MutableStateFlow(false)
  private val previewOffsetMinutesFlow = MutableStateFlow(0)

  private val transientFlow =
    combine(
      searchQueryFlow,
      selectedContinentFlow,
      isFullScreenFlow,
      isTimeScrubberVisibleFlow,
      previewOffsetMinutesFlow,
    ) { query, continent, isFullScreen, scrubberVisible, offsetMinutes ->
      TransientUiState(
        searchQuery = query,
        selectedContinent = continent,
        isFullScreen = isFullScreen,
        isTimeScrubberVisible = scrubberVisible,
        previewOffsetMinutes = offsetMinutes,
      )
    }

  private val tickerFlow = flow {
    while (true) {
      val now = System.currentTimeMillis()
      emit(now)
      val delayMs = (1000L - (now % 1000L)).coerceIn(100L, 1000L) + 10L
      delay(delayMs)
    }
  }

  val uiState: StateFlow<WorldClockUiState> =
    combine(
        repository.preferencesFlow,
        tickerFlow,
        transientFlow,
      ) { prefs, nowMillis, ui ->
        val localZone = TimeZone.getDefault()
        val effectiveMillis = nowMillis + ui.previewOffsetMinutes * 60_000L
        val snapshots =
          prefs.selectedZoneIds.map { zoneId ->
            val region = RegionCatalog.fromZoneId(zoneId)
            RegionCatalog.computeClockSnapshot(
              region = region,
              nowMillis = effectiveMillis,
              localTimeZone = localZone,
              customName = prefs.customNames[zoneId],
              useSolarDayNight = prefs.useSolarDayNight,
              use24HourFormat = prefs.use24HourFormat,
            )
          }
        WorldClockUiState(
          snapshots = snapshots,
          preferences = prefs,
          nowMillis = nowMillis,
          searchQuery = ui.searchQuery,
          selectedContinent = ui.selectedContinent,
          isFullScreen = ui.isFullScreen,
          isTimeScrubberVisible = ui.isTimeScrubberVisible,
          previewOffsetMinutes = ui.previewOffsetMinutes,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue =
          WorldClockUiState(
            snapshots =
              RegionCatalog.defaultZoneIds().map { id ->
                RegionCatalog.computeClockSnapshot(
                  RegionCatalog.fromZoneId(id),
                  System.currentTimeMillis(),
                )
              }
          ),
      )

  fun toggleRegion(zoneId: String) {
    viewModelScope.launch { repository.toggleRegion(zoneId) }
  }

  fun removeRegion(zoneId: String) {
    viewModelScope.launch { repository.removeRegion(zoneId) }
  }

  fun moveRegion(zoneId: String, delta: Int) {
    viewModelScope.launch { repository.moveRegion(zoneId, delta) }
  }

  fun setCustomName(zoneId: String, name: String) {
    viewModelScope.launch {
      repository.setCustomName(zoneId, name)
      WorldClockWidgetProvider.refreshAllWidgets(getApplication())
    }
  }

  fun setGridDensity(density: ClockGridDensity) {
    viewModelScope.launch { repository.setGridDensity(density) }
  }

  fun cycleGridDensity() {
    val current = uiState.value.preferences.gridDensity
    val entries = ClockGridDensity.entries
    val next = entries[(entries.indexOf(current) + 1) % entries.size]
    setGridDensity(next)
  }

  fun setShowSecondsHand(enabled: Boolean) {
    viewModelScope.launch { repository.setShowSecondsHand(enabled) }
  }

  fun setShowDigitalTime(enabled: Boolean) {
    viewModelScope.launch { repository.setShowDigitalTime(enabled) }
  }

  fun setUse24HourFormat(enabled: Boolean) {
    viewModelScope.launch {
      repository.setUse24HourFormat(enabled)
      WorldClockWidgetProvider.refreshAllWidgets(getApplication())
    }
  }

  fun setKeepScreenOn(enabled: Boolean) {
    viewModelScope.launch { repository.setKeepScreenOn(enabled) }
  }

  fun toggleKeepScreenOn() {
    setKeepScreenOn(!uiState.value.preferences.keepScreenOn)
  }

  fun setOledDeskProtection(enabled: Boolean) {
    viewModelScope.launch { repository.setOledDeskProtection(enabled) }
  }

  fun toggleOledDeskProtection() {
    setOledDeskProtection(!uiState.value.preferences.oledDeskProtection)
  }

  fun setUseSolarDayNight(enabled: Boolean) {
    viewModelScope.launch {
      repository.setUseSolarDayNight(enabled)
      WorldClockWidgetProvider.refreshAllWidgets(getApplication())
    }
  }

  fun updateDialCalendarConfig(config: DialCalendarConfig) {
    viewModelScope.launch {
      repository.updateDialCalendarConfig(config)
      WorldClockWidgetProvider.refreshAllWidgets(getApplication())
    }
  }

  fun setFullScreen(enabled: Boolean) {
    isFullScreenFlow.value = enabled
  }

  fun toggleTimeScrubber() {
    val next = !isTimeScrubberVisibleFlow.value
    isTimeScrubberVisibleFlow.value = next
    if (!next) {
      previewOffsetMinutesFlow.value = 0
    }
  }

  fun setPreviewOffsetMinutes(minutes: Int) {
    previewOffsetMinutesFlow.value = minutes.coerceIn(-720, 720)
  }

  fun resetPreviewOffset() {
    previewOffsetMinutesFlow.value = 0
  }

  fun restoreDefaults() {
    viewModelScope.launch {
      repository.restoreDefaults()
      WorldClockWidgetProvider.refreshAllWidgets(getApplication())
    }
  }

  fun updateSearchQuery(query: String) {
    searchQueryFlow.value = query
  }

  fun selectContinent(continent: WorldContinent) {
    selectedContinentFlow.value = continent
  }
}
