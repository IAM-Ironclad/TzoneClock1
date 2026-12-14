package com.example

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.WorldClockScreen
import com.example.ui.WorldClockViewModel
import com.example.ui.theme.MeridianTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MeridianTheme {
        val viewModel: WorldClockViewModel = viewModel()
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()

        // Keep device display awake when requested (legacy-safe, zero permissions required)
        LaunchedEffect(uiState.preferences.keepScreenOn) {
          if (uiState.preferences.keepScreenOn) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
          } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
          }
          window.decorView.keepScreenOn = uiState.preferences.keepScreenOn
        }

        // Toggle immersive full-display mode including display cutout capture on P/R+
        LaunchedEffect(uiState.isFullScreen) {
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val lp = window.attributes
            lp.layoutInDisplayCutoutMode =
              if (uiState.isFullScreen) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                  WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
                } else {
                  WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                }
              } else {
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_DEFAULT
              }
            window.attributes = lp
          }

          val controller = WindowCompat.getInsetsController(window, window.decorView)
          controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
          if (uiState.isFullScreen) {
            controller.hide(WindowInsetsCompat.Type.systemBars())
          } else {
            controller.show(WindowInsetsCompat.Type.systemBars())
          }
        }

        WorldClockScreen(viewModel = viewModel)
      }
    }
  }
}
