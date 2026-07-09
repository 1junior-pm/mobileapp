package com.personal.phonemanager.data.model

/**
 * A single SMS message read live from the system provider (content://sms).
 * Used for on-screen viewing and user-initiated export only — never uploaded anywhere.
 */
data class SmsEntry(
    val id: Long,
    val threadId: Long,
    val address: String,
    val contactName: String?,
    val direction: Direction,
    val timestampMillis: Long,
    val body: String
) {
    val displayName: String get() = contactName ?: address.ifBlank { "Unknown" }
}
