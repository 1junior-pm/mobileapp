package com.personal.phonemanager.ui.sms

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.personal.phonemanager.PhoneManagerApp
import com.personal.phonemanager.data.model.SmsEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SmsUiState(
    val loading: Boolean = true,
    val permissionDenied: Boolean = false,
    val all: List<SmsEntry> = emptyList(),
    val query: String = ""
) {
    val visible: List<SmsEntry>
        get() = all.filter { m ->
            query.isBlank() ||
                m.address.contains(query, ignoreCase = true) ||
                m.body.contains(query, ignoreCase = true) ||
                (m.contactName?.contains(query, ignoreCase = true) == true)
        }
}

class SmsViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as PhoneManagerApp).container.smsRepository

    private val _state = MutableStateFlow(SmsUiState())
    val state: StateFlow<SmsUiState> = _state.asStateFlow()

    init { reload() }

    fun reload() {
        _state.update { it.copy(loading = true) }
        viewModelScope.launch {
            try {
                val messages = repo.loadMessages()
                _state.update { it.copy(loading = false, permissionDenied = false, all = messages) }
            } catch (_: SecurityException) {
                _state.update { it.copy(loading = false, permissionDenied = true) }
            }
        }
    }

    fun onQueryChange(q: String) = _state.update { it.copy(query = q) }
}
