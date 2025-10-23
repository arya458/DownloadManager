package io.github.arya458.downloadmanager.domain.usecase

import io.github.arya458.downloadmanager.domain.model.Download
import io.github.arya458.downloadmanager.domain.repository.DownloadRepository
import javax.inject.Inject

class UpdateDownloadUseCase @Inject constructor(
    private val downloadRepository: DownloadRepository
) {
    suspend operator fun invoke(download: Download) {
        downloadRepository.updateDownload(download)
    }
}