package io.github.arya458.downloadmanager.presentation.composables

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.arya458.downloadmanager.domain.model.DownloadStatus
import io.github.arya458.downloadmanager.presentation.viewmodel.DownloadViewModel
import java.util.Locale

@Composable
fun DownloadItem(
    downloadId: Long,
    viewModel: DownloadViewModel,
) {
    val download by viewModel.getDownload(downloadId).collectAsState(initial = null)

    download?.let { dl ->
        val isFailed = dl.status == DownloadStatus.FAILED

        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = dl.url.substringAfterLast('/') ?: "File",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = dl.status.name.lowercase()
                            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() },
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isFailed) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = "${
                            String.format(
                                "%.2f",
                                dl.downloadedSize / (1024f * 1024f)
                            )
                        } MB / ${String.format("%.2f", dl.totalSize / (1024f * 1024f))} MB",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                if (dl.partsProgress.isNotEmpty()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        val partSize =
                            if (dl.partsProgress.isNotEmpty()) dl.totalSize / dl.partsProgress.size else 0
                        dl.partsProgress.forEach { progress ->
                            val partProgress =
                                if (partSize > 0) progress.toFloat() / partSize else 0f
                            LinearProgressIndicator(
                                progress = { partProgress },
                                modifier = Modifier.weight(1f),
                                color = if (partProgress == 1f) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                                trackColor = ProgressIndicatorDefaults.linearTrackColor,
                                strokeCap = ProgressIndicatorDefaults.LinearStrokeCap,
                            )
                        }
                    }
                } else {
                    LinearProgressIndicator(
                        progress = { if (dl.totalSize > 0) dl.downloadedSize.toFloat() / dl.totalSize else 0f },
                        modifier = Modifier.fillMaxWidth(),
                        color = when (dl.status) {
                            DownloadStatus.FAILED -> MaterialTheme.colorScheme.error
                            DownloadStatus.COMPLETED -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.secondary
                        },
                        trackColor = ProgressIndicatorDefaults.linearTrackColor,
                        strokeCap = ProgressIndicatorDefaults.LinearStrokeCap,
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row {
                    Spacer(modifier = Modifier.weight(1f))
                    if (isFailed) {
                        IconButton(onClick = { viewModel.startDownload(dl) }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Retry")
                        }
                    } else {
                        if (dl.status != DownloadStatus.DOWNLOADING)
                            IconButton(onClick = { viewModel.startDownload(dl) }) {
                                Icon(Icons.Default.PlayArrow, contentDescription = "Resume")
                            }
                        else
                            IconButton(onClick = { viewModel.startDownload(dl) }) {
                                Icon(Icons.Default.Pause, contentDescription = "Pause")
                            }


                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(onClick = { viewModel.deleteDownload(dl.id) }) {
                        Icon(Icons.Default.Clear, contentDescription = "Cancel")
                    }
                }
            }
        }
    }
}
