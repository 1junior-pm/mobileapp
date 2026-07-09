package com.personal.phonemanager.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

private val dateTimeFmt = SimpleDateFormat("MMM d, yyyy · HH:mm", Locale.getDefault())
private val fileFmt = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US)

fun formatTimestamp(millis: Long): String = dateTimeFmt.format(Date(millis))

fun fileTimestamp(millis: Long): String = fileFmt.format(Date(millis))

fun formatDuration(seconds: Long): String {
    if (seconds <= 0) return "0:00"
    val h = TimeUnit.SECONDS.toHours(seconds)
    val m = TimeUnit.SECONDS.toMinutes(seconds) % 60
    val s = seconds % 60
    return if (h > 0) String.format(Locale.US, "%d:%02d:%02d", h, m, s)
    else String.format(Locale.US, "%d:%02d", m, s)
}
