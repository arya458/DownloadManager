package io.github.arya458.downloadmanager.presentation.viewmodel

import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.arya458.downloadmanager.data.service.DownloadService
import io.github.arya458.downloadmanager.domain.model.Download
import io.github.arya458.downloadmanager.domain.model.DownloadStatus
import io.github.arya458.downloadmanager.domain.usecase.AddDownloadUseCase
import io.github.arya458.downloadmanager.domain.usecase.DeleteDownloadUseCase
import io.github.arya458.downloadmanager.domain.usecase.GetDownloadInfoUseCase
import io.github.arya458.downloadmanager.domain.usecase.GetDownloadUseCase
import io.github.arya458.downloadmanager.domain.usecase.GetDownloadsUseCase
import io.github.arya458.downloadmanager.domain.usecase.UpdateDownloadUseCase
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DownloadViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val getDownloadsUseCase: GetDownloadsUseCase,
    private val addDownloadUseCase: AddDownloadUseCase,
    private val updateDownloadUseCase: UpdateDownloadUseCase,
    private val deleteDownloadUseCase: DeleteDownloadUseCase,
    private val getDownloadUseCase: GetDownloadUseCase,
    private val getDownloadInfoUseCase: GetDownloadInfoUseCase
) : ViewModel() {

    private val _downloads = MutableStateFlow<List<Download>>(emptyList())
    val downloads: StateFlow<List<Download>> = _downloads.asStateFlow()
    private val TAG = "DownloadManagerApp"

    init {
        getDownloads()
    }

    private fun getDownloads() {
        Log.d(TAG, "Fetching downloads from repository")
        getDownloadsUseCase().onEach { downloads ->
            _downloads.value = downloads
        }.launchIn(viewModelScope)
    }

    fun getDownload(id: Long): Flow<Download?> = getDownloadUseCase(id)

    fun addDownload(url: String) {
        viewModelScope.launch {
            try {
                val totalSize = getDownloadInfoUseCase(url)
                val download = Download(
                    url = url,
                    filePath = "${context.filesDir}/${url.substringAfterLast('/')}",
                    totalSize = totalSize,
                    downloadedSize = 0,
                    status = DownloadStatus.QUEUED
                )
                val id = addDownloadUseCase(download)
                Log.d(TAG, "Added download with URL: $url, ID: $id, size: $totalSize")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to get download info for $url: ${e.message}", e)
                val download = Download(
                    url = url,
                    filePath = "",
                    totalSize = 0,
                    downloadedSize = 0,
                    status = DownloadStatus.FAILED
                )
                addDownloadUseCase(download)
            }
        }
    }

    fun updateDownloadState(download: Download, state: DownloadStatus) {
        viewModelScope.launch {
            _downloads.update {
                downloads.value.map {
                    if (download.id == it.id) {
                        val temp =it.copy(status = state)
                        updateDownloadUseCase(temp)
                        temp
                    } else
                        it
                }
            }
        }
    }

    fun startDownload(download: Download) {
        Log.d(TAG, "Starting download for ID: ${download.id}, URL: ${download.url}")
        if (!downloads.value.any { it.status == DownloadStatus.DOWNLOADING })
            if (downloads.value.any { it.status == DownloadStatus.QUEUED }) {
                val intent = Intent(context, DownloadService::class.java).apply {
                    putExtra("DOWNLOAD_ID", download.id)
                }
                context.startService(intent)
                updateDownloadState(download, DownloadStatus.DOWNLOADING)
            }
    }

    fun pauseDownload(download: Download) {
        if (download.status == DownloadStatus.DOWNLOADING) {
            Log.d(TAG, "pause download for ID: ${download.id}, URL: ${download.url}")
            val intent = Intent(context, DownloadService::class.java).apply {
                putExtra("PAUSE_ID", download.id)
            }
            context.startService(intent)
        }
    }

    fun resumeDownload(download: Download) {
        if (download.status == DownloadStatus.PAUSED) {
            Log.d(TAG, "resume download for ID: ${download.id}, URL: ${download.url}")
            val intent = Intent(context, DownloadService::class.java).apply {
                putExtra("RESUME_ID", download.id)
            }
            context.startService(intent)
        }
    }

    fun deleteDownload(id: Long) {
        viewModelScope.launch {
            deleteDownloadUseCase(id)
            Log.d(TAG, "Deleted download with ID: $id")
        }
    }
}