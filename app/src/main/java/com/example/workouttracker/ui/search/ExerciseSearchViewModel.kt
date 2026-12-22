package com.example.workouttracker.ui.search

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.workouttracker.WorkoutTrackerApplication
import com.example.workouttracker.data.Exercise
import com.example.workouttracker.data.ExerciseRepository
import com.google.gson.JsonParseException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

// The three states of a web request, like CatsUiState (Ch. 11.5)
sealed class ExerciseSearchUiState {
   data class Success(val exercises: List<Exercise>) : ExerciseSearchUiState()
   data object Error : ExerciseSearchUiState()
   data object Loading : ExerciseSearchUiState()
}

class ExerciseSearchViewModel(private val exerciseRepo: ExerciseRepository) : ViewModel() {

   companion object {
      val Factory: ViewModelProvider.Factory = viewModelFactory {
         initializer {
            val application = (this[APPLICATION_KEY] as WorkoutTrackerApplication)
            ExerciseSearchViewModel(application.exerciseRepository)
         }
      }
   }

   var uiState: ExerciseSearchUiState by mutableStateOf(ExerciseSearchUiState.Loading)
      private set

   var query by mutableStateOf("")
      private set

   // null means "All" categories
   var selectedCategory: String? by mutableStateOf(null)
      private set

   private var searchJob: Job? = null

   init {
      // Show a list of exercises right away, before the user types anything
      search()
   }

   // Called on every keystroke. Waits until the user stops typing for half a second
   // before searching, so typing "bench" sends 1 request instead of 5.
   // Cancelling the previous job (Ch. 8.2) throws away the search for the old text.
   fun changeQuery(newQuery: String) {
      query = newQuery
      searchJob?.cancel()
      searchJob = viewModelScope.launch {
         delay(500)
         runSearch()
      }
   }

   fun selectCategory(category: String?) {
      selectedCategory = category
   }

   // Searches immediately. Also used by the Retry button.
   fun search() {
      searchJob?.cancel()
      searchJob = viewModelScope.launch {
         runSearch()
      }
   }

   private suspend fun runSearch() {
      uiState = ExerciseSearchUiState.Loading

      // Catch problems instead of crashing (Ch. 11.5):
      // IOException = no internet, HttpException = server error,
      // JsonParseException = the server sent data in an unexpected format
      uiState = try {
         ExerciseSearchUiState.Success(exerciseRepo.searchExercises(query.trim()))
      } catch (e: IOException) {
         ExerciseSearchUiState.Error
      } catch (e: HttpException) {
         ExerciseSearchUiState.Error
      } catch (e: JsonParseException) {
         ExerciseSearchUiState.Error
      }
   }
}
