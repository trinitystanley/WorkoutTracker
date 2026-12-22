package com.example.workouttracker

import android.app.Application
import android.content.Context
import com.example.workouttracker.data.ExerciseRepository
import com.example.workouttracker.data.WgerApiService
import com.example.workouttracker.data.WorkoutRepository
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Created once when the app starts (see android:name in AndroidManifest.xml).
// Like StudyHelperApplication (Ch. 10) and CatsApplication (Ch. 11), it creates the
// repositories so every ViewModel shares the same ones.
class WorkoutTrackerApplication : Application() {

   lateinit var workoutRepository: WorkoutRepository
   lateinit var exerciseRepository: ExerciseRepository

   // Used to create PreferenceStorage for DataStore (Ch. 9.2)
   lateinit var appContext: Context

   override fun onCreate() {
      super.onCreate()
      appContext = applicationContext
      workoutRepository = WorkoutRepository(this)

      // Build Retrofit for the wger API, like Figure 11.3.4
      val retrofit: Retrofit = Retrofit.Builder()
         .addConverterFactory(GsonConverterFactory.create())
         .baseUrl("https://wger.de/api/v2/")
         .build()

      exerciseRepository = ExerciseRepository(retrofit.create(WgerApiService::class.java))
   }
}
