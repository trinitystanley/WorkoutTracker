package com.example.workouttracker.ui.history

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.workouttracker.ui.formatDate
import com.example.workouttracker.ui.formatDuration
import com.example.workouttracker.ui.formatVolume
import com.example.workouttracker.ui.home.StatCard
import com.example.workouttracker.ui.workout.SetRow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutDetailScreen(
   modifier: Modifier = Modifier,
   viewModel: WorkoutDetailViewModel = viewModel(
      factory = WorkoutDetailViewModel.Factory
   ),
   onUpClick: () -> Unit = {}
) {
   val uiState by viewModel.uiState.collectAsStateWithLifecycle()
   val workout = uiState.workout

   Scaffold(
      topBar = {
         TopAppBar(
            title = { Text(workout?.name ?: "") },
            colors = TopAppBarDefaults.topAppBarColors(
               containerColor = MaterialTheme.colorScheme.primaryContainer
            ),
            navigationIcon = {
               IconButton(onClick = onUpClick) {
                  Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
               }
            }
         )
      }
   ) { innerPadding ->
      if (workout == null) return@Scaffold

      LazyColumn(
         contentPadding = PaddingValues(16.dp),
         modifier = modifier
            .padding(innerPadding)
            .fillMaxSize()
      ) {
         item {
            StatCard(title = formatDate(workout.startTime)) {
               Text("Duration: ${formatDuration(workout.durationSeconds)}", fontSize = 18.sp)
               Text("Sets: ${uiState.setCount}", fontSize = 18.sp)
               Text("Total volume: ${formatVolume(uiState.totalVolume, uiState.weightUnit)}", fontSize = 18.sp)
            }
         }

         uiState.exercises.forEach { (exerciseName, sets) ->
            item(key = "header_$exerciseName") {
               Text(
                  text = exerciseName,
                  fontSize = 22.sp,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.padding(top = 20.dp, bottom = 8.dp)
               )
            }
            items(
               items = sets,
               key = { set -> set.id }
            ) { set ->
               SetRow(
                  set = set,
                  weightUnit = uiState.weightUnit,
                  modifier = Modifier.padding(vertical = 2.dp)
               )
            }
         }
      }
   }
}
