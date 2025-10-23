package io.github.arya458.downloadmanager.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.arya458.downloadmanager.data.repository.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    val firstRun = settingsRepository.firstRun.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = true
    )

    val isPathSelected = settingsRepository.isPathSelected.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = null
    )

    val theme = settingsRepository.theme.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    val numParts = settingsRepository.numParts.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 4
    )

    val downloadPath = settingsRepository.downloadPath.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    fun setFirstRun(firstRun: Boolean) {
        viewModelScope.launch {
            settingsRepository.setFirstRun(firstRun)
        }
    }

    fun setTheme(theme: Int) {
        viewModelScope.launch {
            settingsRepository.setTheme(theme)
        }
    }

    fun setNumParts(numParts: Int) {
        viewModelScope.launch {
            settingsRepository.setNumParts(numParts)
        }
    }

    fun setDownloadPath(path: String) {
        viewModelScope.launch {
            settingsRepository.setDownloadPath(path)
        }
    }

}