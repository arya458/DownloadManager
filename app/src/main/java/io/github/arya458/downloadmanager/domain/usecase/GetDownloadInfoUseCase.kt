package io.github.arya458.downloadmanager.domain.usecase

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import javax.inject.Inject

class GetDownloadInfoUseCase @Inject constructor(
    private val okHttpClient: OkHttpClient
) {
    suspend operator fun invoke(url: String): Long {
        return withContext(Dispatchers.IO) {
            val request = Request.Builder().url(url).head().build()
            val response = okHttpClient.newCall(request).execute()
            if (!response.isSuccessful) {
                throw Exception("Failed to get file info: ${response.code}")
            }
            val contentLength = response.header("Content-Length")?.toLong() ?: -1L
            response.close()
            if (contentLength == -1L) {
                throw Exception("Content-Length is not available")
            }
            contentLength
        }
    }
}