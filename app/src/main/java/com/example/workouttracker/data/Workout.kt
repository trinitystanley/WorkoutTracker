package com.example.workouttracker.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

// One workout session. Like the Subject entity in the book's Study Helper app (Ch. 10.2),
// a Workout is the "parent" that owns many WorkoutSets.
@Entity
data class Workout(
   @PrimaryKey(autoGenerate = true)
   var id: Long = 0,

   var name: String = "",

   @ColumnInfo(name = "start_time")
   var startTime: Long = System.currentTimeMillis(),

   @ColumnInfo(name = "duration_seconds")
   var durationSeconds: Int = 0
)
