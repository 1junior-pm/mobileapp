package com.personal.phonemanager.util

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.personal.phonemanager.data.model.SmsEntry
import java.io.File

/**
 * Writes messages to a CSV file in cache and returns a share Intent. The user explicitly
 * chooses where the file goes (Drive, email, Files, etc.) via the system share sheet —
 * nothing is uploaded automatically.
 */
object ExportUtils {

    fun exportSmsToCsv(context: Context, messages: List<SmsEntry>): Intent {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, "sms_export_${fileTimestamp(System.currentTimeMillis())}.csv")

        file.bufferedWriter().use { w ->
            w.appendLine("timestamp,direction,number,contact_name,body")
            messages.forEach { m ->
                w.appendLine(
                    listOf(
                        formatTimestamp(m.timestampMillis),
                        m.direction.name,
                        m.address,
                        m.contactName ?: "",
                        m.body
                    ).joinToString(",") { csvEscape(it) }
                )
            }
        }

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        return Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    private fun csvEscape(value: String): String {
        val needsQuoting = value.contains(',') || value.contains('"') || value.contains('\n')
        val escaped = value.replace("\"", "\"\"")
        return if (needsQuoting) "\"$escaped\"" else escaped
    }
}
