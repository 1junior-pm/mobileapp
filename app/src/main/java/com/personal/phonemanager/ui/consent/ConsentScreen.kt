package com.personal.phonemanager.ui.consent

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * First-launch consent gate. No permission is requested and no monitoring happens until the
 * user reads this and explicitly agrees. This screen is a hard requirement of the app's design.
 */
@Composable
fun ConsentScreen(onAgree: () -> Unit) {
    var checked by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Text(
            text = "Before you start",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(16.dp))

        Text(
            "Phone Manager is a personal tool for the owner of this device. Here is exactly " +
                "what it does — and does not do:",
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(Modifier.height(16.dp))

        Bullet("It reads your own call history and text messages so you can search and export them.")
        Bullet("It can record your own calls, but only when you turn that on. Recording always shows a persistent notification and plays an audible tone.")
        Bullet("Everything stays on this device. The app has no internet permission and cannot upload your data anywhere.")
        Bullet("You can delete any recording, and set recordings to auto-delete after a chosen period.")

        Spacer(Modifier.height(16.dp))
        Text(
            "Legal notice",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Call-recording consent laws vary by country and by US state; many require every " +
                "party to consent. Only use recording on your own line, and where it is legal for " +
                "you to do so. Do not install this app on a device you do not own or without the " +
                "knowledge of the people using it — doing so is illegal in most places.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(24.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = checked, onCheckedChange = { checked = it })
            Text(
                "I own this device and agree to use Phone Manager lawfully.",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        Spacer(Modifier.height(16.dp))
        Button(
            onClick = onAgree,
            enabled = checked,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("I Agree — Continue")
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun Bullet(text: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.Start
    ) {
        Text("•  ", style = MaterialTheme.typography.bodyLarge)
        Text(text, style = MaterialTheme.typography.bodyLarge)
    }
}
