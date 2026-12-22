package com.example.workouttracker.ui.history

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.workouttracker.data.WeightUnit
import com.example.workouttracker.ui.formatDate
import com.example.workouttracker.ui.formatDuration
import com.example.workouttracker.ui.formatVolume
import com.example.workouttracker.ui.workout.DeleteSwipeBackground

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
   modifier: Modifier = Modifier,
   viewModel: HistoryViewModel = viewModel(
      factory = HistoryViewModel.Factory
   ),
   onWorkoutClick: (Long) -> Unit = {}
) {
   val uiState by viewModel.uiState.collectAsStateWithLifecycle()

   val workoutToDelete = uiState.workoutToDelete
   if (workoutToDelete != null) {
      DeleteWorkoutDialog(
         workoutName = workoutToDelete.name,
         onConfirm = {
            viewModel.deleteWorkout(workoutToDelete)
            viewModel.hideDeleteDialog()
         },
         onDismiss = { viewModel.hideDeleteDialog() }
      )
   }

   Scaffold(
      topBar = {
         TopAppBar(
            title = { Text("History") },
            colors = TopAppBarDefaults.topAppBarColors(
               containerColor = MaterialTheme.colorScheme.primaryContainer
            )
         )
      }
   ) { innerPadding ->
      if (uiState.workouts.isEmpty()) {
         Text(
            text = "No workouts yet. Start your first one from the Home screen!",
            textAlign = TextAlign.Center,
            modifier = modifier
               .padding(innerPadding)
               .fillMaxWidth()
               .padding(32.dp)
         )
      } else {
         LazyColumn(
            contentPadding = PaddingValues(16.dp),
            modifier = modifier
               .padding(innerPadding)
               .fillMaxSize()
         ) {
            items(
               items = uiState.workouts,
               key = { summary -> summary.workout.id }
            ) { summary ->
               SwipeableHistoryItem(
                  summary = summary,
                  weightUnit = uiState.weightUnit,
                  confirmDelete = uiState.confirmDelete,
                  onDelete = { viewModel.deleteWorkout(it.workout) },
                  onAskToDelete = { viewModel.showDeleteDialog(it.workout) },
                  onClick = { onWorkoutClick(summary.workout.id) },
                  modifier = Modifier.animateItem()
               )
            }
         }
      }
   }
}

// Swipe right to delete (Ch. 6.3), with an optional confirmation dialog (Ch. 9.4)
@Composable
fun SwipeableHistoryItem(
   summary: WorkoutSummary,
   weightUnit: WeightUnit,
   confirmDelete: Boolean,
   onDelete: (WorkoutSummary) -> Unit,
   onAskToDelete: (WorkoutSummary) -> Unit,
   onClick: () -> Unit,
   modifier: Modifier = Modifier
) {
   val currentSummary by rememberUpdatedState(summary)
   val currentConfirmDelete by rememberUpdatedState(confirmDelete)

   val dismissState = rememberSwipeToDismissBoxState(
      confirmValueChange = {
         if (it == SwipeToDismissBoxValue.StartToEnd) {
            if (currentConfirmDelete) {
               // Show the dialog and return false, so the item slides back into
               // place instead of disappearing. It's only removed if the user taps Yes.
               onAskToDelete(currentSummary)
               false
            } else {
               // Delete immediately
               onDelete(currentSummary)
               true
            }
         } else {
            false
         }
      }
   )

   SwipeToDismissBox(
      state = dismissState,
      backgroundContent = { DeleteSwipeBackground(dismissState) },
      enableDismissFromEndToStart = false,
      modifier = modifier.padding(vertical = 4.dp)
   ) {
      HistoryCard(summary, weightUnit, onClick)
   }
}

@Composable
fun HistoryCard(
   summary: WorkoutSummary,
   weightUnit: WeightUnit,
   onClick: () -> Unit
) {
   Card(
      modifier = Modifier
         .fillMaxWidth()
         .clickable(onClick = onClick)
   ) {
      Column(modifier = Modifier.padding(16.dp)) {
         Text(summary.workout.name, fontSize = 20.sp, fontWeight = FontWeight.Bold)
         Text(
            "${formatDate(summary.workout.startTime)} · ${formatDuration(summary.workout.durationSeconds)}",
            style = MaterialTheme.typography.bodyMedium
         )
         val exerciseWord = if (summary.exerciseCount == 1) "exercise" else "exercises"
         val setWord = if (summary.setCount == 1) "set" else "sets"
         Text(
            "${summary.exerciseCount} $exerciseWord · ${summary.setCount} $setWord · " +
               "${formatVolume(summary.totalVolume, weightUnit)} total",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 4.dp)
         )
      }
   }
}
