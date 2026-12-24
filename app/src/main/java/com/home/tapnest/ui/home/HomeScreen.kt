package com.home.tapnest.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material3.OutlinedTextField

@Composable
fun HomeScreen(
    state: HomeUiState,
    onRefreshNfc: () -> Unit,
    onAutomationIdChange: (String) -> Unit,
    onArmNfcWrite: () -> Unit,
    onCancelNfcWrite: () -> Unit,
    onConnectGoogleHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(12.dp))
                Text("TapNest", style = MaterialTheme.typography.headlineLarge)
                Text(
                    text = "Your smart home, one tap away.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("GOOGLE HOME", style = MaterialTheme.typography.labelMedium)
                        Text(
                            state.googleHomeStatus,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Button(
                            onClick = onConnectGoogleHome,
                            enabled = !state.isRequestingGoogleHomePermissions,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                if (state.isRequestingGoogleHomePermissions) {
                                    "Connecting…"
                                } else "Connect to Google Home"
                            )
                        }
                        state.googleHomeDeviceError?.let { error ->
                            Text(
                                "Error connecting to Google Home: $error",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("Your Smart Home", style = MaterialTheme.typography.labelMedium)
                        Text(
                            state.googleHomeStructureName ?: "No Google Home structure available",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        if (state.isLoadingGoogleHomeDevices) {
                            Text(
                                "Discovering devices…",
                            )
                        }
                        state.googleHomeError?.let {
                            Text(
                                it,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        if (
                            !state.isLoadingGoogleHomeDevices &&
                            state.googleHomeDevices.isEmpty() &&
                            state.googleHomeDeviceError == null
                        ) {
                            Text("No devices connected to Google Home")
                        }
                        state.googleHomeDevices.forEach { device ->
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    device.name,
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = buildString {
                                        append(device.roomName ?: "Unassigned room")
                                        append(" • ")
                                        append(
                                            if (device.isMatterDevice) {
                                                "Matter device"
                                            } else {
                                                "Other Google Home device"
                                            }
                                        )
                                    },
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("NFC STATUS", style = MaterialTheme.typography.labelMedium)
                        Text(
                            state.nfcStatus.message,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = if (state.nfcStatus.isSupported) "Hardware detected" else "No NFC hardware",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = if (state.nfcStatus.isEnabled) "NFC enabled" else "NFC disabled",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Button(onClick = onRefreshNfc) {
                            Text("Refresh NFC status")
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "Your automations",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "Automations connected to TapNest will appear here.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (state.isLoading) {
                item { Text("Loading automations…") }
            } else if (state.errorMessage != null) {
                item {
                    Text(state.errorMessage, color = MaterialTheme.colorScheme.error)
                }
            } else if (state.automations.isEmpty()) {
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                "No automations yet",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Connect Google Home to discover your devices and start creating automations.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(state.automations, key = { it.id }) { automation ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                automation.name,
                                style = MaterialTheme.typography.titleMedium
                            )
                            automation.description?.let {
                                Text(it, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            "NFC TAG READER",
                            style = MaterialTheme.typography.labelMedium
                        )
                        Text(
                            "Hold an NFC tag near your phone.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        state.lastScannedTag?.let { tag ->
                            Text(
                                "TapNest tag detected!",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text("Automation ID: ${tag.automationId}")
                        }
                        state.nfcReadError?.let { error ->
                            Text(
                                "Error reading NFC tag: $error",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            "NFC TAG WRITER",
                            style = MaterialTheme.typography.labelMedium
                        )
                        Text(
                            "Write an automation ID to an NFC tag.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        OutlinedTextField(
                            value = state.automationIdInput,
                            onValueChange = onAutomationIdChange,
                            label = { Text("Automation ID") },
                            placeholder = { Text("e.g. kitchen-lights-on") },
                            singleLine = true,
                            enabled = state.pendingNfcWrite == null,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = onArmNfcWrite,
                            enabled = state.nfcStatus.isSupported &&
                                    state.nfcStatus.isEnabled &&
                                    state.pendingNfcWrite == null,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Write to NFC tag")
                        }
                        if (state.pendingNfcWrite != null) {
                            Text(
                                "Ready to write: ${state.pendingNfcWrite.automationId}",
                                color = MaterialTheme.colorScheme.primary
                            )
                            Button(
                                onClick = onCancelNfcWrite,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Cancel")
                            }
                        }
                        state.nfcWriteMessage?.let { message ->
                            Text(
                                message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        state.nfcWriteError?.let { error ->
                            Text(
                                "Error writing to NFC tag: $error",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }

        }
    }
}
