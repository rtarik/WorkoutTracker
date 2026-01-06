package io.github.workouttracker.ui.screens.goals

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.foundation.background
import androidx.compose.material3.HorizontalDivider
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.workouttracker.data.local.GoalEntity
import io.github.workouttracker.data.local.WorkoutType

@Composable
fun GoalsScreen(
    viewModel: GoalsViewModel = viewModel(factory = GoalsViewModel.Factory)
) {
    val goalsWithProgress by viewModel.goalsWithProgress.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedGoalForDetail by remember { mutableStateOf<GoalEntity?>(null) } // State for details dialog

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add Goal")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Your Goals",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 100.dp)
            ) {
                val groupedGoals = goalsWithProgress.groupBy { it.goal.type }
                
                // We want to iterate in sorting order, but the map keys might not be sorted if we just iterate map.
                // However, goalsWithProgress is already sorted, so groupBy preserves order of First Appearance usually, 
                // but let's be explicit or rely on the list order.
                // Since the list `goalsWithProgress` is sorted by Type then Frequency,
                // the `groupedGoals` map's iteration order should follow insertion order in Kotlin (LinkedHashMap).
                // So checking `goalsWithProgress` order is maintained.
                
                items(groupedGoals.keys.toList()) { type ->
                    val goalsForType = groupedGoals[type] ?: emptyList()
                    if (goalsForType.isNotEmpty()) {
                        GoalGroupCard(
                            type = type, 
                            goals = goalsForType,
                            onDelete = { viewModel.deleteGoal(it) },
                            onClick = { selectedGoalForDetail = it }
                        )
                    }
                }

                if (goalsWithProgress.isEmpty()) {
                    item {
                        Text("No goals set. Tap + to add one.")
                    }
                }
            }
        }
        
        if (showAddDialog) {
            AddGoalDialog(
                viewModel = viewModel,
                onDismiss = { showAddDialog = false },
                onConfirm = { 
                    viewModel.addGoal { showAddDialog = false }
                }
            )
        }
        
        selectedGoalForDetail?.let { goal ->
            GoalDetailsDialog(
                goal = goal,
                viewModel = viewModel,
                onDismiss = { selectedGoalForDetail = null }
            )
        }
    }
}

@Composable
fun GoalGroupCard(
    type: WorkoutType,
    goals: List<GoalWithProgress>,
    onDelete: (GoalEntity) -> Unit,
    onClick: (GoalEntity) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            // Compact Header: Icon + Type Name
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Icon(
                    imageVector = io.github.workouttracker.ui.screens.record.getIconForType(type),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = type.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            
            goals.forEachIndexed { index, item ->
                if (index > 0) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                }
                GoalItemRow(item = item, onDelete = { onDelete(item.goal) }, onClick = { onClick(item.goal) })
            }
        }
    }
}

@Composable
fun GoalItemRow(item: GoalWithProgress, onDelete: () -> Unit, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        // No Card wrapper here
        // Row: Frequency --- Streak + Actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = item.goal.frequency.lowercase().replaceFirstChar { if (it.isLowerCase()) it.titlecase(java.util.Locale.getDefault()) else it.toString() },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (item.isCompleted) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Completed",
                        tint = MaterialTheme.colorScheme.primary
                    )
                } else if (item.streak > 0) {
                    Text(
                        text = "${item.streak}", 
                        style = MaterialTheme.typography.bodySmall, 
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                    Icon(
                        imageVector = Icons.Default.Whatshot,
                        contentDescription = "Streak",
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.height(16.dp)
                    )
                } else {
                    IconButton(onClick = onDelete, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(4.dp))
        
        // Progress Row
        val target = if (item.goal.targetReps > 0) item.goal.targetReps.toDouble() else item.goal.targetDistanceKm
        val unit = if (item.goal.targetReps > 0) "reps" else "km"
        val currentText = if (item.goal.targetReps > 0) item.currentAmount.toInt().toString() else String.format("%.1f", item.currentAmount)
        val targetText = if (item.goal.targetReps > 0) target.toInt().toString() else String.format("%.1f", target)
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$currentText / $targetText $unit",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.width(100.dp)
            )
            
            // Custom Progress Bar to avoid M3 "dot" and gap artifacts
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .weight(1f)
                    .height(8.dp)
                    .background(
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(4.dp)
                    )
            ) {
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction = item.progressPercent.coerceIn(0f, 1f))
                        .fillMaxSize()
                        .background(
                            color = if (item.isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(4.dp)
                        )
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddGoalDialog(
    viewModel: GoalsViewModel,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Set New Goal") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // Type Selection
                var expanded by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = viewModel.selectedType.name,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Workout Type") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        WorkoutType.values().forEach { type ->
                            DropdownMenuItem(
                                text = { Text(type.name) },
                                onClick = { 
                                    viewModel.selectedType = type
                                    expanded = false
                                }
                            )
                        }
                    }
                }
                
                // Inputs based on type
                val isCardio = viewModel.selectedType == WorkoutType.RUNNING || viewModel.selectedType == WorkoutType.BIKING
                if (isCardio) {
                    OutlinedTextField(
                        value = viewModel.targetDistance,
                        onValueChange = { viewModel.targetDistance = it },
                        label = { Text("Target Distance (km)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                } else {
                    OutlinedTextField(
                        value = viewModel.targetReps,
                        onValueChange = { viewModel.targetReps = it },
                        label = { Text("Target Reps") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
                
                Text("Frequency:", modifier = Modifier.padding(top = 8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("DAILY", "WEEKLY", "MONTHLY").forEach { freq ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = viewModel.frequency == freq,
                                onClick = { viewModel.frequency = freq }
                            )
                            Text(text = freq.take(1) + freq.drop(1).lowercase())
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onConfirm) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalDetailsDialog(
    goal: GoalEntity,
    viewModel: GoalsViewModel,
    onDismiss: () -> Unit
) {
    var history by remember { mutableStateOf<List<io.github.workouttracker.ui.screens.goals.HistoryStatus>>(emptyList()) }
    
    androidx.compose.runtime.LaunchedEffect(goal) {
        history = viewModel.getGoalHistory(goal)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { 
            Column {
                Text(text = goal.type.name, style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "${goal.frequency.lowercase().replaceFirstChar { if (it.isLowerCase()) it.titlecase(java.util.Locale.getDefault()) else it.toString() }} History (${java.time.LocalDate.now().year})", 
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            if (history.isEmpty()) {
                androidx.compose.foundation.layout.Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                    androidx.compose.material3.CircularProgressIndicator()
                }
            } else {
                if (goal.frequency == "DAILY") {
                    // GitHub style heatmap
                    Column {
                        // Title handled in dialog title
                        androidx.compose.foundation.lazy.grid.LazyVerticalGrid(
                            columns = androidx.compose.foundation.lazy.grid.GridCells.Adaptive(minSize = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.height(300.dp)
                        ) {
                                 items(history) { status ->
                                     val isToday = status.date == java.time.LocalDate.now()
                                     val progress = (status.value / status.target).coerceAtLeast(0.0)
                                     
                                     // Determine color based on progress
                                     val baseColor = MaterialTheme.colorScheme.primary
                                     val zeroColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f)
                                     
                                     val cellColor = when {
                                         progress <= 0.0 -> zeroColor
                                         progress < 1.0 -> baseColor.copy(alpha = (0.3 + 0.7 * progress).toFloat())
                                         progress >= 1.0 -> {
                                              // For overachievement, we want a "darker hue".
                                              // Simple way: mix with black or just use a different color if available.
                                              // Let's replicate "darker": multiply RGB components.
                                              if (progress >= 1.5) {
                                                   // "Super hot" / Darker
                                                   androidx.compose.ui.graphics.Color(
                                                       red = baseColor.red * 0.7f,
                                                       green = baseColor.green * 0.7f,
                                                       blue = baseColor.blue * 0.7f,
                                                       alpha = 1f
                                                   )
                                              } else {
                                                  // Met goal
                                                  baseColor
                                              }
                                         }
                                         else -> baseColor
                                     }

                                     androidx.compose.foundation.layout.Box(
                                         modifier = Modifier
                                             .size(20.dp)
                                             .background(
                                                 color = cellColor,
                                                 shape = androidx.compose.foundation.shape.RoundedCornerShape(2.dp)
                                             )
                                             .then(
                                                 if (isToday) {
                                                     Modifier.border(
                                                         2.dp, 
                                                         MaterialTheme.colorScheme.tertiary, 
                                                         androidx.compose.foundation.shape.RoundedCornerShape(2.dp)
                                                     )
                                                 } else Modifier
                                             )
                                     )
                                 }
                        }
                    }
                } else {
                    // List view for Weekly/Monthly
                    LazyColumn(modifier = Modifier.height(300.dp)) {
                        items(history) { status -> 
                            val isCurrentPostion = status == history.last() // Simple check for now as list is chronological up to today
                            
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(text = status.date.toString())
                                    if (isCurrentPostion) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "(Current)",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.tertiary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                
                                if (status.isMet) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = "Met", tint = MaterialTheme.colorScheme.primary)
                                } else {
                                    Text(
                                        text = "${status.value.toInt()} / ${status.target.toInt()}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                            HorizontalDivider()
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}
