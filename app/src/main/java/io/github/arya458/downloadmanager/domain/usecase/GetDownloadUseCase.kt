package io.github.arya458.downloadmanager.domain.usecase

import io.github.arya458.downloadmanager.domain.model.Download
import io.github.arya458.downloadmanager.domain.repository.DownloadRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetDownloadUseCase @Inject constructor(
    private val downloadRepository: DownloadRepository
) {
    operator fun invoke(id: Long): Flow<Download?> {
        return downloadRepository.getDownloadFlow(id)
    }
}