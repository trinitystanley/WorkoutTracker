package com.example.workouttracker.data

import com.google.gson.annotations.SerializedName

// These classes match the JSON that wger sends back, so Gson can convert the JSON into
// Kotlin objects (Ch. 11.3). Only the fields the app needs are listed, and Gson ignores the rest.
//
// Fields are nullable because Gson leaves a field null if it's missing from the JSON,
// even if the Kotlin type says it can't be null.
//
// Example of the JSON (shortened):
// { "count": 28,
//   "results": [ { "id": 73,
//                  "category": { "id": 11, "name": "Chest" },
//                  "equipment": [ { "id": 1, "name": "Barbell" } ],
//                  "images": [ { "image": "https://...png", "is_main": true,
//                                "thumbnails": { "small": "https://...png" } } ],
//                  "translations": [ { "name": "Bench Press", "language": 2 } ] } ] }

data class ExerciseInfoResponse(
   val count: Int,
   val results: List<ExerciseInfo>?
)

data class ExerciseInfo(
   val id: Int,
   val category: NamedItem?,
   val equipment: List<NamedItem>?,
   val images: List<ExerciseImage>?,
   val translations: List<Translation>?
)

// Used for both category and equipment, since both look like { "id": 1, "name": "..." }
data class NamedItem(
   val id: Int,
   val name: String?
)

data class ExerciseImage(
   val image: String?,
   val thumbnails: Thumbnails?,

   // The JSON name is "is_main", but Kotlin style is camelCase. @SerializedName tells
   // Gson which JSON field to use. (The book's sidebar calls this @SerialName, which is
   // the kotlinx.serialization annotation. With the Gson converter it's @SerializedName.)
   @SerializedName("is_main")
   val isMain: Boolean
)

data class Thumbnails(
   val small: String?,
   val medium: String?
)

data class Translation(
   val name: String?,
   val language: Int
)
