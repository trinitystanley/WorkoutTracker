package com.example.workouttracker.data

import androidx.room.ColumnInfo

// Not a table. Holds one row returned by the personal records query in WorkoutSetDao:
// the heaviest weight ever lifted for each exercise.
data class PersonalRecord(
   @ColumnInfo(name = "exercise_name")
   val exerciseName: String,

   @ColumnInfo(name = "max_weight")
   val maxWeight: Double
)
