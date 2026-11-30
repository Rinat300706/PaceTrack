package com.example.pacetrack

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Card
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.ui.res.stringResource
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableStateOf


fun formatDistance(metres: Double): String {
    return String.format(Locale.ROOT, "%.2f km", metres / 1000)
}

fun formatPace(secondsPerKm: Long?): String {
    if (secondsPerKm == null) return "--"
    return String.format(Locale.ROOT, "%d:%02d /km", secondsPerKm / 60, secondsPerKm % 60)
}

fun formatDate(millis: Long): String {
    return SimpleDateFormat("d MMM yyyy, HH:mm", Locale.getDefault()).format(Date(millis))
}

@Composable
fun HistoryStat(
    label: String,
    value: String
) {
    Column {
        Text(
            text = label,
            fontWeight = FontWeight.Bold
        )

        Text(text = value)
    }
}

@Composable
fun HistoryCard(
    title: String,
    distance: String,
    time: String,
    pace: String,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                HistoryStat(
                    stringResource(R.string.history_distance),
                    distance
                )

                HistoryStat(
                    stringResource(R.string.history_time),
                    time
                )

                HistoryStat(
                    stringResource(R.string.history_pace),
                    pace
                )

            }

            // Delete button at the bottom right of the card.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onDelete) {
                    Text(stringResource(R.string.history_delete))
                }
            }
        }
    }
}


@Composable
fun EmptyHistoryMessage() {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = stringResource(R.string.history_empty_title),
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )

            Text(
                text = stringResource(R.string.history_empty_message),
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}


@Composable
fun HistoryScreen(
    activityType: String? = null,
    viewModel: WorkoutViewModel = viewModel()
) {
    val workouts by viewModel.allWorkouts.collectAsState(initial = emptyList())

    // The workout waiting for the user to confirm deleting it.
    val workoutToDelete = remember { mutableStateOf<WorkoutSession?>(null) }

    // Ask before deleting so a mis-tap does not remove a workout.
    workoutToDelete.value?.let { workout ->
        AlertDialog(
            onDismissRequest = { workoutToDelete.value = null },
            text = { Text(stringResource(R.string.history_delete_confirm)) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteWorkout(workout)
                    workoutToDelete.value = null
                }) {
                    Text(stringResource(R.string.history_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { workoutToDelete.value = null }) {
                    Text(stringResource(R.string.history_cancel))
                }
            }
        )
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.history_title),
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp
            )

            Text(stringResource(R.string.history_subtitle))

            val filter_options = listOf("All", "Walk", "Run")
            val selected_filter = remember {
                mutableIntStateOf(filter_options.indexOf(activityType).coerceAtLeast(0))
            }


            RadioButtonGroup(
                radio_options = listOf(
                    stringResource(R.string.history_all),
                    stringResource(R.string.history_walk),
                    stringResource(R.string.history_run)
                ),
                selected = selected_filter.intValue
            ) {
                selected_filter.intValue = it
            }


            val shown_workouts =
                if (selected_filter.intValue == 0) workouts
                else workouts.filter { it.activityType == filter_options[selected_filter.intValue] }

            if (shown_workouts.isEmpty()) {
                EmptyHistoryMessage()
            } else {

                for (workout in shown_workouts) {

                    // Translate the activity name for display only.
                    val activityLabel = when (workout.activityType) {
                        "Walk" -> stringResource(R.string.history_walk)
                        "Run" -> stringResource(R.string.history_run)
                        else -> workout.activityType
                    }

                    HistoryCard(
                        title = "$activityLabel - ${formatDate(workout.startTime)}",
                        distance = formatDistance(workout.distanceMetres),
                        time = formatElapsedTime(workout.durationMillis),
                        pace = formatPace(workout.averagePaceSecondsPerKm),
                        onDelete = { workoutToDelete.value = workout }
                    )
                }

            }
        }
    }
}