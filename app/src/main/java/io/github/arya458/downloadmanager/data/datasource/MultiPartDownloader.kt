package io.github.arya458.downloadmanager.data.datasource

import android.util.Log
import io.github.arya458.downloadmanager.domain.model.Download
import io.github.arya458.downloadmanager.domain.model.DownloadStatus
import io.github.arya458.downloadmanager.domain.repository.DownloadRepository
import kotlinx.coroutines.*
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.concurrent.atomic.AtomicLongArray
import javax.inject.Inject

class MultiPartDownloader @Inject constructor(private val okHttpClient: OkHttpClient) {

    private val downloaderScope = CoroutineScope(Dispatchers.IO)
    private val TAG = "DownloadManagerApp"

    suspend fun download(
        download: Download,
        repository: DownloadRepository,
        numParts: Int = 4,
        onProgress: (Float) -> Unit,
        onCompleted: () -> Unit
    ) {
        downloaderScope.launch {
            try {
                Log.d(TAG, "Starting download for ${download.url}")
                val response = okHttpClient.newCall(Request.Builder().url(download.url).head().build()).execute()
                val contentLength = response.header("Content-Length")?.toLong() ?: -1
                response.close()

                if (contentLength == -1L) {
                    Log.e(TAG, "Content-Length is not available for ${download.url}")
                    throw Exception("Content-Length is not available")
                }

                Log.d(TAG, "File size for ${download.url} is $contentLength bytes")
                repository.updateDownload(download.copy(totalSize = contentLength, status = DownloadStatus.DOWNLOADING, partsProgress = List(numParts) { 0L }))

                val partSize = contentLength / numParts
                val jobs = mutableListOf<Job>()
                val downloadedParts = mutableListOf<File>()
                val partsProgress = AtomicLongArray(numParts)

                Log.d(TAG, "Starting download in $numParts parts")
                for (i in 0 until numParts) {
                    val start = i * partSize
                    val end = if (i == numParts - 1) contentLength - 1 else start + partSize - 1
                    val partFile = File.createTempFile("download-", ".part")
                    downloadedParts.add(partFile)
                    val partIndex = i

                    jobs.add(launch {
                        val scope = this
                        Log.d(TAG, "Downloading part $i for ${download.url} (bytes $start-$end)")
                        downloadPart(download.url, partFile, start, end) { progress ->
                            partsProgress.set(partIndex, progress)
                            var totalDownloaded = 0L
                            val currentPartsProgress = mutableListOf<Long>()
                            for (j in 0 until numParts) {
                                val partProg = partsProgress.get(j)
                                totalDownloaded += partProg
                                currentPartsProgress.add(partProg)
                            }
                            val totalProgress = totalDownloaded / contentLength.toFloat()
                            onProgress(totalProgress)
                            scope.launch {
                                repository.updateDownload(download.copy(downloadedSize = totalDownloaded, partsProgress = currentPartsProgress))
                            }
                        }
                    })
                }
                jobs.joinAll()

                Log.d(TAG, "All parts downloaded for ${download.url}. Merging files...")
                mergeParts(downloadedParts, File(download.filePath))
                Log.d(TAG, "Files merged for ${download.url}")
                repository.updateDownload(download.copy(status = DownloadStatus.COMPLETED, downloadedSize = contentLength))
                Log.d(TAG, "Download completed for ${download.url}")
                onCompleted()

            } catch (e: Exception) {
                Log.e(TAG, "Download failed for ${download.url}: ${e.message}", e)
                repository.updateDownload(download.copy(status = DownloadStatus.FAILED))
            }
        }
    }

    private suspend fun downloadPart(url: String, file: File, start: Long, end: Long, onProgress: (Long) -> Unit) {
        try {
            val request = Request.Builder().url(url).addHeader("Range", "bytes=$start-$end").build()
            okHttpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) throw Exception("Unexpected code $response")

                response.body?.byteStream()?.use { input ->
                    file.outputStream().use { output ->
                        val buffer = ByteArray(8 * 1024)
                        var bytesRead: Int
                        var totalBytesRead = 0L
                        while (input.read(buffer).also { bytesRead = it } != -1) {
                            output.write(buffer, 0, bytesRead)
                            totalBytesRead += bytesRead
                            onProgress(totalBytesRead)
                        }
                    }
                }
                Log.d(TAG, "Finished downloading part for $url (bytes $start-$end)")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to download part for $url (bytes $start-$end): ${e.message}", e)
            throw e
        }
    }

    private suspend fun mergeParts(parts: List<File>, outputFile: File) {
        try {
            Log.d(TAG, "Merging ${parts.size} parts into ${outputFile.path}")
            withContext(Dispatchers.IO) {
                outputFile.outputStream().use { output ->
                    parts.forEach { part ->
                        part.inputStream().use { input ->
                            input.copyTo(output)
                        }
                        part.delete()
                    }
                }
            }
            Log.d(TAG, "Successfully merged parts into ${outputFile.path}")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to merge parts: ${e.message}", e)
            throw e
        }
    }
}