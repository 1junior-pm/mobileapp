package com.personal.phonemanager.data.repository

import android.content.Context
import android.net.Uri
import android.provider.ContactsContract
import android.util.LruCache

/**
 * Resolves phone numbers to contact display names via ContactsContract.
 * Fails soft: if READ_CONTACTS is not granted (or the lookup throws), returns null
 * and the UI simply shows the raw number.
 */
class ContactResolver(private val context: Context) {

    private val cache = LruCache<String, String>(500)

    fun nameFor(number: String?): String? {
        if (number.isNullOrBlank()) return null
        cache.get(number)?.let { return it.ifEmpty { null } }

        val name = try {
            val uri = Uri.withAppendedPath(
                ContactsContract.PhoneLookup.CONTENT_FILTER_URI,
                Uri.encode(number)
            )
            context.contentResolver.query(
                uri,
                arrayOf(ContactsContract.PhoneLookup.DISPLAY_NAME),
                null, null, null
            )?.use { c ->
                if (c.moveToFirst()) c.getString(0) else null
            }
        } catch (_: SecurityException) {
            null
        } catch (_: Exception) {
            null
        }

        // Cache empty string as a "no match" sentinel to avoid repeat lookups.
        cache.put(number, name ?: "")
        return name
    }
}
