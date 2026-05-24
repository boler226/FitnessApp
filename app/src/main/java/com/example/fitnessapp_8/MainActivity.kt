package com.example.fitnessapp_8

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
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
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
object Routes {
    const val ONBOARDING = "onboarding"
    const val ENTER_NAME = "enter_name"
    const val MAIN = "main"
    const val DETAIL = "detail/{workoutId}"
    const val ADD_WORKOUT = "add_workout"
    fun detail(id: Int) = "detail/$id"
    const val MEDIA = "media/{workoutId}"
    fun media(id: Int) = "media/$id"
}

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val db         = AppDatabase.getInstance(this)
        val repository = WorkoutRepository(db.workoutDao(), RetrofitClient.api)
        val prefs      = UserPreferences(this)

        enableEdgeToEdge()
        setContent {
            AppTheme {
                // Завдання 1, 5 — отримуємо клас розміру екрану
                val windowSizeClass = calculateWindowSizeClass(this).widthSizeClass
                AppNavigation(
                    repository = repository,
                    prefs = prefs,
                    windowSizeClass = windowSizeClass
                )
            }
        }
    }
}

@Composable
fun AppNavigation(
    repository: WorkoutRepository,
    prefs: UserPreferences,
    windowSizeClass: WindowWidthSizeClass
) {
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
                settingsVm = settingsVm,
                windowSizeClass = windowSizeClass
            )
        }
        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument("workoutId") { type = NavType.IntType })
        ) { backStack ->
            val id = backStack.arguments?.getInt("workoutId") ?: 0
            DetailScreen(
                navController = navController,
                workoutId = id,
                repository = repository
            )
        }
        composable(Routes.ADD_WORKOUT) {
            AddWorkoutScreen(
                navController = navController,
                repository = repository,
                windowSizeClass = windowSizeClass
            )
        }
        composable(
            route = Routes.MEDIA,
            arguments = listOf(navArgument("workoutId") { type = NavType.IntType })
        ) { backStack ->
            val id = backStack.arguments?.getInt("workoutId") ?: 0
            // Топ-бар з кнопкою назад
            Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.primary)
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 12.dp)
                ) {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Назад",
                            tint = MaterialTheme.colorScheme.onPrimary)
                    }
                    Text("Медіа та локація",
                        modifier = Modifier.align(Alignment.Center),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimary)
                }
                MediaLocationScreen(workoutId = id, repository = repository)
            }
        }
    }
}