package com.example.workouttracker.ui.search

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.workouttracker.data.Exercise

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseSearchScreen(
   modifier: Modifier = Modifier,
   viewModel: ExerciseSearchViewModel = viewModel(
      factory = ExerciseSearchViewModel.Factory
   ),
   onUpClick: () -> Unit = {},
   onExerciseSelected: (String) -> Unit = {}
) {
   Scaffold(
      topBar = {
         TopAppBar(
            title = { Text("Choose Exercise") },
            colors = TopAppBarDefaults.topAppBarColors(
               containerColor = MaterialTheme.colorScheme.primaryContainer
            ),
            navigationIcon = {
               IconButton(onClick = onUpClick) {
                  Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
               }
            }
         )
      }
   ) { innerPadding ->
      Column(
         modifier = modifier
            .padding(innerPadding)
            .fillMaxSize()
      ) {
         OutlinedTextField(
            value = viewModel.query,
            onValueChange = { viewModel.changeQuery(it) },
            placeholder = { Text("Search exercises") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
               if (viewModel.query.isNotEmpty()) {
                  IconButton(onClick = { viewModel.changeQuery("") }) {
                     Icon(Icons.Default.Clear, contentDescription = "Clear search")
                  }
               }
            },
            singleLine = true,
            // The keyboard's Search key searches right away
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { viewModel.search() }),
            modifier = Modifier
               .fillMaxWidth()
               .padding(16.dp)
         )

         // Lets the user log an exercise that isn't in wger's database,
         // or keep going when there's no internet
         if (viewModel.query.isNotBlank()) {
            OutlinedButton(
               onClick = { onExerciseSelected(viewModel.query.trim()) },
               modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 16.dp)
            ) {
               Icon(Icons.Default.Add, contentDescription = null)
               Text("  Add \"${viewModel.query.trim()}\" as a custom exercise")
            }
         }

         // Show the screen that matches the current state of the web request (Ch. 11.5)
         when (val state = viewModel.uiState) {
            is ExerciseSearchUiState.Loading -> LoadingScreen()
            is ExerciseSearchUiState.Error -> ErrorScreen(onRetry = { viewModel.search() })
            is ExerciseSearchUiState.Success -> ExerciseResults(
               exercises = state.exercises,
               selectedCategory = viewModel.selectedCategory,
               onCategorySelected = { viewModel.selectCategory(it) },
               onExerciseClick = { onExerciseSelected(it.name) }
            )
         }
      }
   }
}

@Composable
fun ExerciseResults(
   exercises: List<Exercise>,
   selectedCategory: String?,
   onCategorySelected: (String?) -> Unit,
   onExerciseClick: (Exercise) -> Unit
) {
   if (exercises.isEmpty()) {
      Text(
         text = "No exercises found. Try another search, or add it as a custom exercise.",
         textAlign = TextAlign.Center,
         modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp)
      )
      return
   }

   // Category filter chips, built from the categories in the results.
   // If the selected category isn't in these results, show everything.
   val categories = exercises.map { it.category }.distinct().sorted()
   val activeCategory = selectedCategory?.takeIf { it in categories }
   val shownExercises = exercises.filter { activeCategory == null || it.category == activeCategory }

   // Horizontal lazy list (Ch. 6.1)
   LazyRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
   ) {
      item {
         FilterChip(
            selected = activeCategory == null,
            onClick = { onCategorySelected(null) },
            label = { Text("All") }
         )
      }
      items(categories) { category ->
         FilterChip(
            selected = category == activeCategory,
            onClick = { onCategorySelected(category) },
            label = { Text(category) }
         )
      }
   }

   LazyColumn(
      verticalArrangement = Arrangement.spacedBy(8.dp),
      contentPadding = PaddingValues(16.dp)
   ) {
      items(
         items = shownExercises,
         key = { exercise -> exercise.id }
      ) { exercise ->
         ExerciseCard(
            exercise = exercise,
            onClick = { onExerciseClick(exercise) }
         )
      }
      item {
         // wger's data is shared under a Creative Commons license that asks for credit
         Text(
            text = "Exercise data from wger.de",
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center,
            modifier = Modifier
               .fillMaxWidth()
               .padding(top = 8.dp)
         )
      }
   }
}

@Composable
fun ExerciseCard(
   exercise: Exercise,
   onClick: () -> Unit
) {
   Card(
      modifier = Modifier
         .fillMaxWidth()
         .clickable(onClick = onClick)
   ) {
      Row(
         verticalAlignment = Alignment.CenterVertically,
         modifier = Modifier.padding(12.dp)
      ) {
         ExerciseImage(exercise.imageUrl)
         Column(modifier = Modifier.padding(start = 16.dp)) {
            Text(exercise.name, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            val details = listOf(exercise.category, exercise.equipment)
               .filter { it.isNotBlank() }
               .joinToString(" · ")
            Text(details, style = MaterialTheme.typography.bodyMedium)
         }
      }
   }
}

// Downloads and shows the exercise picture with Coil's AsyncImage (Ch. 11.4).
// Many exercises don't have a picture, so a plain box is shown instead.
@Composable
fun ExerciseImage(imageUrl: String?) {
   val imageModifier = Modifier
      .size(64.dp)
      .clip(RoundedCornerShape(8.dp))
      .background(MaterialTheme.colorScheme.surfaceVariant)

   if (imageUrl == null) {
      Box(imageModifier)
   } else {
      AsyncImage(
         model = ImageRequest.Builder(LocalContext.current)
            .data(imageUrl)
            .crossfade(true)
            .build(),
         contentDescription = null,
         contentScale = ContentScale.Crop,
         modifier = imageModifier.background(androidx.compose.ui.graphics.Color.White)
      )
   }
}

// Like the book's LoadingScreen (Ch. 11.5)
@Composable
fun LoadingScreen() {
   Box(
      contentAlignment = Alignment.Center,
      modifier = Modifier
         .fillMaxWidth()
         .padding(48.dp)
   ) {
      CircularProgressIndicator()
   }
}

// Like the book's ErrorScreen (Ch. 11.5), plus a Retry button
@Composable
fun ErrorScreen(onRetry: () -> Unit) {
   Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
      modifier = Modifier
         .fillMaxWidth()
         .padding(32.dp)
   ) {
      Icon(
         Icons.Default.Warning,
         contentDescription = null,
         modifier = Modifier.size(48.dp)
      )
      Text(
         text = "Couldn't load exercises. Check your internet connection.",
         textAlign = TextAlign.Center
      )
      Button(onClick = onRetry) {
         Text("Retry")
      }
   }
}
