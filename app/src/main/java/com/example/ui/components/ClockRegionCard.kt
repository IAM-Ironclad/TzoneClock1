package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ClockSnapshot
import com.example.model.DialCalendarConfig
import com.example.ui.theme.DayClockPalette
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NightClockPalette

@Composable
fun ClockRegionCard(
  snapshot: ClockSnapshot,
  showSecondsHand: Boolean,
  showDigitalTime: Boolean,
  use24HourFormat: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  expandToFill: Boolean = false,
  calendarConfig: DialCalendarConfig = DialCalendarConfig(),
  oledDimmed: Boolean = false,
) {
  val isDay = snapshot.isDaytime

  val cardBg by
    animateColorAsState(
      targetValue = if (isDay) DayClockPalette.cardContainer else NightClockPalette.cardContainer,
      animationSpec = tween(350),
      label = "cardBg",
    )
  val cardBorder by
    animateColorAsState(
      targetValue = if (isDay) DayClockPalette.cardBorder else NightClockPalette.cardBorder,
      animationSpec = tween(350),
      label = "cardBorder",
    )
  val titleColor by
    animateColorAsState(
      targetValue = if (isDay) DayClockPalette.titleText else NightClockPalette.titleText,
      animationSpec = tween(350),
      label = "titleColor",
    )
  val subtitleColor by
    animateColorAsState(
      targetValue = if (isDay) DayClockPalette.subtitleText else NightClockPalette.subtitleText,
      animationSpec = tween(350),
      label = "subtitleColor",
    )
  val badgeBg by
    animateColorAsState(
      targetValue = if (isDay) DayClockPalette.badgeBg else NightClockPalette.badgeBg,
      animationSpec = tween(350),
      label = "badgeBg",
    )
  val badgeContent by
    animateColorAsState(
      targetValue = if (isDay) DayClockPalette.badgeContent else NightClockPalette.badgeContent,
      animationSpec = tween(350),
      label = "badgeContent",
    )

  val digitalText = if (use24HourFormat) snapshot.formattedDigital24 else snapshot.formattedDigital12
  val phaseLabel =
    if (isDay) stringResource(R.string.day_label) else stringResource(R.string.night_label)

  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(if (expandToFill) 26.dp else 22.dp),
    color = cardBg,
    border = BorderStroke(1.dp, cardBorder),
    tonalElevation = if (isDay) 1.dp else 4.dp,
    shadowElevation = if (isDay) 2.dp else 4.dp,
    modifier = modifier.testTag("clock_card_${snapshot.region.zoneId}"),
  ) {
    BoxWithConstraints(
      modifier = if (expandToFill) Modifier.fillMaxSize() else Modifier.fillMaxWidth(),
    ) {
      val isCompactCard = maxWidth < 134.dp || (expandToFill && maxHeight < 185.dp)
      val isSpaciousCard = expandToFill && maxWidth >= 240.dp && maxHeight >= 280.dp
      val outerPad =
        when {
          isCompactCard -> 10.dp
          isSpaciousCard -> 18.dp
          else -> 14.dp
        }

      Column(
        modifier =
          (if (expandToFill) Modifier.fillMaxSize() else Modifier.fillMaxWidth())
            .padding(outerPad),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        // Top row: Day/Night badge + offset/Local (kept left-aligned in fullscreen so top-end controls stay unobstructed)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement =
            if (expandToFill) Arrangement.spacedBy(8.dp) else Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(
            color = badgeBg,
            shape = RoundedCornerShape(50),
          ) {
            Row(
              modifier =
                Modifier.padding(
                  horizontal = if (isCompactCard) 6.dp else 8.dp,
                  vertical = 3.dp,
                ),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = if (isDay) Icons.Rounded.WbSunny else Icons.Rounded.NightsStay,
                contentDescription = phaseLabel,
                tint = badgeContent,
                modifier = Modifier.size(if (isCompactCard) 11.dp else 13.dp),
              )
              Text(
                text = phaseLabel,
                color = badgeContent,
                style =
                  MaterialTheme.typography.labelSmall.copy(
                    fontSize = if (isCompactCard) 10.sp else 11.sp,
                    fontWeight = FontWeight.SemiBold,
                  ),
                maxLines = 1,
              )
            }
          }

          if (snapshot.isLocalZone) {
            Surface(
              color = MaterialTheme.colorScheme.primary.copy(alpha = if (isDay) 0.12f else 0.24f),
              shape = RoundedCornerShape(50),
            ) {
              Text(
                text = stringResource(R.string.local_badge),
                color = if (isDay) MaterialTheme.colorScheme.primary else badgeContent,
                style =
                  MaterialTheme.typography.labelSmall.copy(
                    fontSize = if (isCompactCard) 9.sp else 10.sp,
                    fontWeight = FontWeight.SemiBold,
                  ),
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                maxLines = 1,
              )
            }
          } else if (!isCompactCard) {
            Text(
              text = snapshot.offsetFromLocalText,
              color = subtitleColor,
              style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        Spacer(modifier = Modifier.height(if (isCompactCard) 6.dp else 10.dp))

        // Analog Clock Face: expands to the maximum square that fits in fullscreen mode
        if (expandToFill) {
          BoxWithConstraints(
            modifier =
              Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = if (isCompactCard) 2.dp else 4.dp),
            contentAlignment = Alignment.Center,
          ) {
            val dialSize = min(maxWidth, maxHeight)
            AnalogClockFace(
              hour12 = snapshot.hour12,
              minute = snapshot.minute,
              second = snapshot.second,
              isDaytime = isDay,
              showSecondsHand = showSecondsHand,
              clockDescription =
                "${snapshot.displayTitle} (${snapshot.region.city}) clock: $digitalText, $phaseLabel, ${snapshot.dayRelation}",
              dayOfWeekShort = snapshot.dayOfWeekShort,
              dayOfMonth = snapshot.dayOfMonth,
              monthShort = snapshot.monthShort,
              calendarConfig = calendarConfig,
              oledDimmed = oledDimmed,
              modifier = Modifier.size(dialSize),
            )
          }
        } else {
          Box(
            modifier =
              Modifier
                .fillMaxWidth()
                .padding(horizontal = if (isCompactCard) 2.dp else 4.dp),
            contentAlignment = Alignment.Center,
          ) {
            AnalogClockFace(
              hour12 = snapshot.hour12,
              minute = snapshot.minute,
              second = snapshot.second,
              isDaytime = isDay,
              showSecondsHand = showSecondsHand,
              clockDescription =
                "${snapshot.displayTitle} (${snapshot.region.city}) clock: $digitalText, $phaseLabel, ${snapshot.dayRelation}",
              dayOfWeekShort = snapshot.dayOfWeekShort,
              dayOfMonth = snapshot.dayOfMonth,
              monthShort = snapshot.monthShort,
              calendarConfig = calendarConfig,
              oledDimmed = oledDimmed,
              modifier = Modifier.fillMaxWidth(),
            )
          }
        }

        Spacer(modifier = Modifier.height(if (isCompactCard) 6.dp else 10.dp))

        // Custom Name or City Name
        Text(
          text = snapshot.displayTitle,
          color = titleColor,
          style =
            MaterialTheme.typography.titleMedium.copy(
              fontSize =
                when {
                  isSpaciousCard -> 20.sp
                  isCompactCard -> 13.sp
                  else -> 15.sp
                },
              fontWeight = FontWeight.SemiBold,
            ),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          textAlign = TextAlign.Center,
        )

        // Digital Time & Day relation
        if (showDigitalTime) {
          Spacer(modifier = Modifier.height(2.dp))
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
          ) {
            Text(
              text = digitalText,
              color = if (isDay) DayClockPalette.hourHand else badgeContent,
              fontFamily = JetBrainsMonoFamily,
              fontWeight = FontWeight.Medium,
              fontSize =
                when {
                  isSpaciousCard -> 16.sp
                  isCompactCard -> 11.sp
                  else -> 13.sp
                },
              maxLines = 1,
            )
            if (!isCompactCard && snapshot.dayRelation != "Today") {
              Spacer(modifier = Modifier.width(5.dp))
              Text(
                text = "· ${snapshot.dayRelation}",
                color = subtitleColor,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = if (isSpaciousCard) 12.sp else 10.sp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }

        if (isCompactCard && !snapshot.isLocalZone) {
          Spacer(modifier = Modifier.height(1.dp))
          Text(
            text =
              if (snapshot.customName != null) {
                "${snapshot.region.city} · ${snapshot.offsetFromLocalText}"
              } else {
                snapshot.offsetFromLocalText
              },
            color = subtitleColor,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        } else if (isCompactCard && snapshot.customName != null) {
          Spacer(modifier = Modifier.height(1.dp))
          Text(
            text = snapshot.region.city,
            color = subtitleColor,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        } else if (!isCompactCard) {
          Spacer(modifier = Modifier.height(1.dp))
          Text(
            text =
              if (snapshot.customName != null) {
                "${snapshot.region.city} · ${snapshot.utcOffsetText}"
              } else {
                "${snapshot.region.countryOrArea} · ${snapshot.utcOffsetText}"
              },
            color = subtitleColor,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = if (isSpaciousCard) 12.sp else 10.5.sp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
          )
        }
      }
    }
  }
}
