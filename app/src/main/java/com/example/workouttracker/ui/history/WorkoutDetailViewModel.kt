package com.example.workouttracker.ui.history

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.toRoute
import com.example.workouttracker.WorkoutTrackerApplication
import com.example.workouttracker.data.PreferenceStorage
import com.example.workouttracker.data.WeightUnit
import com.example.workouttracker.data.Workout
import com.example.workouttracker.data.WorkoutRepository
import com.example.workouttracker.data.WorkoutSet
import com.example.workouttracker.ui.Routes
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

// Shows one saved workout. Gets the workout ID from the route argument
// with savedStateHandle.toRoute(), like QuestionViewModel (Ch. 10.6)
class WorkoutDetailViewModel(
   savedStateHandle: SavedStateHandle,
   workoutRepo: WorkoutRepository,
   prefStorage: PreferenceStorage
) : ViewModel() {

   companion object {
      val Factory: ViewModelProvider.Factory = viewModelFactory {
         initializer {
            val application = (this[APPLICATION_KEY] as WorkoutTrackerApplication)
            WorkoutDetailViewModel(
               this.createSavedStateHandle(),
               application.workoutRepository,
               PreferenceStorage(application.appContext)
            )
         }
      }
   }

   private val workoutId: Long = savedStateHandle.toRoute<Routes.WorkoutDetail>().workoutId

   val uiState: StateFlow<WorkoutDetailUiState> =
      combine(
         workoutRepo.getWorkout(workoutId),
         workoutRepo.getSets(workoutId),
         prefStorage.appPreferencesFlow
      ) { workout, sets, prefs ->
         WorkoutDetailUiState(
            workout = workout,
            exercises = sets.groupBy { it.exerciseName },
            setCount = sets.size,
            totalVolume = sets.sumOf { it.weight * it.reps },
            weightUnit = prefs.weightUnit
         )
      }
      .stateIn(
         scope = viewModelScope,
         // Eagerly instead of the book's WhileSubscribed(5000L), for the same reason
         // explained in HomeViewModel, so this screen always sees database changes.
         started = SharingStarted.Eagerly,
         initialValue = WorkoutDetailUiState()
      )
}

data class WorkoutDetailUiState(
   val workout: Workout? = null,
   val exercises: Map<String, List<WorkoutSet>> = emptyMap(),
   val setCount: Int = 0,
   val totalVolume: Double = 0.0,
   val weightUnit: WeightUnit = WeightUnit.LB
)
