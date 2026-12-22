package com.example.workouttracker.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutSetDao {
   @Query("SELECT * FROM WorkoutSet WHERE workout_id = :workoutId ORDER BY id")
   fun getSets(workoutId: Long): Flow<List<WorkoutSet>>

   @Query("SELECT * FROM WorkoutSet ORDER BY id")
   fun getAllSets(): Flow<List<WorkoutSet>>

   // Personal records: the heaviest weight for each exercise.
   // MAX() and GROUP BY let SQLite do all the work in one query.
   @Query("SELECT exercise_name, MAX(weight) AS max_weight FROM WorkoutSet " +
          "GROUP BY exercise_name ORDER BY exercise_name COLLATE NOCASE")
   fun getPersonalRecords(): Flow<List<PersonalRecord>>

   @Insert(onConflict = OnConflictStrategy.REPLACE)
   fun addSet(set: WorkoutSet): Long

   @Update
   fun updateSet(set: WorkoutSet)

   @Delete
   fun deleteSet(set: WorkoutSet)
}
