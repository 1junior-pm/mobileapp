package com.personal.phonemanager.ui.navigation

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.personal.phonemanager.PhoneManagerApp
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RootViewModel(app: Application) : AndroidViewModel(app) {
    private val settingsRepo = (app as PhoneManagerApp).container.settingsRepository

    /** null = still loading; true/false = resolved consent state. */
    val consentAccepted: StateFlow<Boolean?> = settingsRepo.settings
        .map { it.consentAccepted }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun acceptConsent() = viewModelScope.launch {
        settingsRepo.setConsentAccepted(true)
    }
}
