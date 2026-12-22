package com.example.workouttracker.data

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

// Provides access to the Room database, like StudyRepository in Ch. 10.3.
// ViewModels call these methods and never talk to the DAOs directly.
class WorkoutRepository(context: Context) {

   private val databaseCallback = object : RoomDatabase.Callback() {
      override fun onCreate(db: SupportSQLiteDatabase) {
         super.onCreate(db)

         CoroutineScope(Dispatchers.IO).launch {
            addStarterData()
         }
      }
   }

   private val database: WorkoutDatabase = Room.databaseBuilder(
      context,
      WorkoutDatabase::class.java,
      "workout.db"
   )
      .addCallback(databaseCallback)
      .build()

   private val workoutDao = database.workoutDao()
   private val workoutSetDao = database.workoutSetDao()

   fun getWorkout(workoutId: Long) = workoutDao.getWorkout(workoutId)

   fun getWorkouts() = workoutDao.getWorkouts()

   fun getSets(workoutId: Long) = workoutSetDao.getSets(workoutId)

   fun getAllSets() = workoutSetDao.getAllSets()

   fun getPersonalRecords() = workoutSetDao.getPersonalRecords()

   // Saves a finished workout and all of its sets. The workout must be inserted
   // first so its auto-generated ID can be stored in each set's workoutId.
   fun addWorkout(workout: Workout, sets: List<WorkoutSet>) {
      CoroutineScope(Dispatchers.IO).launch {
         workout.id = workoutDao.addWorkout(workout)
         for (set in sets) {
            set.workoutId = workout.id
            set.id = workoutSetDao.addSet(set)
         }
      }
   }

   fun updateWorkout(workout: Workout) {
      CoroutineScope(Dispatchers.IO).launch {
         workoutDao.updateWorkout(workout)
      }
   }

   // CASCADE (see WorkoutSet.kt) deletes the workout's sets too
   fun deleteWorkout(workout: Workout) {
      CoroutineScope(Dispatchers.IO).launch {
         workoutDao.deleteWorkout(workout)
      }
   }

   fun updateSet(set: WorkoutSet) {
      CoroutineScope(Dispatchers.IO).launch {
         workoutSetDao.updateSet(set)
      }
   }

   fun deleteSet(set: WorkoutSet) {
      CoroutineScope(Dispatchers.IO).launch {
         workoutSetDao.deleteSet(set)
      }
   }

   // Sample workouts so the app isn't empty the first time it runs.
   // Only called once, when the database is first created.
   private fun addStarterData() {
      val dayMillis = 24 * 60 * 60 * 1000L
      val now = System.currentTimeMillis()

      var workoutId = workoutDao.addWorkout(
         Workout(name = "Leg Day", startTime = now - 4 * dayMillis, durationSeconds = 50 * 60)
      )
      workoutSetDao.addSet(WorkoutSet(exerciseName = "Squat", setNumber = 1, reps = 8, weight = 185.0, workoutId = workoutId))
      workoutSetDao.addSet(WorkoutSet(exerciseName = "Squat", setNumber = 2, reps = 6, weight = 205.0, workoutId = workoutId))
      workoutSetDao.addSet(WorkoutSet(exerciseName = "Leg Press", setNumber = 1, reps = 12, weight = 270.0, workoutId = workoutId))

      workoutId = workoutDao.addWorkout(
         Workout(name = "Push Day", startTime = now - 2 * dayMillis, durationSeconds = 45 * 60)
      )
      workoutSetDao.addSet(WorkoutSet(exerciseName = "Bench Press", setNumber = 1, reps = 10, weight = 135.0, workoutId = workoutId))
      workoutSetDao.addSet(WorkoutSet(exerciseName = "Bench Press", setNumber = 2, reps = 8, weight = 145.0, workoutId = workoutId))
      workoutSetDao.addSet(WorkoutSet(exerciseName = "Overhead Press", setNumber = 1, reps = 8, weight = 85.0, workoutId = workoutId))
   }
}
