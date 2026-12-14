package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.model.DialCalendarConfig
import com.example.model.DialSlot
import java.util.Calendar

@Composable
fun DialCustomizeDialog(
  config: DialCalendarConfig,
  showSecondsHand: Boolean,
  onUpdateConfig: (DialCalendarConfig) -> Unit,
  onDismiss: () -> Unit,
) {
  val previewCal = Calendar.getInstance()
  val previewHour12 = previewCal.get(Calendar.HOUR)
  val previewMinute = previewCal.get(Calendar.MINUTE)
  val previewSecond = previewCal.get(Calendar.SECOND)
  val previewDayOfMonth = previewCal.get(Calendar.DAY_OF_MONTH)

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(28.dp),
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 6.dp,
      modifier = Modifier.fillMaxWidth().widthIn(max = 420.dp),
    ) {
      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Text(
          text = stringResource(R.string.dial_calendar_title),
          style = MaterialTheme.typography.titleLarge,
        )
        Text(
          text = stringResource(R.string.dial_calendar_subtitle),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Live Watch Preview
        Box(modifier = Modifier.size(164.dp), contentAlignment = Alignment.Center) {
          AnalogClockFace(
            hour12 = previewHour12,
            minute = previewMinute,
            second = previewSecond,
            isDaytime = true,
            showSecondsHand = showSecondsHand,
            clockDescription = "Dial calendar preview",
            dayOfWeekShort = "MON",
            dayOfMonth = previewDayOfMonth,
            monthShort = "DEC",
            calendarConfig = config,
            modifier = Modifier.fillMaxWidth(),
          )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Quick Presets
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          FilterChip(
            selected =
              config.showDay &&
                config.showDate &&
                config.showMonth &&
                config.daySlot == DialSlot.LEFT &&
                config.dateSlot == DialSlot.RIGHT &&
                config.monthSlot == DialSlot.BOTTOM,
            onClick = {
              onUpdateConfig(
                DialCalendarConfig(
                  showDay = true,
                  showDate = true,
                  showMonth = true,
                  daySlot = DialSlot.LEFT,
                  dateSlot = DialSlot.RIGHT,
                  monthSlot = DialSlot.BOTTOM,
                )
              )
            },
            label = { Text("9 / 3 / 6") },
            modifier = Modifier.weight(1f),
          )
          FilterChip(
            selected =
              config.showDay &&
                config.showDate &&
                !config.showMonth &&
                config.daySlot == DialSlot.RIGHT &&
                config.dateSlot == DialSlot.RIGHT,
            onClick = {
              onUpdateConfig(
                config.copy(
                  showDay = true,
                  showDate = true,
                  showMonth = false,
                  daySlot = DialSlot.RIGHT,
                  dateSlot = DialSlot.RIGHT,
                )
              )
            },
            label = { Text("Day-Date @ 3") },
            modifier = Modifier.weight(1f),
          )
        }

        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
        Spacer(modifier = Modifier.height(10.dp))

        CalendarFieldRow(
          title = stringResource(R.string.dial_field_day),
          example = "MON",
          enabled = config.showDay,
          selectedSlot = config.daySlot,
          onToggle = { onUpdateConfig(config.copy(showDay = it)) },
          onSelectSlot = { onUpdateConfig(config.copy(daySlot = it)) },
          testTagPrefix = "dial_day",
        )

        Spacer(modifier = Modifier.height(10.dp))

        CalendarFieldRow(
          title = stringResource(R.string.dial_field_date),
          example = "14",
          enabled = config.showDate,
          selectedSlot = config.dateSlot,
          onToggle = { onUpdateConfig(config.copy(showDate = it)) },
          onSelectSlot = { onUpdateConfig(config.copy(dateSlot = it)) },
          testTagPrefix = "dial_date",
        )

        Spacer(modifier = Modifier.height(10.dp))

        CalendarFieldRow(
          title = stringResource(R.string.dial_field_month),
          example = "DEC",
          enabled = config.showMonth,
          selectedSlot = config.monthSlot,
          onToggle = { onUpdateConfig(config.copy(showMonth = it)) },
          onSelectSlot = { onUpdateConfig(config.copy(monthSlot = it)) },
          testTagPrefix = "dial_month",
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.End,
        ) {
          TextButton(
            onClick = onDismiss,
            modifier = Modifier.testTag("close_dial_customize_button"),
          ) {
            Text(stringResource(R.string.close))
          }
        }
      }
    }
  }
}

@Composable
private fun CalendarFieldRow(
  title: String,
  example: String,
  enabled: Boolean,
  selectedSlot: DialSlot,
  onToggle: (Boolean) -> Unit,
  onSelectSlot: (DialSlot) -> Unit,
  testTagPrefix: String,
) {
  Column(modifier = Modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column {
        Text(
          text = "$title ($example)",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.SemiBold,
        )
        Text(
          text =
            if (enabled) "Position: ${selectedSlot.clockPositionLabel}"
            else "Hidden on dial",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Switch(
        checked = enabled,
        onCheckedChange = onToggle,
        modifier = Modifier.testTag("${testTagPrefix}_switch"),
      )
    }

    if (enabled) {
      Spacer(modifier = Modifier.height(4.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        val slots =
          listOf(
            DialSlot.TOP to "12",
            DialSlot.RIGHT to "3",
            DialSlot.BOTTOM to "6",
            DialSlot.LEFT to "9",
          )
        slots.forEach { (slot, label) ->
          FilterChip(
            selected = selectedSlot == slot,
            onClick = { onSelectSlot(slot) },
            label = { Text(label) },
            modifier = Modifier.weight(1f).testTag("${testTagPrefix}_slot_${slot.name}"),
          )
        }
      }
    }
  }
}
