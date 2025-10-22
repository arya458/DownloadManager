package io.github.arya458.downloadmanager

import android.Manifest
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import dagger.hilt.android.AndroidEntryPoint
import io.github.arya458.downloadmanager.presentation.ui.DownloadScreen
import io.github.arya458.downloadmanager.presentation.ui.SettingsScreen
import io.github.arya458.downloadmanager.presentation.viewmodel.SettingsViewModel
import io.github.arya458.downloadmanager.ui.theme.DownloadManagerTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalPermissionsApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settingsViewModel: SettingsViewModel = hiltViewModel()
            val theme by settingsViewModel.theme.collectAsState()

            DownloadManagerTheme(
                darkTheme = isSystemInDarkTheme(),
                theme = theme
            ) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    val notificationPermissionState = rememberPermissionState(permission = Manifest.permission.POST_NOTIFICATIONS)
                    if (!notificationPermissionState.status.isGranted) {
                        LaunchedEffect(key1 = true) {
                            notificationPermissionState.launchPermissionRequest()
                        }
                    }
                }
                val navController = rememberNavController()
                NavHost(navController = navController, startDestination = "downloads") {
                    composable("downloads") { DownloadScreen(onNavigateToSettings = { navController.navigate("settings") }) }
                    composable("settings") { SettingsScreen(onNavigateUp = { navController.popBackStack() }) }
                }
            }
        }
    }
}
