package com.example.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.model.ClockSnapshot
import com.example.model.DialCalendarConfig
import com.example.ui.theme.DayClockPalette
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NightClockPalette
import java.util.Locale

@Composable
fun ClockDetailDialog(
  snapshot: ClockSnapshot,
  showSecondsHand: Boolean,
  use24HourFormat: Boolean,
  calendarConfig: DialCalendarConfig,
  canMoveEarlier: Boolean,
  canMoveLater: Boolean,
  onRename: (String) -> Unit,
  onMoveEarlier: () -> Unit,
  onMoveLater: () -> Unit,
  onRemove: () -> Unit,
  onDismiss: () -> Unit,
) {
  val isDay = snapshot.isDaytime
  val containerBg = if (isDay) DayClockPalette.cardContainer else NightClockPalette.cardContainer
  val containerBorder = if (isDay) DayClockPalette.cardBorder else NightClockPalette.cardBorder
  val titleColor = if (isDay) DayClockPalette.titleText else NightClockPalette.titleText
  val subtitleColor = if (isDay) DayClockPalette.subtitleText else NightClockPalette.subtitleText
  val badgeBg = if (isDay) DayClockPalette.badgeBg else NightClockPalette.badgeBg
  val badgeContent = if (isDay) DayClockPalette.badgeContent else NightClockPalette.badgeContent
  val phaseLabel =
    if (isDay) stringResource(R.string.day_label) else stringResource(R.string.night_label)

  var isEditingName by rememberSaveable(snapshot.region.zoneId) { mutableStateOf(false) }
  var draftName by
    rememberSaveable(snapshot.region.zoneId, snapshot.customName) {
      mutableStateOf(snapshot.customName ?: "")
    }

  val digitalWithSeconds =
    if (use24HourFormat) {
      String.format(
        Locale.US,
        "%02d:%02d:%02d",
        snapshot.hour24,
        snapshot.minute,
        snapshot.second,
      )
    } else {
      val hr12 = if (snapshot.hour12 == 0) 12 else snapshot.hour12
      val amPm = if (snapshot.hour24 < 12) "AM" else "PM"
      String.format(
        Locale.US,
        "%d:%02d:%02d %s",
        hr12,
        snapshot.minute,
        snapshot.second,
        amPm,
      )
    }

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(28.dp),
      color = containerBg,
      border = BorderStroke(1.dp, containerBorder),
      tonalElevation = 6.dp,
      modifier = Modifier.fillMaxWidth().widthIn(max = 400.dp),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        // Phase + Zone Badge Row
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(color = badgeBg, shape = RoundedCornerShape(50)) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              Icon(
                imageVector = if (isDay) Icons.Rounded.WbSunny else Icons.Rounded.NightsStay,
                contentDescription = phaseLabel,
                tint = badgeContent,
                modifier = Modifier.size(15.dp),
              )
              Text(
                text = phaseLabel,
                color = badgeContent,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
              )
            }
          }

          Text(
            text = snapshot.utcOffsetText,
            color = subtitleColor,
            fontFamily = JetBrainsMonoFamily,
            fontSize = 12.sp,
          )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Box(
          modifier = Modifier.size(204.dp),
          contentAlignment = Alignment.Center,
        ) {
          AnalogClockFace(
            hour12 = snapshot.hour12,
            minute = snapshot.minute,
            second = snapshot.second,
            isDaytime = isDay,
            showSecondsHand = showSecondsHand,
            clockDescription = "${snapshot.displayTitle} enlarged analog clock",
            dayOfWeekShort = snapshot.dayOfWeekShort,
            dayOfMonth = snapshot.dayOfMonth,
            monthShort = snapshot.monthShort,
            calendarConfig = calendarConfig,
            modifier = Modifier.fillMaxWidth(),
          )
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (isEditingName) {
          OutlinedTextField(
            value = draftName,
            onValueChange = { if (it.length <= 40) draftName = it },
            label = { Text(stringResource(R.string.rename_clock)) },
            placeholder = { Text(stringResource(R.string.clock_name_hint)) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedTextColor = titleColor,
                unfocusedTextColor = titleColor,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = containerBorder,
                focusedLabelColor = MaterialTheme.colorScheme.primary,
                unfocusedLabelColor = subtitleColor,
              ),
            modifier = Modifier.fillMaxWidth().testTag("rename_clock_input"),
          )

          Spacer(modifier = Modifier.height(6.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            if (!snapshot.customName.isNullOrBlank()) {
              TextButton(
                onClick = {
                  onRename("")
                  draftName = ""
                  isEditingName = false
                },
                modifier = Modifier.testTag("reset_clock_name_button"),
              ) {
                Text(stringResource(R.string.reset_name), color = subtitleColor)
              }
            }

            TextButton(
              onClick = {
                draftName = snapshot.customName ?: ""
                isEditingName = false
              },
            ) {
              Text(stringResource(R.string.cancel), color = subtitleColor)
            }

            TextButton(
              onClick = {
                onRename(draftName)
                isEditingName = false
              },
              modifier = Modifier.testTag("save_clock_name_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = titleColor,
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(stringResource(R.string.save), color = titleColor)
            }
          }
        } else {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = snapshot.displayTitle,
              color = titleColor,
              style = MaterialTheme.typography.headlineMedium,
              textAlign = TextAlign.Center,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f, fill = false),
            )
            IconButton(
              onClick = { isEditingName = true },
              modifier = Modifier.testTag("rename_clock_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Edit,
                contentDescription = stringResource(R.string.rename_clock),
                tint = subtitleColor,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }

        Text(
          text =
            if (snapshot.customName != null) {
              "${snapshot.region.city}, ${snapshot.region.countryOrArea} · ${snapshot.region.zoneId}"
            } else {
              "${snapshot.region.countryOrArea} · ${snapshot.region.zoneId}"
            },
          color = subtitleColor,
          style = MaterialTheme.typography.bodyMedium,
          textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
          text = digitalWithSeconds,
          color = if (isDay) DayClockPalette.hourHand else badgeContent,
          fontFamily = JetBrainsMonoFamily,
          fontWeight = FontWeight.SemiBold,
          fontSize = 22.sp,
        )
        Text(
          text = "${snapshot.shortDate} · ${snapshot.dayRelation} (${snapshot.offsetFromLocalText})",
          color = subtitleColor,
          style = MaterialTheme.typography.bodyMedium,
          textAlign = TextAlign.Center,
        )

        if (snapshot.sunriseText != null && snapshot.sunsetText != null) {
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "Sunrise ${snapshot.sunriseText} · Sunset ${snapshot.sunsetText}",
            color = subtitleColor,
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center,
          )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Reorder Controls
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedButton(
            onClick = onMoveEarlier,
            enabled = canMoveEarlier,
            modifier = Modifier.weight(1f).testTag("move_earlier_button"),
            border = BorderStroke(1.dp, containerBorder),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
              tint = if (canMoveEarlier) titleColor else subtitleColor.copy(alpha = 0.4f),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = stringResource(R.string.move_earlier),
              color = if (canMoveEarlier) titleColor else subtitleColor.copy(alpha = 0.4f),
              maxLines = 1,
            )
          }

          OutlinedButton(
            onClick = onMoveLater,
            enabled = canMoveLater,
            modifier = Modifier.weight(1f).testTag("move_later_button"),
            border = BorderStroke(1.dp, containerBorder),
          ) {
            Text(
              text = stringResource(R.string.move_later),
              color = if (canMoveLater) titleColor else subtitleColor.copy(alpha = 0.4f),
              maxLines = 1,
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
              tint = if (canMoveLater) titleColor else subtitleColor.copy(alpha = 0.4f),
            )
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          TextButton(
            onClick = onRemove,
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
            modifier = Modifier.testTag("remove_region_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.DeleteOutline,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.remove_region))
          }

          TextButton(
            onClick = onDismiss,
            modifier = Modifier.testTag("close_detail_button"),
          ) {
            Text(stringResource(R.string.close), color = titleColor)
          }
        }
      }
    }
  }
}
