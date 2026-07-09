package com.personal.phonemanager.util

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat

/**
 * Central list of the runtime permissions this app requests, each paired with a
 * plain-language reason shown to the user before the system dialog appears.
 */
object Permissions {

    data class Item(val permission: String, val rationale: String)

    val all: List<Item> = buildList {
        add(Item(Manifest.permission.READ_CALL_LOG, "Show your call history in the Calls tab."))
        add(Item(Manifest.permission.READ_SMS, "Show and export your own text messages."))
        add(Item(Manifest.permission.READ_CONTACTS, "Show contact names instead of raw numbers."))
        add(Item(Manifest.permission.READ_PHONE_STATE, "Detect when a call starts and ends."))
        add(Item(Manifest.permission.RECORD_AUDIO, "Record your own calls when you enable it."))
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            add(Item(Manifest.permission.POST_NOTIFICATIONS, "Show the persistent 'recording' notice."))
        }
    }

    fun granted(context: Context, permission: String): Boolean =
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

    fun allGranted(context: Context): Boolean = all.all { granted(context, it.permission) }

    fun missing(context: Context): List<Item> = all.filterNot { granted(context, it.permission) }
}
