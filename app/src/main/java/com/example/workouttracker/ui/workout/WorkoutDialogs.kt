package com.example.workouttracker.ui.workout

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

// Two-button dialog (Ch. 6.5.2) shown when leaving a workout that has unsaved sets
@Composable
fun DiscardWorkoutDialog(
   onConfirm: () -> Unit,
   onDismiss: () -> Unit
) {
   AlertDialog(
      onDismissRequest = onDismiss,
      title = { Text("Discard this workout?") },
      text = { Text("Your logged sets will not be saved.") },
      confirmButton = {
         Button(
            colors = ButtonDefaults.buttonColors(
               containerColor = MaterialTheme.colorScheme.error
            ),
            onClick = onConfirm
         ) {
            Text("Discard")
         }
      },
      dismissButton = {
         Button(
            colors = ButtonDefaults.buttonColors(
               containerColor = MaterialTheme.colorScheme.secondary
            ),
            onClick = onDismiss
         ) {
            Text("Keep going")
         }
      }
   )
}

// One-button dialog (Ch. 6.5.1) shown when Finish is pressed with no sets logged
@Composable
fun EmptyWorkoutDialog(
   onDismiss: () -> Unit
) {
   AlertDialog(
      onDismissRequest = onDismiss,
      title = { Text("Nothing to save") },
      text = { Text("Add at least one set before finishing your workout.") },
      confirmButton = {
         Button(onClick = onDismiss) {
            Text("OK")
         }
      }
   )
}
