package com.example.fitnessapp_8.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.fitnessapp_8.Routes
import com.example.fitnessapp_8.data.local.WorkoutEntity
import com.example.fitnessapp_8.data.preferences.UserPreferences
import com.example.fitnessapp_8.data.repository.WorkoutRepository
import com.example.fitnessapp_8.ui.theme.FitnessColors
import com.example.fitnessapp_8.viewmodel.ListViewModel
import com.example.fitnessapp_8.viewmodel.NetworkState
import com.example.fitnessapp_8.viewmodel.SettingsViewModel

@Composable
fun MainScreen(
    navController: NavController,
    repository: WorkoutRepository,
    prefs: UserPreferences,
    settingsVm: SettingsViewModel
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val tabs = listOf(
        Triple("Список", Icons.Default.List,   0),
        Triple("Профіль", Icons.Default.Person, 1),
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                tabs.forEach { (label, icon, index) ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when (selectedTab) {
                0 -> ListTab(
                    onItemClick = { navController.navigate(Routes.detail(it)) },
                    onAddClick  = { navController.navigate(Routes.ADD_WORKOUT) },
                    repository  = repository,
                    prefs       = prefs
                )
                1 -> SettingsTab(settingsVm = settingsVm)
            }
        }
    }
}

@Composable
fun TabHeader(
    title: String,
    onReload: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primary)
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onPrimary
            )

            IconButton(onClick = onReload) {
                Icon(
                    Icons.Default.Refresh,
                    contentDescription = "Оновити",
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }
}

// Завдання 3 + 4 + 5 — ListTab з мережею, FAB, офлайн-банером, Snackbar
@Composable
fun ListTab(
    onItemClick: (Int) -> Unit,
    onAddClick: () -> Unit,
    repository: WorkoutRepository,
    prefs: UserPreferences,
    vm: ListViewModel = viewModel(factory = ListViewModel.Factory(repository, prefs))
) {
    val workouts by vm.displayedWorkouts.collectAsStateWithLifecycle()
    val networkState by vm.networkState.collectAsStateWithLifecycle()
    val showFavOnly by vm.showFavoritesOnly.collectAsStateWithLifecycle()
    val snackbarMsg by vm.snackbarMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    // Завдання 5 — Snackbar для CRUD-помилок
    LaunchedEffect(snackbarMsg) {
        snackbarMsg?.let {
            snackbarHostState.showSnackbar(it)
            vm.clearSnackbar()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            // Завдання 4 — FAB для переходу на AddWorkoutScreen
            FloatingActionButton(onClick = onAddClick) {
                Icon(Icons.Default.Add, contentDescription = "Додати тренування")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            TabHeader(
                title = "Тренування",
                onReload = { vm.loadWorkouts() }
            )
            // Завдання 5 — офлайн-банер
            if (networkState == NetworkState.Offline) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFFFF3CD))
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Text(
                        "Офлайн-режим — відображаються кешовані дані",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF856404)
                    )
                }
            }

            // Завдання 5 — повний екран помилки з кнопкою "Повторити"
            if (networkState is NetworkState.Error) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Default.WifiOff, contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(48.dp))
                        Text(
                            (networkState as NetworkState.Error).message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 32.dp)
                        )
                        Button(onClick = { vm.loadWorkouts() }) {
                            Text("Повторити")
                        }
                    }
                }
                return@Column
            }

            // Індикатор завантаження
            if (networkState == NetworkState.Loading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            // Фільтр "лише обрані"
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    if (showFavOnly) "Показати всі" else "⭐ Лише обрані",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable { vm.toggleShowFavorites() }
                )
                Text(
                    "Знайдено: ${workouts.size}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (workouts.isEmpty() && networkState != NetworkState.Loading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        if (showFavOnly) "Немає обраних тренувань.\nДодай зірочку до улюблених."
                        else "Список порожній.",
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp,
                        top = 4.dp, bottom = 80.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(workouts, key = { it.apiId ?: it.id })  { workout ->
                        WorkoutListCard(
                            workout         = workout,
                            onClick         = { onItemClick(workout.id) },
                            onFavoriteClick = { vm.toggleFavorite(workout) },
                            // Завдання 4 — видалення через API
                            onDeleteClick   = { vm.deleteWorkout(workout) }
                        )
                    }
                }
            }
        }
    }
}

// Завдання 4 — картка з кнопкою видалення
@Composable
fun WorkoutListCard(
    workout: WorkoutEntity,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onDeleteClick: () -> Unit = {}
) {
    val categoryColor = FitnessColors.forCategory(workout.category)

    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.FitnessCenter, contentDescription = null,
                    tint = categoryColor, modifier = Modifier.size(26.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(workout.name, style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface)
                Text("${workout.category} • ${workout.duration} хв • ${workout.calories} ккал",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = onFavoriteClick) {
                Icon(
                    if (workout.isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                    contentDescription = "Обране",
                    tint = if (workout.isFavorite) MaterialTheme.colorScheme.tertiary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            // Завдання 4 — кнопка DELETE
            IconButton(onClick = onDeleteClick) {
                Icon(Icons.Default.Delete, contentDescription = "Видалити",
                    tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}