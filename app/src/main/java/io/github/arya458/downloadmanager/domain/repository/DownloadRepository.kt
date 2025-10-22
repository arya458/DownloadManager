package io.github.arya458.downloadmanager.domain.repository

import io.github.arya458.downloadmanager.domain.model.Download
import kotlinx.coroutines.flow.Flow

interface DownloadRepository {
    fun getAllDownloads(): Flow<List<Download>>
    suspend fun addDownload(download: Download): Long
    suspend fun updateDownload(download: Download)
    suspend fun getDownload(id: Long): Download?
    suspend fun deleteDownload(id: Long)
    fun getDownloadFlow(id: Long): Flow<Download?>
}