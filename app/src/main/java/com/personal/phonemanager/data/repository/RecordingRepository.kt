package com.personal.phonemanager.data.repository

import com.personal.phonemanager.data.db.RecordingDao
import com.personal.phonemanager.data.db.RecordingEntity
import kotlinx.coroutines.flow.Flow
import java.io.File

/** Manages the app's own recording metadata (and deletes the backing audio files). */
class RecordingRepository(private val dao: RecordingDao) {

    fun observeRecordings(): Flow<List<RecordingEntity>> = dao.observeAll()

    suspend fun add(recording: RecordingEntity): Long = dao.insert(recording)

    suspend fun delete(recording: RecordingEntity) {
        runCatching { File(recording.filePath).delete() }
        dao.delete(recording)
    }

    /** Deletes recordings (row + file) older than the given cutoff. Returns count removed. */
    suspend fun purgeOlderThan(cutoffMillis: Long): Int {
        val stale = dao.olderThan(cutoffMillis)
        stale.forEach { delete(it) }
        return stale.size
    }
}
