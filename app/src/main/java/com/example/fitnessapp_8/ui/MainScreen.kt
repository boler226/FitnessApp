package com.example.fitnessapp_8.ui

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.DismissDirection
import androidx.compose.material.DismissValue
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.SwipeToDismiss
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material.rememberDismissState
import androidx.compose.material3.*
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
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
    settingsVm: SettingsViewModel,
    windowSizeClass: WindowWidthSizeClass
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val tabs = listOf(
        Triple("Список", Icons.Default.List, 0),
        Triple("Профіль", Icons.Default.Person, 1),
    )

    androidx.compose.material3.Scaffold(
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
                    onAddClick = { navController.navigate(Routes.ADD_WORKOUT) },
                    repository = repository,
                    prefs = prefs,
                    windowSizeClass = windowSizeClass
                )
                1 -> SettingsTab(settingsVm = settingsVm)
            }
        }
    }
}

@Composable
fun TabHeader(title: String, onReload: () -> Unit = {}) {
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
            Text(title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onPrimary)
            IconButton(onClick = onReload) {
                Icon(Icons.Default.Refresh, contentDescription = "Оновити",
                    tint = MaterialTheme.colorScheme.onPrimary)
            }
        }
    }
}

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun ListTab(
    onItemClick: (Int) -> Unit,
    onAddClick: () -> Unit,
    repository: WorkoutRepository,
    prefs: UserPreferences,
    windowSizeClass: WindowWidthSizeClass,
    vm: ListViewModel = viewModel(factory = ListViewModel.Factory(repository, prefs))
) {
    val workouts by vm.displayedWorkouts.collectAsStateWithLifecycle()
    val networkState by vm.networkState.collectAsStateWithLifecycle()
    val showFavOnly by vm.showFavoritesOnly.collectAsStateWithLifecycle()
    val snackbarMsg by vm.snackbarMessage.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var selectedId by rememberSaveable { mutableStateOf<Int?>(null) }
    val isExpanded = windowSizeClass == WindowWidthSizeClass.Expanded

    LaunchedEffect(snackbarMsg) {
        snackbarMsg?.let { snackbarHostState.showSnackbar(it); vm.clearSnackbar() }
    }

    // Завдання 4 — pull-to-refresh стан
    val pullRefreshState = rememberPullRefreshState(
        refreshing = networkState == NetworkState.Loading,
        onRefresh = { vm.loadWorkouts() }
    )

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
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
            TabHeader(title = "Тренування", onReload = { vm.loadWorkouts() })

            if (networkState == NetworkState.Offline) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFFFF3CD))
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Text("Офлайн-режим — відображаються кешовані дані",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF856404))
                }
            }

            if (networkState is NetworkState.Error) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Default.WifiOff, contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(48.dp))
                        Text((networkState as NetworkState.Error).message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 32.dp))
                        Button(onClick = { vm.loadWorkouts() }) { Text("Повторити") }
                    }
                }
                return@Column
            }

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
                Text("Знайдено: ${workouts.size}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                if (isExpanded) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        // Завдання 4 — pull-to-refresh обгортка для лівої панелі
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .pullRefresh(pullRefreshState)
                        ) {
                            LazyColumn(
                                contentPadding = PaddingValues(
                                    start = 16.dp, end = 8.dp, top = 4.dp, bottom = 80.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Завдання 1 — AnimatedVisibility для кожного елемента
                                items(workouts, key = { it.id })
                                { workout ->
                                    AnimatedWorkoutCard(
                                        workout = workout,
                                        onClick = { selectedId = workout.id },
                                        onFavoriteClick = { vm.toggleFavorite(workout) },
                                        onDeleteClick = { vm.deleteWorkout(workout) },
                                        onToggleFavoriteFromMenu = { vm.toggleFavorite(workout) },
                                        isSelected = selectedId == workout.id
                                    )
                                }
                            }
                            // Завдання 4 — індикатор pull-to-refresh
                            PullRefreshIndicator(
                                refreshing = networkState == NetworkState.Loading,
                                state = pullRefreshState,
                                modifier = Modifier.align(Alignment.TopCenter),
                                contentColor = MaterialTheme.colorScheme.primary
                            )
                        }

                        VerticalDivider()

                        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                            if (selectedId != null) {
                                DetailScreen(
                                    navController = rememberNavController(),
                                    workoutId = selectedId!!,
                                    repository = repository,
                                    showBackButton = false
                                )
                            } else {
                                Box(modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center) {
                                    Text("Оберіть тренування зі списку",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                } else {
                    // Завдання 4 — pull-to-refresh для телефону
                    Box(modifier = Modifier.fillMaxSize().pullRefresh(pullRefreshState)) {
                        LazyColumn(
                            contentPadding = PaddingValues(
                                start = 16.dp, end = 16.dp, top = 4.dp, bottom = 80.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(workouts, key = { it.id })
                            { workout ->
                                AnimatedWorkoutCard(
                                    workout = workout,
                                    onClick = { onItemClick(workout.id) },
                                    onFavoriteClick = { vm.toggleFavorite(workout) },
                                    onDeleteClick = { vm.deleteWorkout(workout) },
                                    onToggleFavoriteFromMenu = { vm.toggleFavorite(workout) },
                                    isSelected = false
                                )
                            }
                        }
                        PullRefreshIndicator(
                            refreshing = networkState == NetworkState.Loading,
                            state = pullRefreshState,
                            modifier = Modifier.align(Alignment.TopCenter),
                            contentColor = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

// Завдання 1, 3, 5 — картка з анімацією появи, swipe-to-dismiss та long press
@OptIn(ExperimentalMaterialApi::class)
@Composable
fun AnimatedWorkoutCard(
    workout: WorkoutEntity,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onToggleFavoriteFromMenu: () -> Unit,
    isSelected: Boolean = false
) {
    // Завдання 5 — стан контекстного меню
    var showMenu by remember { mutableStateOf(false) }

    // Завдання 3 — swipe-to-dismiss
    val dismissState = rememberDismissState(
        confirmStateChange = { dismissValue ->
            if (dismissValue == DismissValue.DismissedToStart) {
                onDeleteClick()
                true
            } else false
        }
    )

    // Завдання 1 — анімація появи елемента
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(300)) +
                slideInVertically(animationSpec = tween(300)) { it / 2 },
        exit = fadeOut(animationSpec = tween(200)) +
                shrinkVertically(animationSpec = tween(200))
    ) {
        // Завдання 3 — SwipeToDismiss обгортка
        SwipeToDismiss(
            state = dismissState,
            directions = setOf(DismissDirection.EndToStart),
            background = {
                // Червоний фон з іконкою при свайпі
                val color by animateColorAsState(
                    targetValue = if (dismissState.dismissDirection == DismissDirection.EndToStart)
                        MaterialTheme.colorScheme.errorContainer
                    else Color.Transparent,
                    label = "swipe_bg"
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(14.dp))
                        .background(color)
                        .padding(horizontal = 20.dp),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Icon(Icons.Default.Delete, contentDescription = "Видалити",
                        tint = MaterialTheme.colorScheme.onErrorContainer)
                }
            },
            dismissContent = {
                WorkoutListCard(
                    workout = workout,
                    onClick = onClick,
                    onFavoriteClick = onFavoriteClick,
                    onDeleteClick = onDeleteClick,
                    onLongClick = { showMenu = true },
                    isSelected = isSelected
                )
            }
        )
    }

    // Завдання 5 — контекстне меню після long press
    DropdownMenu(
        expanded = showMenu,
        onDismissRequest = { showMenu = false }
    ) {
        DropdownMenuItem(
            text = { Text(if (workout.isFavorite) "Прибрати з обраних" else "Додати до обраних") },
            onClick = { onToggleFavoriteFromMenu(); showMenu = false },
            leadingIcon = {
                Icon(
                    if (workout.isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                    contentDescription = null
                )
            }
        )
        DropdownMenuItem(
            text = { Text("Видалити") },
            onClick = { onDeleteClick(); showMenu = false },
            leadingIcon = {
                Icon(Icons.Default.Delete, contentDescription = null,
                    tint = MaterialTheme.colorScheme.error)
            }
        )
    }
}

@Composable
fun WorkoutListCard(
    workout: WorkoutEntity,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onDeleteClick: () -> Unit = {},
    onLongClick: () -> Unit = {},
    isSelected: Boolean = false
) {
    val categoryColor = FitnessColors.forCategory(workout.category)
    val containerColor = if (isSelected)
        MaterialTheme.colorScheme.primaryContainer
    else
        MaterialTheme.colorScheme.surface

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {}  // Завдання 4
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { onClick() },
                    onLongPress = { onLongClick() }
                )
            },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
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
                Icon(
                    Icons.Default.FitnessCenter,
                    // Завдання 4 — contentDescription для іконки категорії
                    contentDescription = "Категорія ${workout.category}",
                    tint = categoryColor,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(workout.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface)
                Text("${workout.category} • ${workout.duration} хв • ${workout.calories} ккал",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(
                onClick = onFavoriteClick,
                modifier = Modifier.semantics {
                    // Завдання 4 — роль і опис для кнопки обраного
                    role = Role.Button
                    contentDescription = if (workout.isFavorite)
                        "Прибрати ${workout.name} з обраних"
                    else
                        "Додати ${workout.name} до обраних"
                }
            ) {
                Icon(
                    if (workout.isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                    contentDescription = null,  // null бо описано у батьківському semantics
                    tint = if (workout.isFavorite) MaterialTheme.colorScheme.tertiary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = onDeleteClick,
                modifier = Modifier.semantics {
                    // Завдання 4 — роль і опис для кнопки видалення
                    role = Role.Button
                    contentDescription = "Видалити тренування ${workout.name}"
                }
            ) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}