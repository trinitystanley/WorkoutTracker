package com.example.workouttracker.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.workouttracker.data.PersonalRecord
import com.example.workouttracker.data.WeightUnit
import com.example.workouttracker.ui.formatDate
import com.example.workouttracker.ui.formatDuration
import com.example.workouttracker.ui.formatWeight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
   modifier: Modifier = Modifier,
   viewModel: HomeViewModel = viewModel(
      factory = HomeViewModel.Factory
   ),
   onStartWorkout: () -> Unit = {}
) {
   val uiState by viewModel.uiState.collectAsStateWithLifecycle()

   Scaffold(
      topBar = {
         TopAppBar(
            title = { Text("Workout Tracker") },
            colors = TopAppBarDefaults.topAppBarColors(
               containerColor = MaterialTheme.colorScheme.primaryContainer
            )
         )
      }
   ) { innerPadding ->
      Column(
         verticalArrangement = Arrangement.spacedBy(16.dp),
         modifier = modifier
            .padding(innerPadding)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
      ) {
         Button(
            onClick = onStartWorkout,
            modifier = Modifier
               .fillMaxWidth()
               .height(64.dp)
         ) {
            Icon(Icons.Filled.Add, contentDescription = null)
            Text("  Start Workout", fontSize = 20.sp)
         }

         // Total workouts
         StatCard(title = "Workouts logged") {
            Text(
               text = uiState.totalWorkouts.toString(),
               fontSize = 40.sp,
               fontWeight = FontWeight.Bold
            )
         }

         // Most recent workout
         StatCard(title = "Last workout") {
            val last = uiState.lastWorkout
            if (last == null) {
               Text("No workouts yet. Start your first one!")
            } else {
               Text(last.name, fontSize = 22.sp, fontWeight = FontWeight.Bold)
               Text("${formatDate(last.startTime)} · ${formatDuration(last.durationSeconds)}")
            }
         }

         // Personal records from the GROUP BY query in WorkoutSetDao
         StatCard(title = "Personal records") {
            if (uiState.personalRecords.isEmpty()) {
               Text("Log a workout to set your first PR!")
            } else {
               uiState.personalRecords.forEachIndexed { index, record ->
                  if (index > 0) HorizontalDivider()
                  PersonalRecordRow(record, uiState.weightUnit)
               }
            }
         }
      }
   }
}

@Composable
fun StatCard(
   title: String,
   modifier: Modifier = Modifier,
   content: @Composable () -> Unit
) {
   Card(
      colors = CardDefaults.cardColors(
         containerColor = MaterialTheme.colorScheme.secondaryContainer
      ),
      modifier = modifier.fillMaxWidth()
   ) {
      Column(modifier = Modifier.padding(16.dp)) {
         Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(bottom = 8.dp)
         )
         content()
      }
   }
}

@Composable
fun PersonalRecordRow(record: PersonalRecord, weightUnit: WeightUnit) {
   Row(
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier
         .fillMaxWidth()
         .padding(vertical = 8.dp)
   ) {
      Text(record.exerciseName, fontSize = 18.sp)
      Text(formatWeight(record.maxWeight, weightUnit), fontSize = 18.sp, fontWeight = FontWeight.Bold)
   }
}
