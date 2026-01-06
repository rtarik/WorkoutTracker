package io.github.workouttracker.ui.screens.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.workouttracker.data.local.AppTheme

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = viewModel(factory = SettingsViewModel.Factory)
) {
    var showResetDialog by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        Text(
            text = "Settings",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Units
        SettingItem(title = "Units", description = "Metric (km)") {
             Switch(checked = true, onCheckedChange = {})
        }
        
        HorizontalDivider()

        // Theme
        val currentTheme by viewModel.currentTheme.collectAsState()
        SettingItem(title = "Theme", description = currentTheme.name) {
             // ... (Dialog logic omitted for brevity in replace, keep existing)
             // Re-implementing dialog logic here to ensure context is correct as I'm replacing the block
             var showThemeDialog by remember { mutableStateOf(false) }
             
             TextButton(onClick = { showThemeDialog = true }) {
                 Text("Change")
             }
             
             if (showThemeDialog) {
                 ThemeSelectionDialog(
                     currentTheme = currentTheme,
                     onThemeSelected = { 
                         viewModel.updateTheme(it)
                         showThemeDialog = false
                     },
                     onDismiss = { showThemeDialog = false }
                 )
             }
        }
        
        HorizontalDivider()
        
        // Defaults
        Text(
            text = "Default Workout Values",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
        )
        
        // Strength Defaults
        val pushupsReps by viewModel.defaultPushups.collectAsState()
        val pullupsReps by viewModel.defaultPullups.collectAsState()
        val squatsReps by viewModel.defaultSquats.collectAsState()
        
        DefaultValueItem(
            label = "Pushups Reps", 
            value = pushupsReps, 
            onValueChange = { viewModel.updateDefaultStrength("pushups", it) }
        )
        DefaultValueItem(
            label = "Pullups Reps", 
            value = pullupsReps, 
            onValueChange = { viewModel.updateDefaultStrength("pullups", it) }
        )
        DefaultValueItem(
            label = "Squats Reps", 
            value = squatsReps, 
            onValueChange = { viewModel.updateDefaultStrength("squats", it) }
        )
        
        // Cardio Defaults
        val runDist by viewModel.defaultRunningDistance.collectAsState()
        val runDur by viewModel.defaultRunningDuration.collectAsState()
        val bikeDist by viewModel.defaultBikingDistance.collectAsState()
        val bikeDur by viewModel.defaultBikingDuration.collectAsState()
        
        DefaultCardioItem(
            label = "Running Input",
            dist = runDist,
            dur = runDur,
            onDistChange = { viewModel.updateDefaultCardio("running", it, runDur) },
            onDurChange = { viewModel.updateDefaultCardio("running", runDist, it) }
        )
        
        DefaultCardioItem(
            label = "Biking Input",
            dist = bikeDist,
            dur = bikeDur,
            onDistChange = { viewModel.updateDefaultCardio("biking", it, bikeDur) },
            onDurChange = { viewModel.updateDefaultCardio("biking", bikeDist, it) }
        )

        HorizontalDivider()
        
        // Export
        SettingItem(title = "Export Data", description = "Save detailed logs to CSV (Coming Soon)") {
            // Placeholder
        }
        
        HorizontalDivider()
        
        // Dangerous Zone
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = { showResetDialog = true },
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.DeleteForever, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Reset All Data")
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset All Data") },
            text = { Text("Are you sure? This will delete all workout history and goals. This action cannot be undone.") },
            confirmButton = {
                Button(
                    onClick = { 
                        viewModel.resetAllData()
                        showResetDialog = false 
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun ThemeSelectionDialog(
    currentTheme: AppTheme,
    onThemeSelected: (AppTheme) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select Theme") },
        text = {
            Column {
                AppTheme.values().forEach { theme ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onThemeSelected(theme) }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = (theme == currentTheme),
                            onClick = { onThemeSelected(theme) }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when(theme) {
                                AppTheme.Orange -> "Energetic Orange"
                                AppTheme.Blue -> "Ocean Blue"
                                AppTheme.Cyberpunk -> "Neon Cyberpunk"
                            },
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun DefaultValueItem(
    label: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.width(100.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
    }
}

@Composable
fun DefaultCardioItem(
    label: String,
    dist: String,
    dur: String,
    onDistChange: (String) -> Unit,
    onDurChange: (String) -> Unit
) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            OutlinedTextField(
                value = dist,
                onValueChange = onDistChange,
                label = { Text("km") },
                modifier = Modifier.weight(1f).padding(end = 8.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            OutlinedTextField(
                value = dur,
                onValueChange = onDurChange,
                label = { Text("min") },
                modifier = Modifier.weight(1f).padding(start = 8.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
        }
    }
}

@Composable
fun SettingItem(title: String, description: String, trailing: @Composable () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(text = description, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
        }
        trailing()
    }
}
