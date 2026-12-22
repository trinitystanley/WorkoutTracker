package com.example.workouttracker.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.workouttracker.WorkoutTrackerApplication
import com.example.workouttracker.data.HistoryOrder
import com.example.workouttracker.data.PreferenceStorage
import com.example.workouttracker.data.WeightUnit
import com.example.workouttracker.data.Workout
import com.example.workouttracker.data.WorkoutRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class HistoryViewModel(
   private val workoutRepo: WorkoutRepository,
   prefStorage: PreferenceStorage
) : ViewModel() {

   companion object {
      val Factory: ViewModelProvider.Factory = viewModelFactory {
         initializer {
            val application = (this[APPLICATION_KEY] as WorkoutTrackerApplication)
            HistoryViewModel(
               application.workoutRepository,
               PreferenceStorage(application.appContext)
            )
         }
      }
   }

   // The workout waiting for the user to confirm deletion, or null if the
   // delete dialog isn't showing (like the dialog flows in Ch. 10.4)
   private val workoutToDelete = MutableStateFlow<Workout?>(null)

   // Combines the database, the settings, and the dialog state into one UI state.
   // Any change to any of them updates the screen automatically.
   val uiState: StateFlow<HistoryUiState> =
      combine(
         workoutRepo.getWorkouts(),
         workoutRepo.getAllSets(),
         prefStorage.appPreferencesFlow,
         workoutToDelete
      ) { workouts, sets, prefs, toDelete ->
         val setsByWorkout = sets.groupBy { it.workoutId }

         val summaries = workouts.map { workout ->
            val workoutSets = setsByWorkout[workout.id].orEmpty()
            WorkoutSummary(
               workout = workout,
               exerciseCount = workoutSets.map { it.exerciseName }.distinct().size,
               setCount = workoutSets.size,
               totalVolume = workoutSets.sumOf { it.weight * it.reps }
            )
         }

         HistoryUiState(
            // The database returns newest first, so reverse it for oldest first
            workouts = if (prefs.historyOrder == HistoryOrder.OLDEST_FIRST) summaries.reversed() else summaries,
            weightUnit = prefs.weightUnit,
            confirmDelete = prefs.confirmDelete,
            workoutToDelete = toDelete
         )
      }
      .stateIn(
         scope = viewModelScope,
         // Eagerly instead of the book's WhileSubscribed(5000L), for the same reason
         // explained in HomeViewModel, so this screen always sees database changes.
         started = SharingStarted.Eagerly,
         initialValue = HistoryUiState()
      )

   fun showDeleteDialog(workout: Workout) {
      workoutToDelete.value = workout
   }

   fun hideDeleteDialog() {
      workoutToDelete.value = null
   }

   fun deleteWorkout(workout: Workout) {
      workoutRepo.deleteWorkout(workout)
   }
}

// One row in the History list
data class WorkoutSummary(
   val workout: Workout,
   val exerciseCount: Int,
   val setCount: Int,
   val totalVolume: Double   // in pounds
)

data class HistoryUiState(
   val workouts: List<WorkoutSummary> = emptyList(),
   val weightUnit: WeightUnit = WeightUnit.LB,
   val confirmDelete: Boolean = true,
   val workoutToDelete: Workout? = null
)
