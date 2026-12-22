package com.example.workouttracker.ui.workout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.workouttracker.data.WeightUnit

// Dialog for logging one set. Same structure as DeleteTasksDialog (Ch. 6.5):
// an AlertDialog with a primary confirm button and a secondary dismiss button.
//
// If exerciseName is empty, the dialog also asks for the exercise name (adding a new
// exercise). Otherwise it adds another set to that exercise.
@Composable
fun AddSetDialog(
   exerciseName: String,
   weightUnit: WeightUnit,
   initialWeight: String,
   initialReps: String,
   onConfirm: (exerciseName: String, weight: Double, reps: Int) -> Unit,
   onDismiss: () -> Unit
) {
   val isNewExercise = exerciseName.isBlank()

   // rememberSaveable (instead of remember) keeps what the user typed
   // if the phone is rotated while the dialog is open
   var nameText by rememberSaveable { mutableStateOf(exerciseName) }
   var weightText by rememberSaveable { mutableStateOf(initialWeight) }
   var repsText by rememberSaveable { mutableStateOf(initialReps) }

   // Errors only show after the user presses Add, not while they're still typing
   var showErrors by rememberSaveable { mutableStateOf(false) }

   // Input validation
   val weight = weightText.toDoubleOrNull()
   val reps = repsText.toIntOrNull()
   val nameError = nameText.isBlank()
   val weightError = weight == null || weight < 0
   val repsError = reps == null || reps <= 0

   AlertDialog(
      onDismissRequest = onDismiss,
      title = {
         Text(if (isNewExercise) "Add Exercise" else exerciseName)
      },
      text = {
         Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (isNewExercise) {
               OutlinedTextField(
                  value = nameText,
                  onValueChange = { nameText = it },
                  label = { Text("Exercise") },
                  placeholder = { Text("Ex: Bench Press") },
                  singleLine = true,
                  isError = showErrors && nameError,
                  supportingText = {
                     if (showErrors && nameError) Text("Enter an exercise name")
                  },
                  keyboardOptions = KeyboardOptions(
                     capitalization = KeyboardCapitalization.Words
                  )
               )
            }
            OutlinedTextField(
               value = weightText,
               onValueChange = { weightText = it },
               label = { Text("Weight (${weightUnit.text})") },
               singleLine = true,
               isError = showErrors && weightError,
               supportingText = {
                  if (showErrors && weightError) Text("Enter a weight of 0 or more")
                  else Text("Use 0 for bodyweight exercises")
               },
               keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )
            OutlinedTextField(
               value = repsText,
               onValueChange = { repsText = it },
               label = { Text("Reps") },
               singleLine = true,
               isError = showErrors && repsError,
               supportingText = {
                  if (showErrors && repsError) Text("Enter at least 1 rep")
               },
               keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
         }
      },
      confirmButton = {
         Button(
            colors = ButtonDefaults.buttonColors(
               containerColor = MaterialTheme.colorScheme.primary
            ),
            onClick = {
               showErrors = true
               if (!nameError && !weightError && !repsError) {
                  onConfirm(nameText, weight!!, reps!!)
               }
            }
         ) {
            Text("Add")
         }
      },
      dismissButton = {
         Button(
            colors = ButtonDefaults.buttonColors(
               containerColor = MaterialTheme.colorScheme.secondary
            ),
            onClick = onDismiss
         ) {
            Text("Cancel")
         }
      }
   )
}
