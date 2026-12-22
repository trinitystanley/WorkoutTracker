package com.example.workouttracker.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.workouttracker.WorkoutTrackerApplication
import com.example.workouttracker.data.PersonalRecord
import com.example.workouttracker.data.PreferenceStorage
import com.example.workouttracker.data.WeightUnit
import com.example.workouttracker.data.Workout
import com.example.workouttracker.data.WorkoutRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class HomeViewModel(
   private val workoutRepo: WorkoutRepository,
   prefStorage: PreferenceStorage
) : ViewModel() {

   // Same factory pattern as SubjectViewModel (Ch. 10.1)
   companion object {
      val Factory: ViewModelProvider.Factory = viewModelFactory {
         initializer {
            val application = (this[APPLICATION_KEY] as WorkoutTrackerApplication)
            HomeViewModel(
               application.workoutRepository,
               PreferenceStorage(application.appContext)
            )
         }
      }
   }

   // Combines two database flows and the settings into one UI state (like Ch. 10.4).
   // Whenever a workout is saved or deleted, the Home screen updates automatically.
   val uiState: StateFlow<HomeScreenUiState> =
      combine(
         workoutRepo.getWorkouts(),
         workoutRepo.getPersonalRecords(),
         prefStorage.appPreferencesFlow
      ) { workouts, records, prefs ->
         HomeScreenUiState(
            totalWorkouts = workouts.size,
            lastWorkout = workouts.firstOrNull(),   // newest first, see WorkoutDao
            personalRecords = records,
            weightUnit = prefs.weightUnit
         )
      }
      .stateIn(
         scope = viewModelScope,
         // The book uses WhileSubscribed(5000L), which pauses the database connection
         // 5 seconds after the screen is left. In testing, Home kept showing a deleted
         // workout after returning from History. Eagerly keeps this ViewModel listening
         // to the database for as long as it exists, so it always sees changes.
         started = SharingStarted.Eagerly,
         initialValue = HomeScreenUiState()
      )
}

data class HomeScreenUiState(
   val totalWorkouts: Int = 0,
   val lastWorkout: Workout? = null,
   val personalRecords: List<PersonalRecord> = emptyList(),
   val weightUnit: WeightUnit = WeightUnit.LB
)
