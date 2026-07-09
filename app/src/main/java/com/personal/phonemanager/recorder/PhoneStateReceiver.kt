package com.personal.phonemanager.recorder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.telephony.TelephonyManager
import com.personal.phonemanager.PhoneManagerApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Reacts to call state changes so recording can start/stop automatically — but ONLY when the
 * user has explicitly turned on "auto-record my calls" in Settings (default off). Without that
 * opt-in this receiver does nothing.
 *
 * Note: on Android 14+ the OS may block a microphone foreground service from being started by a
 * background broadcast. When that happens auto-record silently no-ops and the in-app manual
 * record button remains the reliable path. This is an intentional platform limitation, not a
 * bug we try to work around.
 */
class PhoneStateReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != TelephonyManager.ACTION_PHONE_STATE_CHANGED) return

        val state = intent.getStringExtra(TelephonyManager.EXTRA_STATE) ?: return
        @Suppress("DEPRECATION")
        val incomingNumber = intent.getStringExtra(TelephonyManager.EXTRA_INCOMING_NUMBER)

        val app = context.applicationContext as PhoneManagerApp
        val pending = goAsync()

        CoroutineScope(Dispatchers.Default).launch {
            try {
                val settings = app.container.settingsRepository.settings.first()
                if (!settings.autoRecordCalls) return@launch

                when (state) {
                    TelephonyManager.EXTRA_STATE_OFFHOOK -> {
                        if (!RecorderStatus.isRecording) {
                            val direction = if (incomingNumber.isNullOrBlank()) "OUTGOING" else "INCOMING"
                            CallRecorderService.start(context, incomingNumber, direction)
                        }
                    }
                    TelephonyManager.EXTRA_STATE_IDLE -> {
                        if (RecorderStatus.isRecording) {
                            CallRecorderService.stop(context)
                        }
                    }
                }
            } finally {
                pending.finish()
            }
        }
    }
}
