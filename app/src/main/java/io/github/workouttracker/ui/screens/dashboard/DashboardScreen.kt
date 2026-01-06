package io.github.workouttracker.ui.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun DashboardScreen(
    onRecordClick: () -> Unit,
    onStatsClick: () -> Unit,
    viewModel: DashboardViewModel = viewModel(factory = DashboardViewModel.Factory),
    goalsViewModel: io.github.workouttracker.ui.screens.goals.GoalsViewModel = viewModel(factory = io.github.workouttracker.ui.screens.goals.GoalsViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()
    // State for scrolling
    // No redundant state needed


    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // App Header
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = io.github.workouttracker.ui.theme.CustomIcons.Barbell, // Updated to match launcher
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Workout Tracker",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // Today's Progress Section
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(
                text = "Today's Progress",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.secondary
            )
    
            // Row 1: Pushups, Pullups, Squats
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatCard(
                    title = "Pushups",
                    value = "${uiState.pushupsToday}",
                    icon = io.github.workouttracker.ui.theme.CustomIcons.Pushups,
                    modifier = Modifier.weight(1f),
                    onClick = { viewModel.selectType(io.github.workouttracker.data.local.WorkoutType.PUSHUPS) },
                    isSelected = uiState.selectedType == io.github.workouttracker.data.local.WorkoutType.PUSHUPS
                )
                StatCard(
                    title = "Pullups",
                    value = "${uiState.pullupsToday}",
                    icon = io.github.workouttracker.ui.theme.CustomIcons.Pullups,
                    modifier = Modifier.weight(1f),
                    onClick = { viewModel.selectType(io.github.workouttracker.data.local.WorkoutType.PULLUPS) },
                    isSelected = uiState.selectedType == io.github.workouttracker.data.local.WorkoutType.PULLUPS
                )
                StatCard(
                    title = "Squats",
                    value = "${uiState.squatsToday}",
                    icon = io.github.workouttracker.ui.theme.CustomIcons.Squats,
                    modifier = Modifier.weight(1f),
                    onClick = { viewModel.selectType(io.github.workouttracker.data.local.WorkoutType.SQUATS) },
                    isSelected = uiState.selectedType == io.github.workouttracker.data.local.WorkoutType.SQUATS
                )
            }
            
            // Row 2: Running, Biking
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                 StatCard(
                    title = "Running",
                    value = "${String.format("%.1f", uiState.runDistanceToday)} km",
                    icon = io.github.workouttracker.ui.screens.record.getIconForType(io.github.workouttracker.data.local.WorkoutType.RUNNING),
                    modifier = Modifier.weight(1f),
                    onClick = { viewModel.selectType(io.github.workouttracker.data.local.WorkoutType.RUNNING) },
                    isSelected = uiState.selectedType == io.github.workouttracker.data.local.WorkoutType.RUNNING
                )
                 StatCard(
                    title = "Biking",
                    value = "${String.format("%.1f", uiState.bikeDistanceToday)} km",
                    icon = io.github.workouttracker.ui.screens.record.getIconForType(io.github.workouttracker.data.local.WorkoutType.BIKING),
                    modifier = Modifier.weight(1f),
                    onClick = { viewModel.selectType(io.github.workouttracker.data.local.WorkoutType.BIKING) },
                    isSelected = uiState.selectedType == io.github.workouttracker.data.local.WorkoutType.BIKING
                )
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))

        // Selected Activity Progression Chart
        val selectedType = uiState.selectedType
        val isDistance = selectedType == io.github.workouttracker.data.local.WorkoutType.RUNNING || selectedType == io.github.workouttracker.data.local.WorkoutType.BIKING
        val unit = if (isDistance) "km" else "reps"

        Text(
            text = "Last 7 days ${selectedType.name.lowercase()}",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.secondary
        )
        
        // Always show the chart
        WeeklyActivityChart(
            activity = uiState.weeklyActivity,
            unit = unit
        )
        
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun WeeklyActivityChart(
    activity: Map<java.time.DayOfWeek, Double>, 
    unit: String
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth().height(200.dp) // Provide more height for chart
    ) {
        Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
            // Chart Area
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                // Last 7 days order
                val today = java.time.LocalDate.now()
                val days = (6 downTo 0).map { today.minusDays(it.toLong()).dayOfWeek }
                
                val maxVal = (activity.values.maxOrNull() ?: 1.0).coerceAtLeast(1.0)
                
                days.forEach { day ->
                    val value = activity[day] ?: 0.0
                    val heightFraction = (value.toFloat() / maxVal.toFloat()).coerceIn(0.05f, 1f)
                    
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom,
                        modifier = Modifier.weight(1f)
                    ) {
                        // Value Label (optional, if space permits, or maybe just on max)
                        if (value > 0) {
                            Text(
                                text = if(unit == "km") String.format("%.1f", value) else value.toInt().toString(),
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                        
                        androidx.compose.foundation.layout.Box(
                            modifier = Modifier
                                .width(12.dp) // Slightly wider bars
                                .fillMaxHeight(fraction = heightFraction) 
                                .background(
                                    color = if (value > 0.0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha=0.5f),
                                    shape = androidx.compose.foundation.shape.RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)
                                )
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // X-Axis Labels
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                 val today = java.time.LocalDate.now()
                 val days = (6 downTo 0).map { today.minusDays(it.toLong()).dayOfWeek }
                 days.forEach { day ->
                     Text(
                        text = day.name.take(1),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                 }
            }
        }
    }
}

@Composable
fun RecentActivityItem(workout: io.github.workouttracker.data.local.WorkoutEntity) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = io.github.workouttracker.ui.screens.record.getIconForType(workout.type),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = workout.type.name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = java.time.format.DateTimeFormatter.ofPattern("MMM dd, HH:mm").format(
                        java.time.Instant.ofEpochMilli(workout.timestamp).atZone(java.time.ZoneId.systemDefault())
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = if (workout.reps > 0) "${workout.reps} reps" else "${String.format("%.1f", workout.distanceKm)} km",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    isSelected: Boolean = false
) {
    Card(
        modifier = modifier.clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
        ),
        border = if (isSelected) androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(), // Ensure content centers properly
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha=0.7f) else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
