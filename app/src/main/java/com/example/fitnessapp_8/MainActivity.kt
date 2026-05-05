package com.example.fitnessapp_8

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.fitnessapp_8.data.local.AppDatabase
import com.example.fitnessapp_8.data.preferences.UserPreferences
import com.example.fitnessapp_8.data.remote.RetrofitClient
import com.example.fitnessapp_8.data.repository.WorkoutRepository
import com.example.fitnessapp_8.ui.*
import com.example.fitnessapp_8.ui.theme.AppTheme
import com.example.fitnessapp_8.viewmodel.SettingsViewModel
import kotlinx.coroutines.launch

object Routes {
    const val ONBOARDING = "onboarding"
    const val ENTER_NAME = "enter_name"
    const val MAIN = "main"
    const val DETAIL = "detail/{workoutId}"
    const val ADD_WORKOUT = "add_workout" // новий маршрут

    fun detail(id: Int) = "detail/$id"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val db = AppDatabase.getInstance(this)
        // Передаємо і DAO, і Retrofit API
        val repository = WorkoutRepository(db.workoutDao(),RetrofitClient.api)
        val prefs = UserPreferences(this)

        enableEdgeToEdge()
        setContent {
            AppTheme {
                AppNavigation(repository = repository, prefs = prefs)
            }
        }
    }
}

@Composable
fun AppNavigation(repository: WorkoutRepository, prefs: UserPreferences) {
    val navController = rememberNavController()

    val settingsVm: SettingsViewModel = viewModel(
        factory = SettingsViewModel.Factory(prefs)
    )

    val isOnboardingRequired by settingsVm.isOnboardingRequired.collectAsStateWithLifecycle()
    val startDestination = if (isOnboardingRequired) Routes.ONBOARDING else Routes.MAIN

    NavHost(navController = navController, startDestination = startDestination) {
        composable(Routes.ONBOARDING) {
            OnboardingScreen(navController = navController, settingsVm = settingsVm)
        }
        composable(Routes.ENTER_NAME) {
            EnterNameScreen(navController = navController, settingsVm = settingsVm)
        }
        composable(Routes.MAIN) {
            MainScreen(
                navController = navController,
                repository = repository,
                prefs = prefs,
                settingsVm = settingsVm
            )
        }
        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument("workoutId") { type = NavType.IntType })
        ) { backStack ->
            val id = backStack.arguments?.getInt("workoutId") ?: 0
            DetailScreen(navController = navController, workoutId = id, repository = repository)
        }
        // Завдання 4 — екран додавання
        composable(Routes.ADD_WORKOUT) {
            AddWorkoutScreen(navController = navController, repository = repository)
        }
    }
}