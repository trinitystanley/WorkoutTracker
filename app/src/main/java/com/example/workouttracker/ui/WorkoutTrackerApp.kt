package com.example.workouttracker.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.workouttracker.ui.history.HistoryScreen
import com.example.workouttracker.ui.history.WorkoutDetailScreen
import com.example.workouttracker.ui.home.HomeScreen
import com.example.workouttracker.ui.search.ExerciseSearchScreen
import com.example.workouttracker.ui.settings.SettingsScreen
import com.example.workouttracker.ui.workout.ActiveWorkoutScreen
import kotlinx.serialization.Serializable

// Navigation routes (Ch. 7.3). WorkoutDetail has a route argument (Ch. 7.4).
sealed class Routes {
   @Serializable
   data object Home

   @Serializable
   data object History

   @Serializable
   data object Settings

   @Serializable
   data object ActiveWorkout

   @Serializable
   data object ExerciseSearch

   @Serializable
   data class WorkoutDetail(
      val workoutId: Long
   )
}

// Key used to send the chosen exercise name from Exercise Search back to Active Workout
const val PICKED_EXERCISE_KEY = "picked_exercise"


// The three screens in the bottom navigation bar (Ch. 7.6, Figure 7.6.1)
enum class AppScreen(val route: Any, val title: String, val icon: ImageVector) {
   HOME(Routes.Home, "Home", Icons.Default.Home),
   HISTORY(Routes.History, "History", Icons.AutoMirrored.Filled.List),
   SETTINGS(Routes.Settings, "Settings", Icons.Default.Settings)
}

@Composable
fun WorkoutTrackerApp() {
   val navController = rememberNavController()

   // Only show the bottom bar on the three main screens. Screens like Active Workout
   // have their own Up button instead.
   val backStackEntry by navController.currentBackStackEntryAsState()
   val currentRoute = backStackEntry?.destination?.route
   val showBottomBar = AppScreen.entries.any { currentRoute?.endsWith(it.route.toString()) == true }

   Scaffold(
      bottomBar = {
         if (showBottomBar) {
            BottomNavBar(navController)
         }
      },
      // Each screen has its own Scaffold and TopAppBar (like the Ch. 10 screens), so this
      // outer Scaffold doesn't add status bar padding. Otherwise the top would get padded twice.
      contentWindowInsets = WindowInsets(0, 0, 0, 0)
   ) { innerPadding ->
      NavHost(
         navController = navController,
         startDestination = Routes.Home,
         modifier = Modifier
            .padding(innerPadding)
            .consumeWindowInsets(innerPadding)
      ) {
         composable<Routes.Home> {
            HomeScreen(
               onStartWorkout = {
                  navController.navigate(Routes.ActiveWorkout)
               }
            )
         }
         composable<Routes.History> {
            HistoryScreen(
               onWorkoutClick = { workoutId ->
                  navController.navigate(Routes.WorkoutDetail(workoutId))
               }
            )
         }
         composable<Routes.WorkoutDetail> {
            // WorkoutDetailViewModel reads the workoutId route argument itself
            WorkoutDetailScreen(
               onUpClick = { navController.navigateUp() }
            )
         }
         composable<Routes.Settings> {
            SettingsScreen()
         }
         composable<Routes.ActiveWorkout> { backStackEntry ->
            // Watches for an exercise sent back from the Exercise Search screen
            val pickedExercise by backStackEntry.savedStateHandle
               .getStateFlow<String?>(PICKED_EXERCISE_KEY, null)
               .collectAsStateWithLifecycle()

            ActiveWorkoutScreen(
               onUpClick = { navController.navigateUp() },
               // After saving, go back to Home, which updates automatically
               // because it reads its data from Room as a Flow
               onWorkoutSaved = { navController.navigateUp() },
               onAddExercise = { navController.navigate(Routes.ExerciseSearch) },
               pickedExercise = pickedExercise,
               onPickedExerciseHandled = {
                  backStackEntry.savedStateHandle[PICKED_EXERCISE_KEY] = null
               }
            )
         }
         composable<Routes.ExerciseSearch> {
            ExerciseSearchScreen(
               onUpClick = { navController.navigateUp() },
               onExerciseSelected = { exerciseName ->
                  // Returning a result to the previous screen: store the name in the
                  // previous screen's SavedStateHandle, then go back to it
                  navController.previousBackStackEntry
                     ?.savedStateHandle
                     ?.set(PICKED_EXERCISE_KEY, exerciseName)
                  navController.navigateUp()
               }
            )
         }
      }
   }
}

// Bottom navigation bar, from Ch. 7.6
@Composable
fun BottomNavBar(navController: NavController) {
   val backStackEntry by navController.currentBackStackEntryAsState()
   val currentRoute = backStackEntry?.destination?.route

   NavigationBar {
      AppScreen.entries.forEach { item ->
         NavigationBarItem(
            selected = currentRoute?.endsWith(item.route.toString()) == true,
            onClick = {
               navController.navigate(item.route) {
                  // Pop back to Home so the back stack never piles up (Ch. 7.6)
                  popUpTo(navController.graph.startDestinationId)
                  // Tapping the tab you're already on doesn't open a second copy
                  launchSingleTop = true
               }
            },
            icon = {
               Icon(item.icon, contentDescription = item.title)
            },
            label = {
               Text(item.title)
            }
         )
      }
   }
}
