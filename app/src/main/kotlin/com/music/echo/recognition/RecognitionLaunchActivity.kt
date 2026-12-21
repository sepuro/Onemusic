package echo.music.iad1tya.recognition

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.core.content.ContextCompat
import echo.music.iad1tya.MainActivity
import echo.music.iad1tya.widget.MusicRecognizerWidgetService

class RecognitionLaunchActivity : Activity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    handleRecognitionLaunch()
  }

  override fun onNewIntent(intent: Intent?) {
    super.onNewIntent(intent)
    setIntent(intent)
    handleRecognitionLaunch()
  }

  private fun handleRecognitionLaunch() {
    if (hasRecordPermission()) {
      startRecognitionService()
    } else {
      openRecognitionPermissionFlow()
    }
    finish()
  }

  private fun hasRecordPermission(): Boolean {
    return ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) ==
      PackageManager.PERMISSION_GRANTED
  }

  private fun openRecognitionPermissionFlow() {
    val intent =
      Intent(this, MainActivity::class.java).apply {
        action = MainActivity.ACTION_RECOGNITION
        putExtra(MainActivity.EXTRA_AUTO_START_RECOGNITION, true)
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
      }
    startActivity(intent)
  }

  private fun startRecognitionService() {
    if (!hasRecordPermission()) return

    val useWidgetService = intent?.getBooleanExtra(EXTRA_USE_WIDGET_SERVICE, false) == true
    val serviceIntent =
      if (useWidgetService) {
        Intent(this, MusicRecognizerWidgetService::class.java).apply {
          action = MusicRecognizerWidgetService.ACTION_START_RECOGNITION
        }
      } else {
        Intent(this, RecognitionForegroundService::class.java)
      }

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      try {
        startForegroundService(serviceIntent)
      } catch (e: Exception) {
        if (
          e is SecurityException ||
            (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
              e is android.app.ForegroundServiceStartNotAllowedException)
        ) {
          // Ignored
        } else {
          throw e
        }
      }
    } else {
      startService(serviceIntent)
    }
  }

  companion object {
    const val EXTRA_USE_WIDGET_SERVICE = "use_widget_service"
  }
}
