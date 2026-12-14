package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// App Editorial Palette
val SlateInk = Color(0xFF0F172A)
val SlateSecondary = Color(0xFF475569)
val PaperCanvas = Color(0xFFF3F5F9)
val PureSurface = Color(0xFFFFFFFF)
val SoftBorder = Color(0xFFE2E8F0)

val DeepNightCanvas = Color(0xFF090E1A)
val NightSurface = Color(0xFF11192B)
val NightSurfaceElevated = Color(0xFF1A253D)
val NightTextPrimary = Color(0xFFF1F5F9)
val NightTextSecondary = Color(0xFF94A3B8)

// Brand Accents
val MeridianBlue = Color(0xFF2563EB)
val MeridianBlueLight = Color(0xFF60A5FA)
val SunGold = Color(0xFFD97706)
val SunAmberBg = Color(0xFFFEF3C7)
val SunAmberText = Color(0xFF92400E)
val MoonIndigoBg = Color(0xFF1E2B4A)
val MoonSilverText = Color(0xFFBAE6FD)

// Daytime Analog Clock Face Palette (matches reference dial)
object DayClockPalette {
  val dialCenter = Color(0xFFFFFFFF)
  val dialEdge = Color(0xFFF8FAFC)
  val dialBorder = Color(0xFFDCE2EC)
  val cardContainer = Color(0xFFFFFFFF)
  val cardBorder = Color(0xFFE2E8F0)
  val hourTick = Color(0xFF111318)
  val minuteTick = Color(0xFF525A68)
  val numerals = Color(0xFF111318)
  val hourHand = Color(0xFF111318)
  val minuteHand = Color(0xFF111318)
  val secondHand = Color(0xFF272C36)
  val pinHighlight = Color(0xFFE5E7EB)
  val pinMid = Color(0xFF9CA3AF)
  val pinShadow = Color(0xFF4B5563)
  val pinOutline = Color(0xFF1F2937)
  val titleText = Color(0xFF0F172A)
  val subtitleText = Color(0xFF64748B)
  val badgeBg = Color(0xFFFEF3C7)
  val badgeContent = Color(0xFFB45309)
}

// Nighttime Analog Clock Face Palette (high-contrast nocturnal dial)
object NightClockPalette {
  val dialCenter = Color(0xFF131D33)
  val dialEdge = Color(0xFF0A101E)
  val dialBorder = Color(0xFF283857)
  val cardContainer = Color(0xFF0F172A)
  val cardBorder = Color(0xFF233252)
  val hourTick = Color(0xFFF1F5F9)
  val minuteTick = Color(0xFF64748B)
  val numerals = Color(0xFFF8FAFC)
  val hourHand = Color(0xFFF8FAFC)
  val minuteHand = Color(0xFFF8FAFC)
  val secondHand = Color(0xFF93C5FD)
  val pinHighlight = Color(0xFFDCE3EE)
  val pinMid = Color(0xFF7B879B)
  val pinShadow = Color(0xFF334155)
  val pinOutline = Color(0xFF0F172A)
  val titleText = Color(0xFFF8FAFC)
  val subtitleText = Color(0xFF94A3B8)
  val badgeBg = Color(0xFF1E2D4F)
  val badgeContent = Color(0xFF93C5FD)
}
