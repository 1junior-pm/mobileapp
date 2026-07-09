package com.personal.phonemanager.ui.recorder

import android.net.Uri
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.personal.phonemanager.data.db.RecordingEntity
import com.personal.phonemanager.recorder.RecorderState
import com.personal.phonemanager.ui.components.EmptyState
import com.personal.phonemanager.util.formatDuration
import com.personal.phonemanager.util.formatTimestamp
import java.io.File

@Composable
fun RecordingsScreen(viewModel: RecorderViewModel = viewModel()) {
    val recordings by viewModel.recordings.collectAsStateWithLifecycle(initialValue = emptyList())
    val recorderState by viewModel.recorderState.collectAsStateWithLifecycle()
    val isRecording = recorderState is RecorderState.Recording

    val context = LocalContext.current
    val exoPlayer = remember { ExoPlayer.Builder(context).build() }
    var playingPath by remember { mutableStateOf<String?>(null) }

    DisposableEffect(Unit) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(state: Int) {
                if (state == Player.STATE_ENDED) playingPath = null
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    fun togglePlay(path: String) {
        if (playingPath == path) {
            exoPlayer.stop()
            playingPath = null
        } else {
            exoPlayer.setMediaItem(MediaItem.fromUri(Uri.fromFile(File(path))))
            exoPlayer.prepare()
            exoPlayer.play()
            playingPath = path
        }
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        RecordControl(
            isRecording = isRecording,
            onStart = viewModel::startManualRecording,
            onStop = viewModel::stopRecording
        )

        Text(
            "Recordings are saved only on this device. Depending on your Android version and phone " +
                "maker, a call recording may capture only your side of the conversation.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(vertical = 12.dp)
        )

        HorizontalDivider()

        if (recordings.isEmpty()) {
            EmptyState(
                title = "No recordings yet",
                subtitle = "Use the button above during a call, or enable auto-record in Settings."
            )
        } else {
            LazyColumn(Modifier.fillMaxSize()) {
                items(recordings, key = { it.id }) { rec ->
                    RecordingRow(
                        recording = rec,
                        isPlaying = playingPath == rec.filePath,
                        onTogglePlay = { togglePlay(rec.filePath) },
                        onDelete = {
                            if (playingPath == rec.filePath) {
                                exoPlayer.stop()
                                playingPath = null
                            }
                            viewModel.delete(rec)
                        }
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
private fun RecordControl(isRecording: Boolean, onStart: () -> Unit, onStop: () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    if (isRecording) "Recording…" else "Record a call",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    if (isRecording) "A notification and tone signal that recording is on."
                    else "Records your own call audio to this device.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (isRecording) {
                Button(
                    onClick = onStop,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Icon(Icons.Filled.Stop, contentDescription = null)
                    Text("  Stop")
                }
            } else {
                Button(onClick = onStart) {
                    Icon(Icons.Filled.FiberManualRecord, contentDescription = null)
                    Text("  Record")
                }
            }
        }
    }
}

@Composable
private fun RecordingRow(
    recording: RecordingEntity,
    isPlaying: Boolean,
    onTogglePlay: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onTogglePlay) {
            Icon(
                if (isPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                contentDescription = if (isPlaying) "Stop" else "Play"
            )
        }
        Column(Modifier.weight(1f)) {
            Text(
                recording.contactName ?: recording.number ?: "Recording",
                fontWeight = FontWeight.Medium
            )
            Text(
                "${formatTimestamp(recording.startedAtMillis)}  ·  ${formatDuration(recording.durationSeconds)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        IconButton(onClick = onDelete) {
            Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
        }
    }
}
