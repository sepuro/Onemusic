package echo.music.iad1tya.echomusic.updater.downloadmanager

import android.content.Context
import android.os.Environment
import echo.music.iad1tya.R
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.*

class CustomDownloadManager {
  private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
  private var downloadJob: Job? = null
  @Volatile private var isPaused = false

  fun downloadApk(
    context: Context,
    apkUrl: String,
    onProgress: (Float) -> Unit,
    onDownloadComplete: (File) -> Unit,
    onError: (String) -> Unit,
  ) {
    val appContext = context.applicationContext
    downloadJob?.cancel()
    isPaused = false

    downloadJob =
      scope.launch {
        try {
          val url = URL(apkUrl)
          val connection = url.openConnection() as HttpURLConnection
          val downloadDir =
            File(
              appContext.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: appContext.cacheDir,
              "onemusic_updates",
            )
          if (!downloadDir.exists()) {
            downloadDir.mkdirs()
          }
          val outputFile = File(downloadDir, "onemusic.apk")

          try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 15000
            connection.readTimeout = 15000
            connection.connect()

            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
              withContext(Dispatchers.Main) {
                onError("Server returned HTTP ${connection.responseCode}")
              }
              return@launch
            }

            val fileLength = connection.contentLength
            connection.inputStream.use { inputStream ->
              FileOutputStream(outputFile).use { outputStream ->
                val buffer = ByteArray(8192)
                var bytesRead: Int
                var totalBytesRead: Long = 0

                while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                  if (isPaused || !isActive) {
                    return@launch
                  }

                  outputStream.write(buffer, 0, bytesRead)
                  totalBytesRead += bytesRead

                  if (fileLength > 0) {
                    val progress = totalBytesRead.toFloat() / fileLength.toFloat()
                    withContext(Dispatchers.Main) { onProgress(progress) }
                  }
                }

                outputStream.flush()
              }
            }
          } finally {
            connection.disconnect()
          }

          withContext(Dispatchers.Main) { onDownloadComplete(outputFile) }
        } catch (e: CancellationException) {
          throw e
        } catch (e: Exception) {
          withContext(Dispatchers.Main) {
            onError(e.message ?: appContext.getString(R.string.download_failed))
          }
        }
      }
  }

  fun pauseDownload() {
    isPaused = true
    downloadJob?.cancel()
  }

  fun cancelDownload() {
    downloadJob?.cancel()
    downloadJob = null
  }
}
