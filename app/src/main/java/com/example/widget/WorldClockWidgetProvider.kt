package com.example.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Bundle
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.ClockPreferencesRepository
import com.example.data.RegionCatalog
import com.example.model.ClockPreferences
import com.example.ui.components.DialCanvasRenderer
import java.util.TimeZone
import kotlin.math.min
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class WorldClockWidgetProvider : AppWidgetProvider() {

  override fun onUpdate(
    context: Context,
    appWidgetManager: AppWidgetManager,
    appWidgetIds: IntArray,
  ) {
    val pendingResult = goAsync()
    CoroutineScope(Dispatchers.Default).launch {
      try {
        val prefs = readPreferencesSafe(context)
        appWidgetIds.forEach { id ->
          val options = appWidgetManager.getAppWidgetOptions(id)
          updateSingleWidget(context, appWidgetManager, id, options, prefs)
        }
        scheduleNextMinuteTick(context)
      } finally {
        pendingResult.finish()
      }
    }
  }

  override fun onAppWidgetOptionsChanged(
    context: Context,
    appWidgetManager: AppWidgetManager,
    appWidgetId: Int,
    newOptions: Bundle,
  ) {
    val pendingResult = goAsync()
    CoroutineScope(Dispatchers.Default).launch {
      try {
        val prefs = readPreferencesSafe(context)
        updateSingleWidget(context, appWidgetManager, appWidgetId, newOptions, prefs)
      } finally {
        pendingResult.finish()
      }
    }
  }

  override fun onDeleted(context: Context, appWidgetIds: IntArray) {
    val sp = context.getSharedPreferences(WIDGET_PREFS, Context.MODE_PRIVATE).edit()
    appWidgetIds.forEach { id -> sp.remove(KEY_PREFIX + id) }
    sp.apply()
  }

  override fun onDisabled(context: Context) {
    cancelMinuteTick(context)
  }

  override fun onReceive(context: Context, intent: Intent) {
    super.onReceive(context, intent)
    when (intent.action) {
      ACTION_WIDGET_TICK,
      Intent.ACTION_TIME_CHANGED,
      Intent.ACTION_TIMEZONE_CHANGED,
      Intent.ACTION_DATE_CHANGED -> {
        val manager = AppWidgetManager.getInstance(context)
        val ids = manager.getAppWidgetIds(ComponentName(context, WorldClockWidgetProvider::class.java))
        if (ids.isNotEmpty()) {
          onUpdate(context, manager, ids)
        }
      }
    }
  }

  companion object {
    const val ACTION_WIDGET_TICK = "com.example.widget.ACTION_WIDGET_TICK"
    private const val WIDGET_PREFS = "meridian_widget_prefs"
    private const val KEY_PREFIX = "widget_zone_"

    fun refreshAllWidgets(context: Context) {
      val manager = AppWidgetManager.getInstance(context)
      val ids = manager.getAppWidgetIds(ComponentName(context, WorldClockWidgetProvider::class.java))
      if (ids.isNotEmpty()) {
        val intent =
          Intent(context, WorldClockWidgetProvider::class.java).apply {
            action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
          }
        context.sendBroadcast(intent)
      }
    }

    fun saveWidgetZoneId(context: Context, appWidgetId: Int, zoneId: String) {
      context
        .getSharedPreferences(WIDGET_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putString(KEY_PREFIX + appWidgetId, zoneId)
        .apply()
    }

    fun getWidgetZoneId(context: Context, appWidgetId: Int): String {
      return context
        .getSharedPreferences(WIDGET_PREFS, Context.MODE_PRIVATE)
        .getString(KEY_PREFIX + appWidgetId, null) ?: TimeZone.getDefault().id
    }

    suspend fun readPreferencesSafe(context: Context): ClockPreferences {
      return try {
        ClockPreferencesRepository(context.applicationContext).preferencesFlow.first()
      } catch (_: Exception) {
        ClockPreferences(selectedZoneIds = RegionCatalog.defaultZoneIds())
      }
    }

    fun updateSingleWidget(
      context: Context,
      appWidgetManager: AppWidgetManager,
      appWidgetId: Int,
      options: Bundle,
      prefs: ClockPreferences,
    ) {
      val zoneId = getWidgetZoneId(context, appWidgetId)
      val region = RegionCatalog.fromZoneId(zoneId)
      val now = System.currentTimeMillis()
      val snapshot =
        RegionCatalog.computeClockSnapshot(
          region = region,
          nowMillis = now,
          localTimeZone = TimeZone.getDefault(),
          customName = prefs.customNames[zoneId],
          useSolarDayNight = prefs.useSolarDayNight,
          use24HourFormat = prefs.use24HourFormat,
        )

      val minW = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 160).coerceAtLeast(110)
      val minH = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 160).coerceAtLeast(110)
      val density = context.resources.displayMetrics.density
      val dialPx = (min(minW, minH - 36) * density).toInt().coerceIn(180, 720)

      val bitmap = Bitmap.createBitmap(dialPx, dialPx, Bitmap.Config.ARGB_8888)
      val canvas = Canvas(bitmap)
      val typeface = DialCanvasRenderer.loadNumeralTypeface(context)
      DialCanvasRenderer.drawDial(
        canvas = canvas,
        width = dialPx.toFloat(),
        height = dialPx.toFloat(),
        hour12 = snapshot.hour12,
        minute = snapshot.minute,
        second = snapshot.second,
        isDaytime = snapshot.isDaytime,
        showSecondsHand = false,
        dayOfWeekShort = snapshot.dayOfWeekShort,
        dayOfMonth = snapshot.dayOfMonth,
        monthShort = snapshot.monthShort,
        calendarConfig = prefs.dialCalendarConfig,
        numeralTypeface = typeface,
      )

      val views = RemoteViews(context.packageName, R.layout.widget_analog_clock)
      views.setImageViewBitmap(R.id.widget_dial_image, bitmap)
      views.setTextViewText(R.id.widget_city_label, snapshot.displayTitle)
      views.setString(R.id.widget_digital_clock, "setTimeZone", region.zoneId)

      val isDay = snapshot.isDaytime
      views.setInt(
        R.id.widget_root,
        "setBackgroundResource",
        if (isDay) R.drawable.widget_bg_day else R.drawable.widget_bg_night,
      )
      views.setTextColor(R.id.widget_city_label, if (isDay) 0xFF0F172A.toInt() else 0xFFF8FAFC.toInt())
      views.setTextColor(
        R.id.widget_digital_clock,
        if (isDay) 0xFF475569.toInt() else 0xFF93C5FD.toInt(),
      )

      val launchIntent =
        Intent(context, MainActivity::class.java).apply {
          flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
      val pendingLaunch =
        PendingIntent.getActivity(
          context,
          appWidgetId,
          launchIntent,
          PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
      views.setOnClickPendingIntent(R.id.widget_root, pendingLaunch)

      appWidgetManager.updateAppWidget(appWidgetId, views)
    }

    fun scheduleNextMinuteTick(context: Context) {
      val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
      val intent = Intent(context, WorldClockWidgetProvider::class.java).apply { action = ACTION_WIDGET_TICK }
      val pending =
        PendingIntent.getBroadcast(
          context,
          1001,
          intent,
          PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
      val now = System.currentTimeMillis()
      val nextMinute = ((now / 60_000L) + 1L) * 60_000L + 200L
      try {
        alarmManager.set(AlarmManager.RTC, nextMinute, pending)
      } catch (_: SecurityException) {
        // Non-exact fallback ignored if restricted by OEM battery policy
      }
    }

    private fun cancelMinuteTick(context: Context) {
      val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
      val intent = Intent(context, WorldClockWidgetProvider::class.java).apply { action = ACTION_WIDGET_TICK }
      val pending =
        PendingIntent.getBroadcast(
          context,
          1001,
          intent,
          PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
        )
      if (pending != null) {
        alarmManager.cancel(pending)
      }
    }
  }
}
