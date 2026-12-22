package com.example.workouttracker.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao {
   @Query("SELECT * FROM Workout WHERE id = :id")
   fun getWorkout(id: Long): Flow<Workout?>

   // Newest workouts first
   @Query("SELECT * FROM Workout ORDER BY start_time DESC")
   fun getWorkouts(): Flow<List<Workout>>

   @Insert(onConflict = OnConflictStrategy.REPLACE)
   fun addWorkout(workout: Workout): Long

   @Update
   fun updateWorkout(workout: Workout)

   @Delete
   fun deleteWorkout(workout: Workout)
}
