package com.personal.phonemanager.data.repository

import android.content.Context
import android.net.Uri
import android.provider.Telephony
import com.personal.phonemanager.data.model.Direction
import com.personal.phonemanager.data.model.SmsEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Reads the device's own SMS messages from the system provider for viewing and
 * user-initiated export. Read-only — the app is never the default SMS handler and
 * does not intercept, modify, or forward messages.
 */
class SmsRepository(
    private val context: Context,
    private val contacts: ContactResolver
) {
    suspend fun loadMessages(limit: Int = 2000): List<SmsEntry> = withContext(Dispatchers.IO) {
        val projection = arrayOf(
            Telephony.Sms._ID,
            Telephony.Sms.THREAD_ID,
            Telephony.Sms.ADDRESS,
            Telephony.Sms.TYPE,
            Telephony.Sms.DATE,
            Telephony.Sms.BODY
        )
        val result = ArrayList<SmsEntry>()
        context.contentResolver.query(
            Telephony.Sms.CONTENT_URI,
            projection,
            null,
            null,
            "${Telephony.Sms.DATE} DESC"
        )?.use { c ->
            val idIdx = c.getColumnIndexOrThrow(Telephony.Sms._ID)
            val threadIdx = c.getColumnIndexOrThrow(Telephony.Sms.THREAD_ID)
            val addrIdx = c.getColumnIndexOrThrow(Telephony.Sms.ADDRESS)
            val typeIdx = c.getColumnIndexOrThrow(Telephony.Sms.TYPE)
            val dateIdx = c.getColumnIndexOrThrow(Telephony.Sms.DATE)
            val bodyIdx = c.getColumnIndexOrThrow(Telephony.Sms.BODY)

            while (c.moveToNext() && result.size < limit) {
                val address = c.getString(addrIdx) ?: ""
                result += SmsEntry(
                    id = c.getLong(idIdx),
                    threadId = c.getLong(threadIdx),
                    address = address,
                    contactName = contacts.nameFor(address),
                    direction = mapType(c.getInt(typeIdx)),
                    timestampMillis = c.getLong(dateIdx),
                    body = c.getString(bodyIdx) ?: ""
                )
            }
        }
        result
    }

    private fun mapType(type: Int): Direction = when (type) {
        Telephony.Sms.MESSAGE_TYPE_INBOX -> Direction.INCOMING
        Telephony.Sms.MESSAGE_TYPE_SENT -> Direction.OUTGOING
        Telephony.Sms.MESSAGE_TYPE_OUTBOX -> Direction.OUTGOING
        else -> Direction.UNKNOWN
    }
}
