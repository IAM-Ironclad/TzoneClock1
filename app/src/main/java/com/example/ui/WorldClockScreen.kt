package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateIntOffsetAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.WbIncandescent
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WbIncandescent
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.model.ClockGridDensity
import com.example.model.ClockSnapshot
import com.example.model.DialCalendarConfig
import com.example.ui.components.ClockDetailDialog
import com.example.ui.components.ClockRegionCard
import com.example.ui.components.DialCustomizeDialog
import com.example.ui.components.RegionPickerSheet
import com.example.ui.theme.DayClockPalette
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NightClockPalette
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Computes the maximum number of parallel analog clocks that fit cleanly across [availableWidth]
 * given the selected [density] minimum card width, horizontal padding, and grid spacing.
 */
fun calculateParallelClockColumns(
  availableWidth: Dp,
  density: ClockGridDensity,
  horizontalPadding: Dp = 24.dp,
  columnGap: Dp = 10.dp,
): Int {
  val minCardWidth =
    when (density) {
      ClockGridDensity.AUTO_MAX -> 118.dp
      ClockGridDensity.COMPACT -> 100.dp
      ClockGridDensity.COZY -> 164.dp
    }
  val usableWidth = availableWidth - horizontalPadding
  if (usableWidth <= minCardWidth) return 1
  val cols = ((usableWidth + columnGap) / (minCardWidth + columnGap)).toInt()
  return max(1, cols)
}

data class FullScreenGridSpec(
  val columns: Int,
  val rows: Int,
  val fitsWithoutScroll: Boolean,
)

/**
 * Finds the (columns, rows) arrangement that maximizes the analog clock dial size inside the
 * full-screen [availableWidth] x [availableHeight] container for [clockCount] clocks.
 */
fun calculateOptimalFullScreenGrid(
  availableWidth: Dp,
  availableHeight: Dp,
  clockCount: Int,
  outerPadding: Dp = 12.dp,
  gap: Dp = 10.dp,
): FullScreenGridSpec {
  if (clockCount <= 1) {
    return FullScreenGridSpec(columns = 1, rows = 1, fitsWithoutScroll = true)
  }

  val usableW = (availableWidth - outerPadding * 2).coerceAtLeast(100.dp)
  val usableH = (availableHeight - outerPadding * 2).coerceAtLeast(140.dp)

  val minReadableCellW = 104.dp
  val minReadableCellH = 152.dp
  val chromeW = 24.dp
  val chromeH = 88.dp

  var bestCols = 1
  var bestRows = clockCount
  var bestScore = -1f
  var foundFit = false

  for (cols in 1..clockCount) {
    val rows = (clockCount + cols - 1) / cols
    val cellW = (usableW - gap * (cols - 1)) / cols
    val cellH = (usableH - gap * (rows - 1)) / rows
    if (cellW < minReadableCellW || cellH < minReadableCellH) continue

    foundFit = true
    val dialW = (cellW - chromeW).value.coerceAtLeast(0f)
    val dialH = (cellH - chromeH).value.coerceAtLeast(0f)
    val dialSize = min(dialW, dialH)
    val emptySlots = cols * rows - clockCount
    val score = dialSize - emptySlots * 0.5f

    if (score > bestScore) {
      bestScore = score
      bestCols = cols
      bestRows = rows
    }
  }

  if (foundFit) {
    return FullScreenGridSpec(columns = bestCols, rows = bestRows, fitsWithoutScroll = true)
  }

  val fallbackCols =
    ((usableW + gap) / (minReadableCellW + gap))
      .toInt()
      .coerceAtLeast(1)
      .coerceAtMost(clockCount)
  val fallbackRows = (clockCount + fallbackCols - 1) / fallbackCols
  return FullScreenGridSpec(
    columns = fallbackCols,
    rows = fallbackRows,
    fitsWithoutScroll = false,
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorldClockScreen(viewModel: WorldClockViewModel) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  var showRegionPicker by rememberSaveable { mutableStateOf(false) }
  var showDialCustomize by rememberSaveable { mutableStateOf(false) }
  var inspectedZoneId by rememberSaveable { mutableStateOf<String?>(null) }
  var showSettingsMenu by remember { mutableStateOf(false) }

  val isFullScreen = uiState.isFullScreen
  val keepScreenOn = uiState.preferences.keepScreenOn
  val oledProtected = uiState.preferences.oledDeskProtection

  // Slow periodic pixel-shift (every 45 seconds) when OLED desk protection is enabled
  val densityPx = LocalDensity.current
  val shiftIndex = if (oledProtected) ((uiState.nowMillis / 45_000L) % 8L).toInt() else 0
  val shiftOffsetsDp = remember {
    listOf(0 to 0, 3 to 2, 5 to 0, 3 to -3, 0 to -4, -3 to -2, -5 to 0, -3 to 3)
  }
  val targetDp = shiftOffsetsDp[shiftIndex]
  val animatedPixelShift by
    animateIntOffsetAsState(
      targetValue =
        with(densityPx) {
          IntOffset(targetDp.first.dp.roundToPx(), targetDp.second.dp.roundToPx())
        },
      animationSpec = tween(durationMillis = 800),
      label = "oledPixelShift",
    )

  BackHandler(enabled = isFullScreen) {
    viewModel.setFullScreen(false)
  }

  val selectedZoneSet =
    remember(uiState.preferences.selectedZoneIds) {
      uiState.preferences.selectedZoneIds.toSet()
    }

  Scaffold(
    contentWindowInsets = if (isFullScreen) WindowInsets(0, 0, 0, 0) else WindowInsets.safeDrawing,
    containerColor =
      if (oledProtected && isFullScreen) Color.Black else MaterialTheme.colorScheme.background,
    topBar = {
      if (!isFullScreen) {
        TopAppBar(
          colors =
            TopAppBarDefaults.topAppBarColors(
              containerColor = MaterialTheme.colorScheme.background,
              titleContentColor = MaterialTheme.colorScheme.onBackground,
            ),
          title = {
            Column {
              Text(
                text = stringResource(R.string.world_clocks_title),
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              if (uiState.snapshots.isNotEmpty()) {
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  PhaseSummaryChip(
                    isDay = true,
                    text = stringResource(R.string.day_count_format, uiState.dayCount),
                  )
                  PhaseSummaryChip(
                    isDay = false,
                    text = stringResource(R.string.night_count_format, uiState.nightCount),
                  )
                }
              }
            }
          },
          actions = {
            IconButton(
              onClick = { viewModel.toggleTimeScrubber() },
              modifier = Modifier.testTag("time_scrubber_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Timeline,
                contentDescription = stringResource(R.string.time_scrubber),
                tint =
                  if (uiState.isTimeScrubberVisible) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.onBackground,
              )
            }

            IconButton(
              onClick = { viewModel.toggleKeepScreenOn() },
              modifier = Modifier.testTag("keep_screen_on_button"),
            ) {
              Icon(
                imageVector =
                  if (keepScreenOn) Icons.Rounded.WbIncandescent else Icons.Outlined.WbIncandescent,
                contentDescription = stringResource(R.string.keep_screen_on),
                tint =
                  if (keepScreenOn) DayClockPalette.badgeContent
                  else MaterialTheme.colorScheme.onBackground,
              )
            }

            IconButton(
              onClick = { viewModel.setFullScreen(true) },
              modifier = Modifier.testTag("enter_fullscreen_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Fullscreen,
                contentDescription = stringResource(R.string.enter_fullscreen),
              )
            }

            Box {
              IconButton(
                onClick = { showSettingsMenu = true },
                modifier = Modifier.testTag("display_settings_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Tune,
                  contentDescription = "Display settings",
                )
              }

              DropdownMenu(
                expanded = showSettingsMenu,
                onDismissRequest = { showSettingsMenu = false },
              ) {
                DropdownMenuItem(
                  text = { Text(stringResource(R.string.customize_dial)) },
                  leadingIcon = {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null)
                  },
                  onClick = {
                    showSettingsMenu = false
                    showDialCustomize = true
                  },
                )

                DropdownMenuItem(
                  text = { Text(stringResource(R.string.time_scrubber)) },
                  leadingIcon = {
                    if (uiState.isTimeScrubberVisible) {
                      Icon(Icons.Rounded.Check, contentDescription = null)
                    } else {
                      Icon(Icons.Rounded.Timeline, contentDescription = null)
                    }
                  },
                  onClick = {
                    showSettingsMenu = false
                    viewModel.toggleTimeScrubber()
                  },
                )

                HorizontalDivider()

                DropdownMenuItem(
                  text = { Text(stringResource(R.string.keep_screen_on)) },
                  leadingIcon = {
                    if (keepScreenOn) {
                      Icon(Icons.Rounded.Check, contentDescription = null)
                    } else {
                      Icon(Icons.Outlined.WbIncandescent, contentDescription = null)
                    }
                  },
                  onClick = { viewModel.toggleKeepScreenOn() },
                )

                DropdownMenuItem(
                  text = { Text(stringResource(R.string.oled_desk_mode)) },
                  leadingIcon = {
                    if (oledProtected) {
                      Icon(Icons.Rounded.Check, contentDescription = null)
                    } else {
                      Icon(Icons.Rounded.Bedtime, contentDescription = null)
                    }
                  },
                  onClick = { viewModel.toggleOledDeskProtection() },
                )

                DropdownMenuItem(
                  text = { Text(stringResource(R.string.solar_day_night)) },
                  leadingIcon = {
                    if (uiState.preferences.useSolarDayNight) {
                      Icon(Icons.Rounded.Check, contentDescription = null)
                    } else {
                      Icon(Icons.Rounded.WbSunny, contentDescription = null)
                    }
                  },
                  onClick = {
                    viewModel.setUseSolarDayNight(!uiState.preferences.useSolarDayNight)
                  },
                )

                DropdownMenuItem(
                  text = { Text(stringResource(R.string.enter_fullscreen)) },
                  leadingIcon = {
                    Icon(Icons.Rounded.Fullscreen, contentDescription = null)
                  },
                  onClick = {
                    showSettingsMenu = false
                    viewModel.setFullScreen(true)
                  },
                )

                HorizontalDivider()

                ClockGridDensity.entries.forEach { density ->
                  DropdownMenuItem(
                    text = { Text("${stringResource(R.string.layout_density)}: ${density.label}") },
                    leadingIcon = {
                      if (uiState.preferences.gridDensity == density) {
                        Icon(Icons.Rounded.Check, contentDescription = null)
                      } else {
                        Icon(Icons.Rounded.GridView, contentDescription = null)
                      }
                    },
                    onClick = {
                      viewModel.setGridDensity(density)
                      showSettingsMenu = false
                    },
                  )
                }

                HorizontalDivider()

                DropdownMenuItem(
                  text = { Text(stringResource(R.string.toggle_seconds)) },
                  leadingIcon = {
                    if (uiState.preferences.showSecondsHand) {
                      Icon(Icons.Rounded.Check, contentDescription = null)
                    } else {
                      Icon(Icons.Rounded.Schedule, contentDescription = null)
                    }
                  },
                  onClick = {
                    viewModel.setShowSecondsHand(!uiState.preferences.showSecondsHand)
                  },
                )

                DropdownMenuItem(
                  text = { Text(stringResource(R.string.toggle_digital)) },
                  leadingIcon = {
                    if (uiState.preferences.showDigitalTime) {
                      Icon(Icons.Rounded.Check, contentDescription = null)
                    }
                  },
                  onClick = {
                    viewModel.setShowDigitalTime(!uiState.preferences.showDigitalTime)
                  },
                )

                DropdownMenuItem(
                  text = { Text("24-hour digital format") },
                  leadingIcon = {
                    if (uiState.preferences.use24HourFormat) {
                      Icon(Icons.Rounded.Check, contentDescription = null)
                    }
                  },
                  onClick = {
                    viewModel.setUse24HourFormat(!uiState.preferences.use24HourFormat)
                  },
                )

                HorizontalDivider()

                DropdownMenuItem(
                  text = { Text(stringResource(R.string.reset_defaults)) },
                  leadingIcon = {
                    Icon(Icons.Rounded.Restore, contentDescription = null)
                  },
                  onClick = {
                    viewModel.restoreDefaults()
                    showSettingsMenu = false
                  },
                )
              }
            }
          },
        )
      }
    },
    floatingActionButton = {
      if (!isFullScreen) {
        ExtendedFloatingActionButton(
          onClick = { showRegionPicker = true },
          icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
          text = { Text(stringResource(R.string.add_region)) },
          containerColor = MaterialTheme.colorScheme.primary,
          contentColor = MaterialTheme.colorScheme.onPrimary,
          modifier = Modifier.testTag("add_region_fab"),
        )
      }
    },
  ) { innerPadding ->
    BoxWithConstraints(
      modifier =
        Modifier
          .fillMaxSize()
          .padding(innerPadding)
          .let { mod ->
            if (oledProtected) {
              mod.offset { animatedPixelShift }.alpha(if (isFullScreen) 0.78f else 0.88f)
            } else {
              mod
            }
          },
    ) {
      if (uiState.snapshots.isEmpty()) {
        EmptyClockState(
          onAddRegions = { showRegionPicker = true },
          onRestoreDefaults = { viewModel.restoreDefaults() },
          modifier = Modifier.fillMaxSize().padding(24.dp),
        )
      } else if (isFullScreen) {
        val fullScreenSpec =
          calculateOptimalFullScreenGrid(
            availableWidth = maxWidth,
            availableHeight = maxHeight,
            clockCount = uiState.snapshots.size,
          )

        if (fullScreenSpec.fitsWithoutScroll) {
          FullScreenAdaptiveClockGrid(
            snapshots = uiState.snapshots,
            columns = fullScreenSpec.columns,
            showSecondsHand = uiState.preferences.showSecondsHand,
            showDigitalTime = uiState.preferences.showDigitalTime,
            use24HourFormat = uiState.preferences.use24HourFormat,
            calendarConfig = uiState.preferences.dialCalendarConfig,
            oledDimmed = oledProtected,
            onInspect = { zoneId -> inspectedZoneId = zoneId },
            modifier = Modifier.fillMaxSize(),
          )
        } else {
          LazyVerticalGrid(
            columns = GridCells.Fixed(fullScreenSpec.columns),
            modifier = Modifier.fillMaxSize().testTag("clocks_parallel_grid"),
            contentPadding = PaddingValues(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            items(
              items = uiState.snapshots,
              key = { it.region.zoneId },
            ) { snapshot ->
              ClockRegionCard(
                snapshot = snapshot,
                showSecondsHand = uiState.preferences.showSecondsHand,
                showDigitalTime = uiState.preferences.showDigitalTime,
                use24HourFormat = uiState.preferences.use24HourFormat,
                calendarConfig = uiState.preferences.dialCalendarConfig,
                oledDimmed = oledProtected,
                onClick = { inspectedZoneId = snapshot.region.zoneId },
                modifier = Modifier.fillMaxWidth(),
              )
            }
          }
        }
      } else {
        val maxFitColumns =
          calculateParallelClockColumns(
            availableWidth = maxWidth,
            density = uiState.preferences.gridDensity,
          )
        val columnCount = min(maxFitColumns, uiState.snapshots.size.coerceAtLeast(1))

        Column(modifier = Modifier.fillMaxSize()) {
          // Meeting Time Scrubber Bar (synchronized across all analog dials)
          AnimatedVisibility(visible = uiState.isTimeScrubberVisible) {
            TimeScrubberBar(
              offsetMinutes = uiState.previewOffsetMinutes,
              onOffsetChange = viewModel::setPreviewOffsetMinutes,
              onResetLive = viewModel::resetPreviewOffset,
              onClose = viewModel::toggleTimeScrubber,
            )
          }

          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text =
                "${uiState.preferences.gridDensity.label} · ${
                  stringResource(R.string.parallel_fit_format, columnCount)
                }",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              if (keepScreenOn) {
                StatusPill(
                  icon = Icons.Rounded.WbIncandescent,
                  text = stringResource(R.string.keep_screen_on_short),
                  bg = DayClockPalette.badgeBg,
                  fg = DayClockPalette.badgeContent,
                  onClick = { viewModel.setKeepScreenOn(false) },
                  testTag = "awake_status_pill",
                )
              }

              if (oledProtected) {
                StatusPill(
                  icon = Icons.Rounded.Bedtime,
                  text = "OLED Safe",
                  bg = NightClockPalette.badgeBg,
                  fg = NightClockPalette.badgeContent,
                  onClick = { viewModel.setOledDeskProtection(false) },
                  testTag = "oled_status_pill",
                )
              }

              Text(
                text = "${uiState.snapshots.size} regions",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }

          LazyVerticalGrid(
            columns = GridCells.Fixed(columnCount),
            modifier = Modifier.fillMaxSize().testTag("clocks_parallel_grid"),
            contentPadding =
              PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 92.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            items(
              items = uiState.snapshots,
              key = { it.region.zoneId },
            ) { snapshot ->
              ClockRegionCard(
                snapshot = snapshot,
                showSecondsHand = uiState.preferences.showSecondsHand,
                showDigitalTime = uiState.preferences.showDigitalTime,
                use24HourFormat = uiState.preferences.use24HourFormat,
                calendarConfig = uiState.preferences.dialCalendarConfig,
                oledDimmed = oledProtected,
                onClick = { inspectedZoneId = snapshot.region.zoneId },
                modifier = Modifier.fillMaxWidth(),
              )
            }
          }
        }
      }

      // Floating translucent control pill in Full Screen mode
      AnimatedVisibility(
        visible = isFullScreen,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = Modifier.align(Alignment.TopEnd).padding(top = 14.dp, end = 14.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(50),
          color = MaterialTheme.colorScheme.surface.copy(alpha = 0.86f),
          tonalElevation = 6.dp,
          shadowElevation = 6.dp,
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            IconButton(
              onClick = { viewModel.toggleOledDeskProtection() },
              modifier = Modifier.testTag("fullscreen_oled_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Bedtime,
                contentDescription = stringResource(R.string.oled_desk_mode),
                tint =
                  if (oledProtected) NightClockPalette.badgeContent
                  else MaterialTheme.colorScheme.onSurface,
              )
            }

            IconButton(
              onClick = { viewModel.toggleKeepScreenOn() },
              modifier = Modifier.testTag("fullscreen_keep_awake_button"),
            ) {
              Icon(
                imageVector =
                  if (keepScreenOn) Icons.Rounded.WbIncandescent else Icons.Outlined.WbIncandescent,
                contentDescription = stringResource(R.string.keep_screen_on),
                tint =
                  if (keepScreenOn) DayClockPalette.badgeContent
                  else MaterialTheme.colorScheme.onSurface,
              )
            }

            IconButton(
              onClick = { viewModel.setFullScreen(false) },
              modifier = Modifier.testTag("exit_fullscreen_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.FullscreenExit,
                contentDescription = stringResource(R.string.exit_fullscreen),
                tint = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }
    }
  }

  if (showRegionPicker) {
    RegionPickerSheet(
      selectedZoneIds = selectedZoneSet,
      searchQuery = uiState.searchQuery,
      selectedContinent = uiState.selectedContinent,
      nowMillis = uiState.effectiveMillis,
      use24HourFormat = uiState.preferences.use24HourFormat,
      onSearchQueryChange = viewModel::updateSearchQuery,
      onContinentSelect = viewModel::selectContinent,
      onToggleRegion = viewModel::toggleRegion,
      onDismiss = { showRegionPicker = false },
    )
  }

  if (showDialCustomize) {
    DialCustomizeDialog(
      config = uiState.preferences.dialCalendarConfig,
      showSecondsHand = uiState.preferences.showSecondsHand,
      onUpdateConfig = viewModel::updateDialCalendarConfig,
      onDismiss = { showDialCustomize = false },
    )
  }

  val inspectedIndex =
    inspectedZoneId?.let { id -> uiState.snapshots.indexOfFirst { it.region.zoneId == id } } ?: -1
  if (inspectedIndex >= 0) {
    val inspectedSnapshot = uiState.snapshots[inspectedIndex]
    ClockDetailDialog(
      snapshot = inspectedSnapshot,
      showSecondsHand = uiState.preferences.showSecondsHand,
      use24HourFormat = uiState.preferences.use24HourFormat,
      calendarConfig = uiState.preferences.dialCalendarConfig,
      canMoveEarlier = inspectedIndex > 0,
      canMoveLater = inspectedIndex < uiState.snapshots.lastIndex,
      onRename = { newName -> viewModel.setCustomName(inspectedSnapshot.region.zoneId, newName) },
      onMoveEarlier = { viewModel.moveRegion(inspectedSnapshot.region.zoneId, -1) },
      onMoveLater = { viewModel.moveRegion(inspectedSnapshot.region.zoneId, 1) },
      onRemove = {
        viewModel.removeRegion(inspectedSnapshot.region.zoneId)
        inspectedZoneId = null
      },
      onDismiss = { inspectedZoneId = null },
    )
  }
}

@Composable
private fun TimeScrubberBar(
  offsetMinutes: Int,
  onOffsetChange: (Int) -> Unit,
  onResetLive: () -> Unit,
  onClose: () -> Unit,
) {
  val offsetLabel =
    if (offsetMinutes == 0) {
      stringResource(R.string.time_scrubber_now)
    } else {
      val sign = if (offsetMinutes > 0) "+" else "-"
      val absMin = abs(offsetMinutes)
      val hrs = absMin / 60
      val mins = absMin % 60
      String.format(Locale.US, "%s%dh %02dm", sign, hrs, mins)
    }

  Surface(
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
    shape = RoundedCornerShape(18.dp),
    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Rounded.Timeline,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "${stringResource(R.string.time_scrubber)}: ",
            style = MaterialTheme.typography.labelMedium,
          )
          Text(
            text = offsetLabel,
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
          )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          TextButton(onClick = { onOffsetChange(offsetMinutes - 60) }) {
            Text("-1h")
          }
          TextButton(onClick = { onOffsetChange(offsetMinutes + 60) }) {
            Text("+1h")
          }
          if (offsetMinutes != 0) {
            TextButton(onClick = onResetLive) {
              Text(stringResource(R.string.time_scrubber_now))
            }
          }
          IconButton(onClick = onClose, modifier = Modifier.size(32.dp)) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = stringResource(R.string.close),
              modifier = Modifier.size(16.dp),
            )
          }
        }
      }

      Slider(
        value = offsetMinutes.toFloat(),
        onValueChange = { raw ->
          // Snap to 15-minute increments for easy meeting alignment
          val snapped = (raw / 15f).roundToInt() * 15
          onOffsetChange(snapped)
        },
        valueRange = -720f..720f,
        modifier = Modifier.fillMaxWidth().testTag("time_scrubber_slider"),
      )
    }
  }
}

@Composable
private fun StatusPill(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  text: String,
  bg: Color,
  fg: Color,
  onClick: () -> Unit,
  testTag: String,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(50),
    color = bg,
    modifier = Modifier.testTag(testTag),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = fg,
        modifier = Modifier.size(11.dp),
      )
      Text(
        text = text,
        color = fg,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
      )
    }
  }
}

@Composable
private fun FullScreenAdaptiveClockGrid(
  snapshots: List<ClockSnapshot>,
  columns: Int,
  showSecondsHand: Boolean,
  showDigitalTime: Boolean,
  use24HourFormat: Boolean,
  calendarConfig: DialCalendarConfig,
  oledDimmed: Boolean,
  onInspect: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val rows = remember(snapshots, columns) { snapshots.chunked(columns) }
  Column(
    modifier = modifier.padding(12.dp).testTag("fullscreen_adaptive_grid"),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    rows.forEach { rowItems ->
      Row(
        modifier = Modifier.weight(1f).fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        rowItems.forEach { snapshot ->
          ClockRegionCard(
            snapshot = snapshot,
            showSecondsHand = showSecondsHand,
            showDigitalTime = showDigitalTime,
            use24HourFormat = use24HourFormat,
            expandToFill = true,
            calendarConfig = calendarConfig,
            oledDimmed = oledDimmed,
            onClick = { onInspect(snapshot.region.zoneId) },
            modifier = Modifier.weight(1f).fillMaxHeight(),
          )
        }
      }
    }
  }
}

@Composable
private fun PhaseSummaryChip(isDay: Boolean, text: String) {
  Surface(
    color = if (isDay) DayClockPalette.badgeBg else NightClockPalette.badgeBg,
    shape = RoundedCornerShape(50),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Icon(
        imageVector = if (isDay) Icons.Rounded.WbSunny else Icons.Rounded.NightsStay,
        contentDescription = null,
        tint = if (isDay) DayClockPalette.badgeContent else NightClockPalette.badgeContent,
        modifier = Modifier.size(11.dp),
      )
      Text(
        text = text,
        color = if (isDay) DayClockPalette.badgeContent else NightClockPalette.badgeContent,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
      )
    }
  }
}

@Composable
private fun EmptyClockState(
  onAddRegions: () -> Unit,
  onRestoreDefaults: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier,
    verticalArrangement = Arrangement.Center,
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Surface(
      shape = RoundedCornerShape(28.dp),
      color = MaterialTheme.colorScheme.primaryContainer,
      modifier = Modifier.size(80.dp),
    ) {
      Icon(
        imageVector = Icons.Rounded.Public,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(20.dp),
      )
    }
    Spacer(modifier = Modifier.height(16.dp))
    Text(
      text = stringResource(R.string.no_clocks_title),
      style = MaterialTheme.typography.titleLarge,
      textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
      text = stringResource(R.string.no_clocks_subtitle),
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(20.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
      Button(
        onClick = onAddRegions,
        modifier = Modifier.testTag("empty_add_regions_button"),
      ) {
        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(stringResource(R.string.add_region))
      }
      Button(
        onClick = onRestoreDefaults,
        modifier = Modifier.testTag("empty_restore_defaults_button"),
      ) {
        Text(stringResource(R.string.reset_defaults))
      }
    }
  }
}
