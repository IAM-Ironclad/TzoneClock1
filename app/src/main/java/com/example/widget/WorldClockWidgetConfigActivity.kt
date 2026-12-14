package com.example.widget

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.RegionCatalog
import com.example.ui.theme.MeridianTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class WorldClockWidgetConfigActivity : ComponentActivity() {

  @OptIn(ExperimentalMaterial3Api::class)
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setResult(RESULT_CANCELED)

    val appWidgetId =
      intent?.extras?.getInt(
        AppWidgetManager.EXTRA_APPWIDGET_ID,
        AppWidgetManager.INVALID_APPWIDGET_ID,
      ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

    if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
      finish()
      return
    }

    enableEdgeToEdge()
    setContent {
      MeridianTheme {
        var searchQuery by remember { mutableStateOf("") }
        val scope = rememberCoroutineScope()

        val filteredRegions =
          remember(searchQuery) {
            val q = searchQuery.trim().lowercase()
            RegionCatalog.allSearchableRegions.filter { region ->
              q.isEmpty() ||
                region.city.lowercase().contains(q) ||
                region.countryOrArea.lowercase().contains(q) ||
                region.zoneId.lowercase().contains(q)
            }
          }

        Scaffold(
          contentWindowInsets = WindowInsets.safeDrawing,
          topBar = {
            TopAppBar(
              title = { Text(stringResource(R.string.widget_select_region)) },
            )
          },
        ) { padding ->
          Column(
            modifier = Modifier.fillMaxSize().padding(padding),
          ) {
            OutlinedTextField(
              value = searchQuery,
              onValueChange = { searchQuery = it },
              placeholder = { Text(stringResource(R.string.search_regions_hint)) },
              singleLine = true,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            )

            LazyColumn(
              modifier = Modifier.weight(1f),
              contentPadding = PaddingValues(vertical = 8.dp),
            ) {
              items(filteredRegions, key = { it.zoneId }) { region ->
                Row(
                  modifier =
                    Modifier
                      .fillMaxWidth()
                      .clickable {
                        scope.launch {
                          withContext(Dispatchers.Default) {
                            WorldClockWidgetProvider.saveWidgetZoneId(
                              this@WorldClockWidgetConfigActivity,
                              appWidgetId,
                              region.zoneId,
                            )
                            val prefs =
                              WorldClockWidgetProvider.readPreferencesSafe(
                                this@WorldClockWidgetConfigActivity
                              )
                            val manager =
                              AppWidgetManager.getInstance(this@WorldClockWidgetConfigActivity)
                            WorldClockWidgetProvider.updateSingleWidget(
                              this@WorldClockWidgetConfigActivity,
                              manager,
                              appWidgetId,
                              manager.getAppWidgetOptions(appWidgetId),
                              prefs,
                            )
                            WorldClockWidgetProvider.scheduleNextMinuteTick(
                              this@WorldClockWidgetConfigActivity
                            )
                          }
                          val result =
                            Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                          setResult(RESULT_OK, result)
                          finish()
                        }
                      }
                      .padding(horizontal = 20.dp, vertical = 14.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(region.city, style = MaterialTheme.typography.titleMedium)
                    Text(
                      "${region.countryOrArea} · ${region.zoneId}",
                      style = MaterialTheme.typography.bodyMedium,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                  Spacer(modifier = Modifier.width(8.dp))
                }
              }
            }
          }
        }
      }
    }
  }
}
