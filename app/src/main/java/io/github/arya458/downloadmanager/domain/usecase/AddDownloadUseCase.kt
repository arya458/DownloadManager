package io.github.arya458.downloadmanager.domain.usecase

import io.github.arya458.downloadmanager.domain.model.Download
import io.github.arya458.downloadmanager.domain.repository.DownloadRepository
import javax.inject.Inject

class AddDownloadUseCase @Inject constructor(
    private val downloadRepository: DownloadRepository
) {
    suspend operator fun invoke(download: Download): Long {
        return downloadRepository.addDownload(download)
    }
}