package com.personal.phonemanager.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Metadata for a recording the app itself created. The audio lives as an .m4a file in
 * app-private storage; this row just points at it. This is the only data the app persists.
 */
@Entity(tableName = "recordings")
data class RecordingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val filePath: String,
    val number: String?,
    val contactName: String?,
    val direction: String,
    val startedAtMillis: Long,
    val durationSeconds: Long
)
