package com.example.workouttracker.ui.workout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.workouttracker.WorkoutTrackerApplication
import com.example.workouttracker.data.PreferenceStorage
import com.example.workouttracker.data.WeightUnit
import com.example.workouttracker.data.Workout
import com.example.workouttracker.data.WorkoutRepository
import com.example.workouttracker.data.WorkoutSet
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Holds the workout that is in progress. Uses the StateFlow pattern from Ch. 8.7:
// a private MutableStateFlow that only this class changes, exposed as a read-only StateFlow.
//
// Because everything lives here and not in the composable, the in-progress workout
// (and any open dialog) survives configuration changes like rotating the phone (Ch. 5).
class WorkoutViewModel(
   private val workoutRepo: WorkoutRepository,
   prefStorage: PreferenceStorage
) : ViewModel() {

   companion object {
      val Factory: ViewModelProvider.Factory = viewModelFactory {
         initializer {
            val application = (this[APPLICATION_KEY] as WorkoutTrackerApplication)
            WorkoutViewModel(
               application.workoutRepository,
               PreferenceStorage(application.appContext)
            )
         }
      }
   }

   private val _uiState = MutableStateFlow(WorkoutUiState())
   val uiState: StateFlow<WorkoutUiState> = _uiState.asStateFlow()

   // Sets aren't saved to Room until the workout is finished, so they don't have database
   // IDs yet. Each set gets a temporary ID so the LazyColumn has a unique key for it (Ch. 6.3).
   private var nextTempId = 1L

   init {
      // Get app settings, like ToDoViewModel (Ch. 9.4, Figure 9.4.1)
      viewModelScope.launch {
         prefStorage.appPreferencesFlow.collect { prefs ->
            _uiState.update { it.copy(weightUnit = prefs.weightUnit) }
         }
      }
   }

   fun changeWorkoutName(name: String) {
      _uiState.update { it.copy(workoutName = name) }
   }

   // An empty exerciseName means "add a new exercise". Otherwise it adds another set
   // to an exercise already in the workout
   fun showAddSetDialog(exerciseName: String = "") {
      _uiState.update { it.copy(showAddSetDialog = true, dialogExerciseName = exerciseName) }
   }

   fun hideAddSetDialog() {
      _uiState.update { it.copy(showAddSetDialog = false) }
   }

   fun addSet(exerciseName: String, weight: Double, reps: Int) {
      val sets = _uiState.value.sets

      // If the exercise is already in the workout, reuse its exact spelling, so
      // "bench press" and "Bench Press" are treated as the same exercise
      val name = sets.firstOrNull { it.exerciseName.equals(exerciseName.trim(), ignoreCase = true) }
         ?.exerciseName ?: exerciseName.trim()

      val newSet = WorkoutSet(
         id = nextTempId++,
         exerciseName = name,
         setNumber = sets.count { it.exerciseName == name } + 1,
         reps = reps,
         weight = weight
      )

      _uiState.update { it.copy(sets = it.sets + newSet, showAddSetDialog = false) }
   }

   // Called when a set is swiped away (Ch. 6.3)
   fun deleteSet(set: WorkoutSet) {
      val remaining = _uiState.value.sets.filter { it.id != set.id }

      // Renumber the remaining sets of that exercise so there's no gap (1, 2, 3...)
      var number = 0
      val renumbered = remaining.map {
         if (it.exerciseName == set.exerciseName) it.copy(setNumber = ++number) else it
      }

      _uiState.update { it.copy(sets = renumbered) }
   }

   fun showDiscardDialog() {
      _uiState.update { it.copy(showDiscardDialog = true) }
   }

   fun hideDiscardDialog() {
      _uiState.update { it.copy(showDiscardDialog = false) }
   }

   fun hideEmptyWorkoutDialog() {
      _uiState.update { it.copy(showEmptyWorkoutDialog = false) }
   }

   // Saves the workout to Room. Returns true if it was saved, or false if there was
   // nothing to save (then a dialog explains why).
   fun finishWorkout(): Boolean {
      val state = _uiState.value

      if (state.sets.isEmpty()) {
         _uiState.update { it.copy(showEmptyWorkoutDialog = true) }
         return false
      }

      val workout = Workout(
         name = state.workoutName.trim().ifBlank { "Workout" },
         startTime = state.startTime,
         durationSeconds = ((System.currentTimeMillis() - state.startTime) / 1000).toInt()
      )

      // Reset the temporary IDs to 0 so Room generates real ones
      val setsToSave = state.sets.map { it.copy(id = 0) }

      workoutRepo.addWorkout(workout, setsToSave)
      return true
   }
}

data class WorkoutUiState(
   val workoutName: String = "",
   val startTime: Long = System.currentTimeMillis(),
   val sets: List<WorkoutSet> = emptyList(),
   val showAddSetDialog: Boolean = false,
   val dialogExerciseName: String = "",
   val showDiscardDialog: Boolean = false,
   val showEmptyWorkoutDialog: Boolean = false,
   val weightUnit: WeightUnit = WeightUnit.LB
) {
   // Sets grouped by exercise, in the order the exercises were added.
   // Ex: { "Bench Press" -> [set 1, set 2], "Squat" -> [set 1] }
   val exercises: Map<String, List<WorkoutSet>>
      get() = sets.groupBy { it.exerciseName }
}
