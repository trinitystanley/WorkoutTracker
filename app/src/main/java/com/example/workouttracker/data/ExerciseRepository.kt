package com.example.workouttracker.data

// Gets exercises from the wger web API, like CatsRepository (Ch. 11.3)
class ExerciseRepository(private val wgerApiService: WgerApiService) {

   // wger's language ID for English (from the "language" field in the JSON)
   private val englishLanguageId = 2

   // Throws an exception if there's no internet or the server has a problem.
   // ExerciseSearchViewModel catches it and shows an error screen (Ch. 11.5).
   suspend fun searchExercises(term: String): List<Exercise> {
      val response = wgerApiService.searchExercises(term.ifBlank { null })

      return response.results.orEmpty().mapNotNull { info ->
         // Each exercise has names in many languages, so use the English one.
         // Skip the exercise if it has no English name.
         val name = info.translations
            ?.firstOrNull { it.language == englishLanguageId }
            ?.name
            ?.trim()
            ?: return@mapNotNull null

         // Use the small thumbnail of the main image if there is one
         val mainImage = info.images?.firstOrNull { it.isMain } ?: info.images?.firstOrNull()

         Exercise(
            id = info.id,
            name = name,
            category = info.category?.name ?: "Other",
            equipment = info.equipment.orEmpty().mapNotNull { it.name }.joinToString(", "),
            imageUrl = mainImage?.thumbnails?.small ?: mainImage?.image
         )
      }
   }
}
