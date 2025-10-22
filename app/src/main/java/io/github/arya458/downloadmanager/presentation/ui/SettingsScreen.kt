package io.github.arya458.downloadmanager.presentation.ui

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import io.github.arya458.downloadmanager.presentation.viewmodel.SettingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel(),
    onNavigateUp: () -> Unit
) {
    val theme by viewModel.theme.collectAsState()
    val numParts by viewModel.numParts.collectAsState()
    val downloadPath by viewModel.downloadPath.collectAsState()
    val context = LocalContext.current

    val directoryPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree(),
        onResult = { uri ->
            uri?.let {
                val takeFlags: Int = Intent.FLAG_GRANT_READ_URI_PERMISSION or
                        Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                context.contentResolver.takePersistableUriPermission(it, takeFlags)
                viewModel.setDownloadPath(it.toString())
            }
        }
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onNavigateUp) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier.padding(paddingValues).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ThemeSelector(theme = theme, onThemeChange = viewModel::setTheme)
            NumPartsSelector(numParts = numParts, onNumPartsChange = viewModel::setNumParts)
            DownloadPathSelector(downloadPath = downloadPath, onSelectPath = { directoryPicker.launch(null) })
        }
    }
}

@Composable
private fun ThemeSelector(theme: Int, onThemeChange: (Int) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val themes = listOf("Default", "Red", "Blue", "Green", "Pink", "Purple")

    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("Theme", modifier = Modifier.weight(1f))
        Button(onClick = { expanded = true }) {
            Text(themes.getOrElse(theme) { "Default" })
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            themes.forEachIndexed { index, themeName ->
                DropdownMenuItem(
                    text = { Text(themeName) },
                    onClick = {
                        onThemeChange(index)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun NumPartsSelector(numParts: Int, onNumPartsChange: (Int) -> Unit) {
    Column {
        Text("Number of parts per download: $numParts")
        Slider(
            value = numParts.toFloat(),
            onValueChange = { onNumPartsChange(it.toInt()) },
            valueRange = 1f..16f,
            steps = 14
        )
    }
}

@Composable
private fun DownloadPathSelector(downloadPath: String?, onSelectPath: () -> Unit) {
    Column {
        Text("Download Path: ${downloadPath ?: "Default"}")
        Button(onClick = onSelectPath) {
            Text("Select Download Path")
        }
    }
}
