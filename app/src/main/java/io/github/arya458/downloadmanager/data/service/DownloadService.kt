package io.github.arya458.downloadmanager.data.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.net.toUri
import androidx.documentfile.provider.DocumentFile
import dagger.hilt.android.AndroidEntryPoint
import io.github.arya458.downloadmanager.data.datasource.MultiPartDownloader
import io.github.arya458.downloadmanager.data.repository.SettingsRepository
import io.github.arya458.downloadmanager.domain.repository.DownloadRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileInputStream
import javax.inject.Inject

@AndroidEntryPoint
class DownloadService : Service() {

    @Inject
    lateinit var notificationManager: NotificationManager

    @Inject
    lateinit var notificationBuilder: NotificationCompat.Builder

    @Inject
    lateinit var downloader: MultiPartDownloader

    @Inject
    lateinit var repository: DownloadRepository

    @Inject
    lateinit var settingsRepository: SettingsRepository

    private val scope = CoroutineScope(Dispatchers.IO)
    private val tag = "DownloadManagerApp"
    private var lastNotifiedProgress = -1
    private var lastUpdateTime = 0L

    override fun onCreate() {
        super.onCreate()
        Log.d(tag, "DownloadService created")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d(tag, "DownloadService started")
        createNotificationChannel()
        startForeground(1, notificationBuilder.build())

        val downloadId = intent?.getLongExtra("DOWNLOAD_ID", -1L) ?: -1L
        val pauseId = intent?.getLongExtra("PAUSE_ID", -1L) ?: -1L
        val resumeId = intent?.getLongExtra("RESUME_ID", -1L) ?: -1L

        if (downloadId != -1L) {
            Log.d(tag, "Starting download for ID: $downloadId")
            scope.launch {
                val download = repository.getDownload(downloadId)
                val numParts = settingsRepository.numParts.first()
                val downloadPath = settingsRepository.downloadPath.first()
                if (download != null) {
                    downloader.download(
                        download = download,
                        repository = repository,
                        numParts = numParts,
                        onProgress = {
                            val progress = (it * 100).toInt()
                            val currentTime = System.currentTimeMillis()
                            if (progress > lastNotifiedProgress && currentTime - lastUpdateTime > 1000) {
                                lastNotifiedProgress = progress
                                lastUpdateTime = currentTime
                                val updatedNotification = notificationBuilder
                                    .setContentText("Downloading: $progress%")
                                    .setProgress(100, progress, false)
                                    .build()
                                notificationManager.notify(1, updatedNotification)
                            }
                        },
                        onCompleted = {
                            Log.d(tag, "Download completed for ID: $downloadId")
                            if (downloadPath != null) {
                                moveFileToCustomPath(download.filePath, downloadPath)
                            }
                            stopSelf()
                        }
                    )
                } else {
                    Log.e(tag, "Download with ID $downloadId not found")
                }
            }
        } else {
            Log.e(tag, "Invalid download ID")
        }

        return START_STICKY
    }

    private fun moveFileToCustomPath(filePath: String, customPath: String) {
        try {
            val sourceFile = File(filePath)
            val treeUri = customPath.toUri()
            val parentDocumentFile = DocumentFile.fromTreeUri(this, treeUri)

            val newFile = parentDocumentFile?.createFile("application/octet-stream", sourceFile.name)

            if (newFile != null) {
                contentResolver.openOutputStream(newFile.uri)?.use { outputStream ->
                    FileInputStream(sourceFile).use { inputStream ->
                        inputStream.copyTo(outputStream)
                    }
                    sourceFile.delete()
                    Log.d(tag, "File successfully moved to ${newFile.uri}")
                } ?: Log.e(tag, "Failed to open output stream for ${newFile.uri}")
            } else {
                Log.e(tag, "Failed to create document in $customPath")
            }
        } catch (e: Exception) {
            Log.e(tag, "Failed to move file: ${e.message}", e)
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "download_channel",
                "Downloads",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            notificationManager.createNotificationChannel(channel)
        }
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(tag, "DownloadService destroyed")
    }
}