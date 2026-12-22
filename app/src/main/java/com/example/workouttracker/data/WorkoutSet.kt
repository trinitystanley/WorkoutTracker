package com.example.workouttracker.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

// One set of one exercise, ex: Bench Press, 135 lb x 10 reps.
// Like the Question entity in Study Helper (Ch. 10.2), each set belongs to a parent
// Workout through the workout_id foreign key. CASCADE means deleting a workout
// automatically deletes all of its sets.
@Entity(
   foreignKeys = [
      ForeignKey(entity = Workout::class,
         parentColumns = ["id"],
         childColumns = ["workout_id"],
         onDelete = ForeignKey.CASCADE)
   ],
   // An index on the foreign key column makes lookups by workout faster
   // (Room shows a build warning without it)
   indices = [Index("workout_id")]
)
data class WorkoutSet(
   @PrimaryKey(autoGenerate = true)
   var id: Long = 0,

   @ColumnInfo(name = "exercise_name")
   var exerciseName: String = "",

   @ColumnInfo(name = "set_number")
   var setNumber: Int = 1,

   var reps: Int = 0,

   // Always stored in pounds. Converted to kg only when displayed, so changing
   // the unit setting never changes saved data.
   var weight: Double = 0.0,

   @ColumnInfo(name = "workout_id")
   var workoutId: Long = 0
)
