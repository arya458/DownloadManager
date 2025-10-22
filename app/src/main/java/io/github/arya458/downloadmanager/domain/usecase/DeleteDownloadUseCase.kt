package io.github.arya458.downloadmanager.domain.usecase

import io.github.arya458.downloadmanager.domain.repository.DownloadRepository
import javax.inject.Inject

class DeleteDownloadUseCase @Inject constructor(
    private val downloadRepository: DownloadRepository
) {
    suspend operator fun invoke(id: Long) {
        downloadRepository.deleteDownload(id)
    }
}