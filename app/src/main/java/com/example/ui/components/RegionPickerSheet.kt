package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.RegionCatalog
import com.example.model.WorldContinent
import com.example.model.WorldRegion
import com.example.ui.theme.DayClockPalette
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NightClockPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegionPickerSheet(
  selectedZoneIds: Set<String>,
  searchQuery: String,
  selectedContinent: WorldContinent,
  nowMillis: Long,
  use24HourFormat: Boolean,
  onSearchQueryChange: (String) -> Unit,
  onContinentSelect: (WorldContinent) -> Unit,
  onToggleRegion: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  val filteredRegions =
    remember(searchQuery, selectedContinent) {
      val query = searchQuery.trim().lowercase()
      RegionCatalog.allSearchableRegions.filter { region ->
        val matchesContinent =
          selectedContinent == WorldContinent.ALL || region.continent == selectedContinent
        val matchesQuery =
          query.isEmpty() ||
            region.city.lowercase().contains(query) ||
            region.countryOrArea.lowercase().contains(query) ||
            region.zoneId.lowercase().contains(query) ||
            region.searchAliases.lowercase().contains(query)
        matchesContinent && matchesQuery
      }
    }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .fillMaxHeight(0.88f)
          .navigationBarsPadding()
          .imePadding()
    ) {
      // Header
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text(
            text = stringResource(R.string.manage_regions),
            style = MaterialTheme.typography.titleLarge,
          )
          Text(
            text = stringResource(R.string.selected_count_format, selectedZoneIds.size),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        TextButton(
          onClick = onDismiss,
          modifier = Modifier.testTag("close_region_picker_button"),
        ) {
          Text(stringResource(R.string.close))
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Search Input
      OutlinedTextField(
        value = searchQuery,
        onValueChange = onSearchQueryChange,
        placeholder = {
          Text(
            text = stringResource(R.string.search_regions_hint),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        },
        leadingIcon = {
          Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
          )
        },
        trailingIcon = {
          if (searchQuery.isNotEmpty()) {
            IconButton(onClick = { onSearchQueryChange("") }) {
              Icon(
                imageVector = Icons.Rounded.Clear,
                contentDescription = "Clear search",
              )
            }
          }
        },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        modifier =
          Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .testTag("region_search_input"),
      )

      Spacer(modifier = Modifier.height(10.dp))

      // Continent Filter Chips
      LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        items(WorldContinent.entries) { continent ->
          FilterChip(
            selected = continent == selectedContinent,
            onClick = { onContinentSelect(continent) },
            label = { Text(continent.label) },
            modifier = Modifier.testTag("continent_chip_${continent.name}"),
          )
        }
      }

      Spacer(modifier = Modifier.height(8.dp))
      HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

      // Region List
      LazyColumn(
        modifier = Modifier.weight(1f),
        contentPadding = PaddingValues(vertical = 8.dp),
      ) {
        items(
          items = filteredRegions,
          key = { it.zoneId },
        ) { region ->
          val isSelected = region.zoneId in selectedZoneIds
          RegionPickerRow(
            region = region,
            isSelected = isSelected,
            nowMillis = nowMillis,
            use24HourFormat = use24HourFormat,
            onToggle = { onToggleRegion(region.zoneId) },
          )
        }
      }
    }
  }
}

@Composable
private fun RegionPickerRow(
  region: WorldRegion,
  isSelected: Boolean,
  nowMillis: Long,
  use24HourFormat: Boolean,
  onToggle: () -> Unit,
) {
  val snapshot =
    remember(region.zoneId, nowMillis / 60_000L, use24HourFormat) {
      RegionCatalog.computeClockSnapshot(
        region = region,
        nowMillis = nowMillis,
        use24HourFormat = use24HourFormat,
      )
    }
  val isDay = snapshot.isDaytime
  val timeText = if (use24HourFormat) snapshot.formattedDigital24 else snapshot.formattedDigital12

  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .clickable(onClick = onToggle)
        .padding(horizontal = 20.dp, vertical = 12.dp)
        .testTag("region_row_${region.zoneId}"),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    // Day/Night status circle
    Surface(
      shape = RoundedCornerShape(12.dp),
      color = if (isDay) DayClockPalette.badgeBg else NightClockPalette.badgeBg,
      modifier = Modifier.size(38.dp),
    ) {
      Icon(
        imageVector = if (isDay) Icons.Rounded.WbSunny else Icons.Rounded.NightsStay,
        contentDescription =
          if (isDay) stringResource(R.string.day_label) else stringResource(R.string.night_label),
        tint = if (isDay) DayClockPalette.badgeContent else NightClockPalette.badgeContent,
        modifier = Modifier.padding(9.dp),
      )
    }

    Spacer(modifier = Modifier.width(12.dp))

    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = region.city,
        style = MaterialTheme.typography.titleMedium,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = "${region.countryOrArea} · ${snapshot.utcOffsetText}",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }

    Spacer(modifier = Modifier.width(12.dp))

    Column(horizontalAlignment = Alignment.End) {
      Text(
        text = timeText,
        fontFamily = JetBrainsMonoFamily,
        fontWeight = FontWeight.Medium,
        style = MaterialTheme.typography.bodyMedium,
      )
      Text(
        text = snapshot.offsetFromLocalText,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }

    Spacer(modifier = Modifier.width(10.dp))

    Icon(
      imageVector =
        if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
      contentDescription = if (isSelected) "Selected" else "Not selected",
      tint =
        if (isSelected) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
      modifier = Modifier.size(26.dp),
    )
  }
}
