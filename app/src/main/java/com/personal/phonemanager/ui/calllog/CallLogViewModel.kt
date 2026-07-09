package com.personal.phonemanager.ui.calllog

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.personal.phonemanager.PhoneManagerApp
import com.personal.phonemanager.data.model.CallLogEntry
import com.personal.phonemanager.data.model.Direction
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CallLogUiState(
    val loading: Boolean = true,
    val permissionDenied: Boolean = false,
    val all: List<CallLogEntry> = emptyList(),
    val query: String = "",
    val filter: Direction? = null
) {
    val visible: List<CallLogEntry>
        get() = all.filter { entry ->
            (filter == null || entry.direction == filter) &&
                (query.isBlank() ||
                    entry.number.contains(query, ignoreCase = true) ||
                    (entry.contactName?.contains(query, ignoreCase = true) == true))
        }
}

class CallLogViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as PhoneManagerApp).container.callLogRepository

    private val _state = MutableStateFlow(CallLogUiState())
    val state: StateFlow<CallLogUiState> = _state.asStateFlow()

    init { reload() }

    fun reload() {
        _state.update { it.copy(loading = true) }
        viewModelScope.launch {
            try {
                val calls = repo.loadCalls()
                _state.update { it.copy(loading = false, permissionDenied = false, all = calls) }
            } catch (_: SecurityException) {
                _state.update { it.copy(loading = false, permissionDenied = true) }
            }
        }
    }

    fun onQueryChange(q: String) = _state.update { it.copy(query = q) }
    fun onFilterChange(d: Direction?) = _state.update { it.copy(filter = d) }
}
