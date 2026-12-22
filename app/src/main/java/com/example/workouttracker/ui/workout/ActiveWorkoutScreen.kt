package com.example.workouttracker.ui.workout

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxState
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.workouttracker.data.WeightUnit
import com.example.workouttracker.data.WorkoutSet
import com.example.workouttracker.ui.formatNumber
import com.example.workouttracker.ui.formatWeight
import com.example.workouttracker.ui.toDisplayWeight
import com.example.workouttracker.ui.toPounds

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveWorkoutScreen(
   modifier: Modifier = Modifier,
   viewModel: WorkoutViewModel = viewModel(
      factory = WorkoutViewModel.Factory
   ),
   onUpClick: () -> Unit = {},
   onWorkoutSaved: () -> Unit = {},
   onAddExercise: () -> Unit = {},
   // The exercise chosen on the Exercise Search screen, or null if none
   pickedExercise: String? = null,
   onPickedExerciseHandled: () -> Unit = {}
) {
   val uiState by viewModel.uiState.collectAsStateWithLifecycle()

   // When the user comes back from Exercise Search with an exercise, open the
   // Add Set dialog for it. LaunchedEffect (Ch. 8.3) runs this once each time
   // pickedExercise changes, not on every recomposition.
   LaunchedEffect(pickedExercise) {
      if (pickedExercise != null) {
         viewModel.showAddSetDialog(pickedExercise)
         onPickedExerciseHandled()
      }
   }

   // Leaving with unsaved sets asks first. With no sets there's nothing to lose,
   // so the screen just closes.
   val onLeave = {
      if (uiState.sets.isEmpty()) onUpClick() else viewModel.showDiscardDialog()
   }

   // The system Back gesture uses the same check as the Up button
   BackHandler(enabled = uiState.sets.isNotEmpty()) {
      viewModel.showDiscardDialog()
   }

   // ---- Dialogs. Their visibility is stored in the ViewModel, so an open dialog
   // stays open when the phone is rotated. ----
   if (uiState.showAddSetDialog) {
      // Pre-fill weight and reps with the last set of this exercise, since the
      // next set is usually similar
      val lastSet = uiState.exercises[uiState.dialogExerciseName]?.lastOrNull()
      AddSetDialog(
         exerciseName = uiState.dialogExerciseName,
         weightUnit = uiState.weightUnit,
         initialWeight = lastSet?.let { formatNumber(toDisplayWeight(it.weight, uiState.weightUnit)) } ?: "",
         initialReps = lastSet?.reps?.toString() ?: "",
         // The weight is typed in the user's unit, but always saved in pounds
         onConfirm = { name, weight, reps ->
            viewModel.addSet(name, toPounds(weight, uiState.weightUnit), reps)
         },
         onDismiss = { viewModel.hideAddSetDialog() }
      )
   }

   if (uiState.showDiscardDialog) {
      DiscardWorkoutDialog(
         onConfirm = {
            viewModel.hideDiscardDialog()
            onUpClick()
         },
         onDismiss = { viewModel.hideDiscardDialog() }
      )
   }

   if (uiState.showEmptyWorkoutDialog) {
      EmptyWorkoutDialog(
         onDismiss = { viewModel.hideEmptyWorkoutDialog() }
      )
   }

   Scaffold(
      topBar = {
         TopAppBar(
            title = { Text("Active Workout") },
            colors = TopAppBarDefaults.topAppBarColors(
               containerColor = MaterialTheme.colorScheme.primaryContainer
            ),
            // Up button (Ch. 7.3)
            navigationIcon = {
               IconButton(onClick = onLeave) {
                  Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
               }
            },
            actions = {
               TextButton(
                  onClick = {
                     if (viewModel.finishWorkout()) {
                        onWorkoutSaved()
                     }
                  }
               ) {
                  Text("Finish", fontSize = 18.sp, fontWeight = FontWeight.Bold)
               }
            }
         )
      },
      floatingActionButton = {
         ExtendedFloatingActionButton(
            onClick = onAddExercise,
            icon = { Icon(Icons.Filled.Add, contentDescription = null) },
            text = { Text("Add Exercise") }
         )
      }
   ) { innerPadding ->
      LazyColumn(
         // Extra bottom padding so the last set isn't hidden behind the floating button
         contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
         modifier = modifier
            .padding(innerPadding)
            .fillMaxSize()
      ) {
         item(key = "name") {
            OutlinedTextField(
               value = uiState.workoutName,
               onValueChange = { viewModel.changeWorkoutName(it) },
               label = { Text("Workout name") },
               placeholder = { Text("Ex: Push Day") },
               singleLine = true,
               keyboardOptions = KeyboardOptions(
                  capitalization = KeyboardCapitalization.Words
               ),
               modifier = Modifier.fillMaxWidth()
            )
         }

         if (uiState.sets.isEmpty()) {
            item(key = "empty") {
               Text(
                  text = "Tap Add Exercise to log your first set.",
                  textAlign = TextAlign.Center,
                  modifier = Modifier
                     .fillMaxWidth()
                     .padding(top = 48.dp)
               )
            }
         }

         // One header per exercise, followed by its sets
         uiState.exercises.forEach { (exerciseName, sets) ->
            item(key = "header_$exerciseName") {
               ExerciseHeader(
                  exerciseName = exerciseName,
                  onAddSet = { viewModel.showAddSetDialog(exerciseName) },
                  modifier = Modifier.animateItem()
               )
            }
            items(
               items = sets,
               key = { set -> set.id }
            ) { set ->
               SwipeableSetRow(
                  set = set,
                  weightUnit = uiState.weightUnit,
                  onDeleteSet = { viewModel.deleteSet(it) },
                  modifier = Modifier.animateItem()
               )
            }
         }
      }
   }
}

@Composable
fun ExerciseHeader(
   exerciseName: String,
   onAddSet: () -> Unit,
   modifier: Modifier = Modifier
) {
   Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = modifier
         .fillMaxWidth()
         .padding(top = 20.dp)
   ) {
      Text(
         text = exerciseName,
         fontSize = 22.sp,
         fontWeight = FontWeight.Bold,
         modifier = Modifier.weight(1f)
      )
      TextButton(onClick = onAddSet) {
         Icon(Icons.Filled.Add, contentDescription = null)
         Text("Add Set")
      }
   }
}

// Swipe a set to the right to delete it (Ch. 6.3)
@Composable
fun SwipeableSetRow(
   set: WorkoutSet,
   weightUnit: WeightUnit,
   onDeleteSet: (WorkoutSet) -> Unit,
   modifier: Modifier = Modifier
) {
   // Makes sure the callback below always uses the newest version of the set (Ch. 6.3.3)
   val currentSet by rememberUpdatedState(set)

   val dismissState = rememberSwipeToDismissBoxState(
      confirmValueChange = {
         if (it == SwipeToDismissBoxValue.StartToEnd) {
            onDeleteSet(currentSet)
            true
         } else {
            false
         }
      }
   )

   SwipeToDismissBox(
      state = dismissState,
      backgroundContent = { DeleteSwipeBackground(dismissState) },
      // Only allow swiping to the right
      enableDismissFromEndToStart = false,
      modifier = modifier.padding(vertical = 2.dp)
   ) {
      SetRow(set, weightUnit)
   }
}

@Composable
fun SetRow(
   set: WorkoutSet,
   weightUnit: WeightUnit,
   modifier: Modifier = Modifier
) {
   Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = modifier
         .fillMaxWidth()
         .background(MaterialTheme.colorScheme.surfaceVariant)
         .padding(horizontal = 16.dp, vertical = 14.dp)
   ) {
      Text(
         text = "Set ${set.setNumber}",
         fontSize = 18.sp,
         modifier = Modifier.weight(1f)
      )
      Text(
         text = "${formatWeight(set.weight, weightUnit)} × ${set.reps}",
         fontSize = 18.sp,
         fontWeight = FontWeight.Bold
      )
   }
}

// Red background with a trash icon that appears while swiping (Ch. 6.3.4)
@Composable
fun DeleteSwipeBackground(
   dismissState: SwipeToDismissBoxState,
   modifier: Modifier = Modifier
) {
   val color = if (dismissState.dismissDirection == SwipeToDismissBoxValue.StartToEnd) {
      Color.Red
   } else {
      Color.Transparent
   }

   Row(
      modifier
         .fillMaxSize()
         .background(color)
         .padding(horizontal = 15.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
   ) {
      if (dismissState.dismissDirection == SwipeToDismissBoxValue.StartToEnd) {
         Icon(
            Icons.Default.Delete,
            contentDescription = "Delete",
            tint = Color.White
         )
      }
      Spacer(modifier = Modifier)
   }
}
