package com.personal.phonemanager.recorder

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioManager
import android.media.MediaRecorder
import android.media.ToneGenerator
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.personal.phonemanager.MainActivity
import com.personal.phonemanager.PhoneManagerApp
import com.personal.phonemanager.R
import com.personal.phonemanager.data.db.RecordingEntity
import com.personal.phonemanager.util.fileTimestamp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.io.File

/**
 * Foreground service that records the *device owner's own* call audio to a local file.
 *
 * Transparency is intentional and non-optional:
 *  - A persistent, non-dismissable notification is shown for the entire recording.
 *  - An audible tone is played when recording starts.
 *  - Audio is written only to app-private storage; there is no network code anywhere.
 *
 * Platform reality: since Android 9 the OS restricts access to the far-end voice stream for
 * non-dialer apps. Depending on device/OEM this may capture only your side (the microphone).
 * The app does NOT attempt any AccessibilityService or root workaround to defeat that.
 */
class CallRecorderService : Service() {

    private var recorder: MediaRecorder? = null
    private var currentFile: File? = null
    private var startedAt: Long = 0L
    private var number: String? = null
    private var direction: String = "UNKNOWN"

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                number = intent.getStringExtra(EXTRA_NUMBER)
                direction = intent.getStringExtra(EXTRA_DIRECTION) ?: "UNKNOWN"
                startRecording()
            }
            ACTION_STOP -> stopRecording()
            else -> stopSelf()
        }
        return START_NOT_STICKY
    }

    private fun startRecording() {
        if (recorder != null) return // already recording

        createChannel()
        try {
            startForegroundCompat()
        } catch (e: Exception) {
            // On Android 14+ starting a microphone FGS from the background is restricted.
            // Manual (in-app) starts are unaffected; log and bail out cleanly.
            Log.w(TAG, "Could not enter foreground; aborting recording", e)
            stopSelf()
            return
        }

        playStartTone()

        val dir = File(getExternalFilesDir(null), "recordings").apply { mkdirs() }
        val safeNumber = (number ?: "unknown").replace(Regex("[^0-9+]"), "").ifBlank { "unknown" }
        val file = File(dir, "${fileTimestamp(System.currentTimeMillis())}_${direction}_$safeNumber.m4a")

        val rec = newRecorder().apply {
            setAudioSource(pickAudioSource())
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            setAudioChannels(1)
            setAudioSamplingRate(44_100)
            setAudioEncodingBitRate(64_000)
            setOutputFile(file.absolutePath)
        }

        try {
            rec.prepare()
            rec.start()
        } catch (e: Exception) {
            Log.e(TAG, "MediaRecorder failed to start", e)
            runCatching { rec.release() }
            runCatching { file.delete() }
            stopSelf()
            return
        }

        recorder = rec
        currentFile = file
        startedAt = System.currentTimeMillis()
        RecorderStatus.update(RecorderState.Recording(startedAt, number))
    }

    private fun stopRecording() {
        val rec = recorder
        val file = currentFile
        if (rec == null || file == null) {
            stopSelf()
            return
        }

        val durationSeconds = ((System.currentTimeMillis() - startedAt) / 1000).coerceAtLeast(0)
        val success = try {
            rec.stop()
            true
        } catch (e: Exception) {
            // stop() throws if it's called before any audio was captured; discard the file.
            Log.w(TAG, "Recorder stopped with no valid output", e)
            false
        } finally {
            runCatching { rec.release() }
        }

        recorder = null
        currentFile = null
        RecorderStatus.update(RecorderState.Idle)

        if (success && file.exists() && file.length() > 0) {
            val entity = RecordingEntity(
                filePath = file.absolutePath,
                number = number,
                contactName = null,
                direction = direction,
                startedAtMillis = startedAt,
                durationSeconds = durationSeconds
            )
            val repo = (application as PhoneManagerApp).container.recordingRepository
            scope.launch { repo.add(entity) }
        } else {
            runCatching { file.delete() }
        }

        stopForegroundCompat()
        stopSelf()
    }

    /** Best-effort audio source. VOICE_COMMUNICATION is the least-restricted call-adjacent source. */
    private fun pickAudioSource(): Int =
        MediaRecorder.AudioSource.VOICE_COMMUNICATION

    private fun newRecorder(): MediaRecorder =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) MediaRecorder(this)
        else @Suppress("DEPRECATION") MediaRecorder()

    private fun playStartTone() {
        runCatching {
            ToneGenerator(AudioManager.STREAM_MUSIC, 80).apply {
                startTone(ToneGenerator.TONE_PROP_BEEP, 250)
            }
        }
    }

    private fun startForegroundCompat() {
        val notification = buildNotification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun stopForegroundCompat() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            @Suppress("DEPRECATION") stopForeground(true)
        }
    }

    private fun buildNotification(): Notification {
        val openIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val stopIntent = PendingIntent.getService(
            this, 1,
            Intent(this, CallRecorderService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setContentTitle(getString(R.string.recording_notification_title))
            .setContentText(getString(R.string.recording_notification_text))
            .setOngoing(true)
            .setContentIntent(openIntent)
            .addAction(0, getString(R.string.action_stop), stopIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .build()
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.recording_channel_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply { description = getString(R.string.recording_channel_desc) }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    override fun onDestroy() {
        // Safety net: if the process is torn down mid-recording, finalize the file.
        recorder?.let { rec ->
            runCatching { rec.stop() }
            runCatching { rec.release() }
        }
        recorder = null
        RecorderStatus.update(RecorderState.Idle)
        super.onDestroy()
    }

    companion object {
        private const val TAG = "CallRecorderService"
        private const val CHANNEL_ID = "call_recording"
        private const val NOTIFICATION_ID = 1001

        const val ACTION_START = "com.personal.phonemanager.action.START"
        const val ACTION_STOP = "com.personal.phonemanager.action.STOP"
        const val EXTRA_NUMBER = "extra_number"
        const val EXTRA_DIRECTION = "extra_direction"

        fun start(context: Context, number: String?, direction: String) {
            val intent = Intent(context, CallRecorderService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_NUMBER, number)
                putExtra(EXTRA_DIRECTION, direction)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            val intent = Intent(context, CallRecorderService::class.java).setAction(ACTION_STOP)
            context.startService(intent)
        }
    }
}
