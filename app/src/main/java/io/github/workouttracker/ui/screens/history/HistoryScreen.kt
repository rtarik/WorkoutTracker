package io.github.workouttracker.ui.screens.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.workouttracker.data.local.WorkoutEntity
import io.github.workouttracker.data.local.WorkoutType

@Composable
fun HistoryScreen(
    viewModel: HistoryViewModel = viewModel(factory = HistoryViewModel.Factory)
) {
    var selectedTab by remember { mutableStateOf(0) }
    val history by viewModel.history.collectAsState()
    val analytics by viewModel.analytics.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Analytics") }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("History") }
            )
        }

        when (selectedTab) {
            0 -> AnalyticsView(analytics)
            1 -> HistoryList(
                history = history,
                onDeleteWorkout = { viewModel.deleteWorkout(it) }
            )
        }
    }
}

@Composable
fun HistoryList(
    history: List<WorkoutEntity>,
    onDeleteWorkout: (WorkoutEntity) -> Unit
) {
    var workoutToDelete by remember { mutableStateOf<WorkoutEntity?>(null) }

    if (workoutToDelete != null) {
        AlertDialog(
            onDismissRequest = { workoutToDelete = null },
            title = { Text("Delete Workout") },
            text = { Text("Are you sure you want to delete this workout record? This cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        workoutToDelete?.let { onDeleteWorkout(it) }
                        workoutToDelete = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { workoutToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Simple grouping by date could be done here, but flat list for now
        items(history) { workout ->
            WorkoutHistoryItem(
                workout = workout,
                onDeleteClick = { workoutToDelete = it }
            )
        }
        
        if (history.isEmpty()) {
            item {
                Text(
                    text = "No workouts recorded yet.",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }
}

@Composable
fun WorkoutHistoryItem(
    workout: WorkoutEntity,
    onDeleteClick: (WorkoutEntity) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = workout.type.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = formatHistoryTimestamp(workout.timestamp),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                
                IconButton(onClick = { onDeleteClick(workout) }) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Workout",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            
            val details = buildString {
                when (workout.type) {
                    WorkoutType.RUNNING, WorkoutType.BIKING -> {
                        append("${workout.distanceKm} km")
                        if (workout.durationMillis > 0) {
                            append(" in ${workout.durationMillis / 60000} mins")
                        }
                    }
                    else -> {
                        append("${workout.reps} reps")
                        workout.variation?.let { append(" ($it)") }
                    }
                }
            }
            Text(text = details, style = MaterialTheme.typography.bodyMedium)
            
            if (!workout.notes.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Note: ${workout.notes}",
                    style = MaterialTheme.typography.bodySmall,
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                )
            }
        }
    }
}

@Composable
fun AnalyticsView(analytics: List<AnalyticsItem>) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(analytics) { item ->
            AnalyticsCard(item)
        }
        
        if (analytics.isEmpty()) {
            item {
                 Text(
                    text = "No data available for analytics.",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }
}

@Composable
fun AnalyticsCard(item: AnalyticsItem) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
         Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = item.type.name,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            Row(
                 modifier = Modifier.fillMaxWidth(),
                 horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Sessions", style = MaterialTheme.typography.labelMedium)
                    Text("${item.totalSessions}", style = MaterialTheme.typography.bodyLarge)
                }
                
                if (item.type == WorkoutType.RUNNING || item.type == WorkoutType.BIKING) {
                     Column {
                        Text("Distance", style = MaterialTheme.typography.labelMedium)
                        Text("${String.format("%.1f", item.totalDistance)} km", style = MaterialTheme.typography.bodyLarge)
                    }
                     Column {
                        Text("Duration", style = MaterialTheme.typography.labelMedium)
                        Text("${item.totalDuration / 60000} mins", style = MaterialTheme.typography.bodyLarge)
                    }
                } else {
                     Column {
                        Text("Total Reps", style = MaterialTheme.typography.labelMedium)
                        Text("${item.totalReps}", style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }
}

private fun formatHistoryTimestamp(timestamp: Long): String {
    val sdf = java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault())
    return sdf.format(java.util.Date(timestamp))
}
