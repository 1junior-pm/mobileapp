package com.personal.phonemanager.ui.calllog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CallMade
import androidx.compose.material.icons.filled.CallMissed
import androidx.compose.material.icons.filled.CallReceived
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.personal.phonemanager.data.model.CallLogEntry
import com.personal.phonemanager.data.model.Direction
import com.personal.phonemanager.ui.components.EmptyState
import com.personal.phonemanager.ui.components.LoadingState
import com.personal.phonemanager.ui.components.SearchField
import com.personal.phonemanager.util.formatDuration
import com.personal.phonemanager.util.formatTimestamp

@Composable
fun CallLogScreen(viewModel: CallLogViewModel = viewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize()) {
        SearchField(
            value = state.query,
            onValueChange = viewModel::onQueryChange,
            placeholder = "Search calls"
        )

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = state.filter == null,
                onClick = { viewModel.onFilterChange(null) },
                label = { Text("All") }
            )
            FilterChip(
                selected = state.filter == Direction.INCOMING,
                onClick = { viewModel.onFilterChange(Direction.INCOMING) },
                label = { Text("Incoming") }
            )
            FilterChip(
                selected = state.filter == Direction.OUTGOING,
                onClick = { viewModel.onFilterChange(Direction.OUTGOING) },
                label = { Text("Outgoing") }
            )
            FilterChip(
                selected = state.filter == Direction.MISSED,
                onClick = { viewModel.onFilterChange(Direction.MISSED) },
                label = { Text("Missed") }
            )
        }

        when {
            state.loading -> LoadingState()
            state.permissionDenied -> EmptyState(
                title = "Call log permission needed",
                subtitle = "Grant the Call Log permission in system settings to see your call history."
            )
            state.visible.isEmpty() -> EmptyState(title = "No calls to show")
            else -> LazyColumn(Modifier.fillMaxSize()) {
                items(state.visible, key = { it.id }) { call ->
                    CallRow(call)
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
private fun CallRow(call: CallLogEntry) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val (icon, tint) = directionVisual(call.direction)
        Icon(icon, contentDescription = call.direction.name, tint = tint)
        Column(Modifier.padding(start = 16.dp).fillMaxWidth()) {
            Text(call.displayName, fontWeight = FontWeight.Medium, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = formatTimestamp(call.timestampMillis) +
                    if (call.durationSeconds > 0) "  ·  ${formatDuration(call.durationSeconds)}" else "",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun directionVisual(direction: Direction): Pair<ImageVector, androidx.compose.ui.graphics.Color> =
    when (direction) {
        Direction.INCOMING -> Icons.Filled.CallReceived to MaterialTheme.colorScheme.tertiary
        Direction.OUTGOING -> Icons.Filled.CallMade to MaterialTheme.colorScheme.primary
        Direction.MISSED, Direction.REJECTED -> Icons.Filled.CallMissed to MaterialTheme.colorScheme.error
        Direction.UNKNOWN -> Icons.Filled.CallReceived to MaterialTheme.colorScheme.onSurfaceVariant
    }
