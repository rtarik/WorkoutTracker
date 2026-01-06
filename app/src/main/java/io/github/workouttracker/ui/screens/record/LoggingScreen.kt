package io.github.workouttracker.ui.screens.record

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.workouttracker.data.local.WorkoutType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoggingScreen(
    type: WorkoutType,
    onNavigateBack: () -> Unit,
    viewModel: LoggingViewModel = viewModel(factory = LoggingViewModel.Factory)
) {
    // Variations configuration
    val variations = remember(type) {
        when (type) {
            WorkoutType.PUSHUPS -> listOf("Regular", "Diamond", "Half-rep")
            WorkoutType.PULLUPS -> listOf("Overhand", "Chin-up")
            else -> emptyList()
        }
    }
    
    // Set default variation if available and not set
    LaunchedEffect(type) {
        if (variations.isNotEmpty() && viewModel.selectedVariation.isEmpty()) {
            viewModel.selectedVariation = variations.first()
        }
        
        // Load default values (only if inputs are empty, to check freshness?)
        // Actually, just load it once on entry.
        if (viewModel.repsInput.isEmpty() && viewModel.distanceInput.isEmpty()) {
             viewModel.loadDefaults(type)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Log ${type.name.lowercase().capitalize()}") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val isCardio = type == WorkoutType.RUNNING || type == WorkoutType.BIKING
            
            if (isCardio) {
                // Cardio Inputs
                OutlinedTextField(
                    value = viewModel.distanceInput,
                    onValueChange = { viewModel.distanceInput = it },
                    label = { Text("Distance (km)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = viewModel.durationOnput,
                    onValueChange = { viewModel.durationOnput = it },
                    label = { Text("Duration (minutes)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                // Strength Inputs
                OutlinedTextField(
                    value = viewModel.repsInput,
                    onValueChange = { viewModel.repsInput = it },
                    label = { Text("Reps") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                    modifier = Modifier.fillMaxWidth()
                )
                
                // Variation Dropdown (if applicable)
                if (variations.isNotEmpty()) {
                    var expanded by remember { mutableStateOf(false) }
                    
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = viewModel.selectedVariation,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Variation") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            variations.forEach { label ->
                                DropdownMenuItem(
                                    text = { Text(label) },
                                    onClick = { 
                                        viewModel.selectedVariation = label 
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Notes (Common)
            OutlinedTextField(
                value = viewModel.notesInput,
                onValueChange = { viewModel.notesInput = it },
                label = { Text("Notes (Optional)") },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )

            // Save Button
            Button(
                onClick = {
                    viewModel.saveWorkout(type) {
                        onNavigateBack() // Or navigate to dashboard if requested, but "return to dashboard or add another". Back is fine.
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Icon(Icons.Default.Check, contentDescription = null)
                Text(" Save Workout", modifier = Modifier.padding(start = 8.dp))
            }
        }
    }
}

// Helper extension
fun String.capitalize() = replaceFirstChar { it.uppercase() }
