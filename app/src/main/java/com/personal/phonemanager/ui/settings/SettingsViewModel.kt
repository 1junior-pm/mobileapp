package com.personal.phonemanager.ui.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.personal.phonemanager.PhoneManagerApp
import com.personal.phonemanager.data.prefs.Settings
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(app: Application) : AndroidViewModel(app) {
    private val container = (app as PhoneManagerApp).container
    private val settingsRepo = container.settingsRepository
    private val recordingRepo = container.recordingRepository

    val settings: StateFlow<Settings> = settingsRepo.settings.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), Settings()
    )

    fun setAutoRecord(enabled: Boolean) = viewModelScope.launch {
        settingsRepo.setAutoRecordCalls(enabled)
    }

    fun setAutoDeleteDays(days: Int) = viewModelScope.launch {
        settingsRepo.setAutoDeleteDays(days)
        if (days > 0) {
            val cutoff = System.currentTimeMillis() - days * 24L * 60 * 60 * 1000
            recordingRepo.purgeOlderThan(cutoff)
        }
    }
}
