package com.personal.phonemanager.data.model

/** Direction of a call or message. */
enum class Direction { INCOMING, OUTGOING, MISSED, REJECTED, UNKNOWN }

/**
 * A single row from the system call log (content://call_log/calls).
 * This is read live from the OS provider; the app never copies it into its own storage.
 */
data class CallLogEntry(
    val id: Long,
    val number: String,
    val contactName: String?,
    val direction: Direction,
    val timestampMillis: Long,
    val durationSeconds: Long
) {
    val displayName: String get() = contactName ?: number.ifBlank { "Unknown" }
}
