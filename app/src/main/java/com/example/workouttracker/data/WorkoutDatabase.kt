package com.example.workouttracker.data

import androidx.room.Database
import androidx.room.RoomDatabase

// Same structure as StudyDatabase in Ch. 10.3
@Database(entities = [Workout::class, WorkoutSet::class], version = 1)
abstract class WorkoutDatabase : RoomDatabase() {

   abstract fun workoutDao(): WorkoutDao
   abstract fun workoutSetDao(): WorkoutSetDao
}
