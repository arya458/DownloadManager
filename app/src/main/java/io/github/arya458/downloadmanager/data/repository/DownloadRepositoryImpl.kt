package io.github.arya458.downloadmanager.data.repository

import io.github.arya458.downloadmanager.data.db.DownloadDao
import io.github.arya458.downloadmanager.domain.model.Download
import io.github.arya458.downloadmanager.domain.repository.DownloadRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class DownloadRepositoryImpl @Inject constructor(
    private val downloadDao: DownloadDao
) : DownloadRepository {

    override fun getAllDownloads(): Flow<List<Download>> = downloadDao.getAllDownloads()

    override suspend fun addDownload(download: Download): Long = downloadDao.insert(download)

    override suspend fun updateDownload(download: Download) = downloadDao.update(download)

    override suspend fun getDownload(id: Long): Download? = downloadDao.getDownload(id)

    override suspend fun deleteDownload(id: Long) = downloadDao.delete(id)

    override fun getDownloadFlow(id: Long): Flow<Download?> = downloadDao.getDownloadFlow(id)
}