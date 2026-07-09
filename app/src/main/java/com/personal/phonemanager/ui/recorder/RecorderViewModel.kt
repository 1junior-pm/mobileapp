package com.personal.phonemanager.ui.recorder

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.personal.phonemanager.PhoneManagerApp
import com.personal.phonemanager.data.db.RecordingEntity
import com.personal.phonemanager.recorder.CallRecorderService
import com.personal.phonemanager.recorder.RecorderState
import com.personal.phonemanager.recorder.RecorderStatus
import kotlinx.coroutines.launch

class RecorderViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as PhoneManagerApp).container.recordingRepository

    val recordings = repo.observeRecordings()
    val recorderState = RecorderStatus.state

    fun startManualRecording() {
        CallRecorderService.start(getApplication(), number = null, direction = "MANUAL")
    }

    fun stopRecording() {
        CallRecorderService.stop(getApplication())
    }

    fun delete(recording: RecordingEntity) {
        viewModelScope.launch { repo.delete(recording) }
    }

    val isRecording: Boolean get() = recorderState.value is RecorderState.Recording
}
