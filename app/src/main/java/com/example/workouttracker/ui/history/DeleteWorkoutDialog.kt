package com.example.workouttracker.ui.history

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

// Two-button confirmation dialog, like DeleteTasksDialog (Ch. 6.5, Figure 6.5.3).
// Only shown when "Confirm before deleting" is on in Settings (Ch. 9.4).
@Composable
fun DeleteWorkoutDialog(
   workoutName: String,
   onConfirm: () -> Unit,
   onDismiss: () -> Unit
) {
   AlertDialog(
      onDismissRequest = onDismiss,
      title = {
         Text("Delete \"$workoutName\"?")
      },
      text = {
         Text("This workout and all of its sets will be permanently deleted.")
      },
      confirmButton = {
         Button(
            colors = ButtonDefaults.buttonColors(
               containerColor = MaterialTheme.colorScheme.primary
            ),
            onClick = onConfirm
         ) {
            Text("Yes")
         }
      },
      dismissButton = {
         Button(
            colors = ButtonDefaults.buttonColors(
               containerColor = MaterialTheme.colorScheme.secondary
            ),
            onClick = onDismiss
         ) {
            Text("No")
         }
      }
   )
}
