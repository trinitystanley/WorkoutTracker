package com.example.workouttracker.data

// A simplified exercise for the app to display. ExerciseRepository builds these from
// wger's much larger ExerciseInfo objects.
data class Exercise(
   val id: Int,
   val name: String,
   val category: String,
   val equipment: String,
   val imageUrl: String?
)
