package dev.ambitionsoftware.foqos.ui.screens

import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.ambitionsoftware.foqos.data.BlockedProfile
import dev.ambitionsoftware.foqos.data.BlockingStrategy
import dev.ambitionsoftware.foqos.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateProfileScreen(
    viewModel: MainViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    var profileName by remember { mutableStateOf("") }
    var selectedStrategy by remember { mutableStateOf(BlockingStrategy.MANUAL) }
    var showAppPicker by remember { mutableStateOf(false) }
    var selectedApps by remember { mutableStateOf(setOf<String>()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Create Profile") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                },
                actions = {
                    TextButton(
                        onClick = {
                            if (profileName.isNotBlank()) {
                                val profile = BlockedProfile(
                                    name = profileName,
                                    strategy = selectedStrategy,
                                    blockedPackageNames = selectedApps.toList()
                                )
                                viewModel.createProfile(profile)
                                onNavigateBack()
                            }
                        },
                        enabled = profileName.isNotBlank()
                    ) {
                        Text("Save")
                    }
                }
            )
        }
    ) { padding ->
        if (showAppPicker) {
            AppPickerDialog(
                selectedApps = selectedApps,
                onAppsSelected = { apps ->
                    selectedApps = apps
                    showAppPicker = false
                },
                onDismiss = { showAppPicker = false }
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                OutlinedTextField(
                    value = profileName,
                    onValueChange = { profileName = it },
                    label = { Text("Profile Name") },
                    placeholder = { Text("e.g., Work, Study, Sleep") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }

            item {
                Text(
                    text = "Blocking Strategy",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            item {
                BlockingStrategy.values().forEach { strategy ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedStrategy = strategy }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedStrategy == strategy,
                            onClick = { selectedStrategy = strategy }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = strategy.name.replace("_", " "),
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                text = getStrategyDescription(strategy),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Apps to Block",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showAppPicker = true }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (selectedApps.isEmpty()) "Select apps" else "${selectedApps.size} apps selected",
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                        Icon(Icons.Default.ChevronRight, contentDescription = null)
                    }
                }
            }
        }
    }
}

@Composable
fun AppPickerDialog(
    selectedApps: Set<String>,
    onAppsSelected: (Set<String>) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val packageManager = context.packageManager

    val installedApps = remember {
        packageManager.getInstalledApplications(PackageManager.GET_META_DATA)
            .filter { (it.flags and ApplicationInfo.FLAG_SYSTEM) == 0 } // Only user apps
            .sortedBy { it.loadLabel(packageManager).toString() }
    }

    var selected by remember { mutableStateOf(selectedApps) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select Apps to Block") },
        text = {
            LazyColumn {
                items(installedApps) { app ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selected = if (selected.contains(app.packageName)) {
                                    selected - app.packageName
                                } else {
                                    selected + app.packageName
                                }
                            }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = selected.contains(app.packageName),
                            onCheckedChange = null
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = app.loadLabel(packageManager).toString(),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onAppsSelected(selected) }) {
                Text("Done")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

fun getStrategyDescription(strategy: BlockingStrategy): String {
    return when (strategy) {
        BlockingStrategy.NFC -> "Start and stop by scanning the same NFC tag"
        BlockingStrategy.QR_CODE -> "Start and stop by scanning the same QR code"
        BlockingStrategy.MANUAL -> "Start and stop manually from the app"
        BlockingStrategy.NFC_MANUAL -> "Start manually, stop with NFC tag"
        BlockingStrategy.QR_MANUAL -> "Start manually, stop with QR code"
    }
}
