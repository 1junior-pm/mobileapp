package com.personal.phonemanager.recorder

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Current recorder status, observed by the UI so the record button reflects reality. */
sealed interface RecorderState {
    data object Idle : RecorderState
    data class Recording(val startedAtMillis: Long, val number: String?) : RecorderState
}

/**
 * Process-wide holder for recorder state. The service is the single writer; the UI reads.
 * This avoids binding to the service just to observe a boolean.
 */
object RecorderStatus {
    private val _state = MutableStateFlow<RecorderState>(RecorderState.Idle)
    val state: StateFlow<RecorderState> = _state.asStateFlow()

    internal fun update(newState: RecorderState) {
        _state.value = newState
    }

    val isRecording: Boolean get() = _state.value is RecorderState.Recording
}
