package com.personal.phonemanager.data.repository

import android.content.Context
import android.provider.CallLog
import com.personal.phonemanager.data.model.CallLogEntry
import com.personal.phonemanager.data.model.Direction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Reads the device's own call history from the system CallLog provider.
 * Read-only: this repository never writes to the provider or copies rows into app storage.
 */
class CallLogRepository(
    private val context: Context,
    private val contacts: ContactResolver
) {
    suspend fun loadCalls(limit: Int = 1000): List<CallLogEntry> = withContext(Dispatchers.IO) {
        val projection = arrayOf(
            CallLog.Calls._ID,
            CallLog.Calls.NUMBER,
            CallLog.Calls.CACHED_NAME,
            CallLog.Calls.TYPE,
            CallLog.Calls.DATE,
            CallLog.Calls.DURATION
        )
        val result = ArrayList<CallLogEntry>()
        context.contentResolver.query(
            CallLog.Calls.CONTENT_URI,
            projection,
            null,
            null,
            "${CallLog.Calls.DATE} DESC"
        )?.use { c ->
            val idIdx = c.getColumnIndexOrThrow(CallLog.Calls._ID)
            val numIdx = c.getColumnIndexOrThrow(CallLog.Calls.NUMBER)
            val nameIdx = c.getColumnIndexOrThrow(CallLog.Calls.CACHED_NAME)
            val typeIdx = c.getColumnIndexOrThrow(CallLog.Calls.TYPE)
            val dateIdx = c.getColumnIndexOrThrow(CallLog.Calls.DATE)
            val durIdx = c.getColumnIndexOrThrow(CallLog.Calls.DURATION)

            while (c.moveToNext() && result.size < limit) {
                val number = c.getString(numIdx) ?: ""
                val cachedName = c.getString(nameIdx)
                result += CallLogEntry(
                    id = c.getLong(idIdx),
                    number = number,
                    contactName = cachedName ?: contacts.nameFor(number),
                    direction = mapType(c.getInt(typeIdx)),
                    timestampMillis = c.getLong(dateIdx),
                    durationSeconds = c.getLong(durIdx)
                )
            }
        }
        result
    }

    private fun mapType(type: Int): Direction = when (type) {
        CallLog.Calls.INCOMING_TYPE -> Direction.INCOMING
        CallLog.Calls.OUTGOING_TYPE -> Direction.OUTGOING
        CallLog.Calls.MISSED_TYPE -> Direction.MISSED
        CallLog.Calls.REJECTED_TYPE -> Direction.REJECTED
        else -> Direction.UNKNOWN
    }
}
