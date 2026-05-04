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
        Triple("Список",  Icons.Default.List,   0),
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
                    repository = repository,
                    prefs = prefs
                )
                1 -> SettingsTab(settingsVm = settingsVm)
            }
        }
    }
}

@Composable
fun TabHeader(title: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primary)
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Text(title, style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onPrimary)
    }
}

// Завдання 2 + 3 + 5 — ListTab з Room, сортуванням з DataStore та фільтром обраних
@Composable
fun ListTab(
    onItemClick: (Int) -> Unit,
    repository: WorkoutRepository,
    prefs: UserPreferences,
    vm: ListViewModel = viewModel(factory = ListViewModel.Factory(repository, prefs))
) {
    val workouts by vm.displayedWorkouts.collectAsStateWithLifecycle()
    val sortMode by vm.sortMode.collectAsStateWithLifecycle()
    val showFavoritesOnly by vm.showFavoritesOnly.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TabHeader("Тренування")

        // Завдання 5 — сортування читається і зберігається у DataStore
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            vm.sortOptions.forEach { option ->
                FilterChip(
                    selected = sortMode == option,
                    onClick = { vm.setSortMode(option) },
                    label = { Text(option, style = MaterialTheme.typography.labelSmall) }
                )
            }
        }

        // Завдання 3 — перемикач "лише обрані"
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                if (showFavoritesOnly) "Показати всі" else "⭐ Лише обрані",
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

        if (workouts.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    if (showFavoritesOnly) "Немає обраних тренувань.\nДодай зірочку до улюблених."
                    else "Список порожній.",
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(workouts, key = { it.id }) { workout ->
                    WorkoutListCard(
                        workout = workout,
                        onClick = { onItemClick(workout.id) },
                        onFavoriteClick = { vm.toggleFavorite(workout) }
                    )
                }
            }
        }
    }
}

// Завдання 3 — картка з кнопкою обраного
@Composable
fun WorkoutListCard(
    workout: WorkoutEntity,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit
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
            // Завдання 3 — кнопка зірочки, стан зберігається у Room
            IconButton(onClick = onFavoriteClick) {
                Icon(
                    if (workout.isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                    contentDescription = "Обране",
                    tint = if (workout.isFavorite) MaterialTheme.colorScheme.tertiary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}