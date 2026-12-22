package com.example.workouttracker.data

import retrofit2.http.GET
import retrofit2.http.Query

// Retrofit interface for the wger exercise database, like CatApiService (Ch. 11.3).
// Full URL example:
// https://wger.de/api/v2/exerciseinfo/?name__search=bench&language__code=en&limit=20
interface WgerApiService {

   // @Query adds "?name=value" to the URL. A null value leaves that parameter out,
   // so passing a null term returns a general list of exercises.
   @GET("exerciseinfo/")
   suspend fun searchExercises(
      @Query("name__search") term: String?,
      @Query("language__code") languageCode: String = "en",
      @Query("limit") limit: Int = 20
   ): ExerciseInfoResponse
}
