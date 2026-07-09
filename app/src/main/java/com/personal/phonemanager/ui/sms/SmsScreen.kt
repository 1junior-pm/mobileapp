package com.personal.phonemanager.ui.sms

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CallMade
import androidx.compose.material.icons.filled.CallReceived
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.personal.phonemanager.data.model.Direction
import com.personal.phonemanager.data.model.SmsEntry
import com.personal.phonemanager.ui.components.EmptyState
import com.personal.phonemanager.ui.components.LoadingState
import com.personal.phonemanager.ui.components.SearchField
import com.personal.phonemanager.util.ExportUtils
import com.personal.phonemanager.util.formatTimestamp

@Composable
fun SmsScreen(viewModel: SmsViewModel = viewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Column(Modifier.fillMaxSize()) {
        SearchField(
            value = state.query,
            onValueChange = viewModel::onQueryChange,
            placeholder = "Search messages"
        )

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.End
        ) {
            TextButton(
                onClick = {
                    val toExport = state.visible
                    if (toExport.isEmpty()) {
                        Toast.makeText(context, "Nothing to export", Toast.LENGTH_SHORT).show()
                    } else {
                        val intent = ExportUtils.exportSmsToCsv(context, toExport)
                        context.startActivity(Intent.createChooser(intent, "Export messages"))
                    }
                }
            ) {
                Icon(Icons.Filled.Download, contentDescription = null)
                Text("  Export CSV")
            }
        }

        when {
            state.loading -> LoadingState()
            state.permissionDenied -> EmptyState(
                title = "SMS permission needed",
                subtitle = "Grant the SMS permission in system settings to view and export your messages."
            )
            state.visible.isEmpty() -> EmptyState(title = "No messages to show")
            else -> LazyColumn(Modifier.fillMaxSize()) {
                items(state.visible, key = { it.id }) { msg ->
                    MessageRow(msg)
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
private fun MessageRow(msg: SmsEntry) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.Top
    ) {
        val icon = if (msg.direction == Direction.OUTGOING) Icons.Filled.CallMade else Icons.Filled.CallReceived
        val tint = if (msg.direction == Direction.OUTGOING) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.tertiary
        Icon(icon, contentDescription = msg.direction.name, tint = tint)
        Column(Modifier.padding(start = 16.dp).fillMaxWidth()) {
            Text(msg.displayName, fontWeight = FontWeight.Medium, style = MaterialTheme.typography.bodyLarge)
            Text(msg.body, style = MaterialTheme.typography.bodyMedium)
            Text(
                formatTimestamp(msg.timestampMillis),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
