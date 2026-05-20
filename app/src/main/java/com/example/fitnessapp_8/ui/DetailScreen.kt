package com.example.fitnessapp_8.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.fitnessapp_8.Routes
import com.example.fitnessapp_8.data.local.WorkoutEntity
import com.example.fitnessapp_8.data.repository.WorkoutRepository
import com.example.fitnessapp_8.ui.theme.FitnessColors
import com.example.fitnessapp_8.viewmodel.DetailUiState
import com.example.fitnessapp_8.viewmodel.DetailViewModel

@Composable
fun DetailScreen(
    navController: NavController,
    workoutId: Int,
    repository: WorkoutRepository,
    showBackButton: Boolean = true,
    vm: DetailViewModel = viewModel(factory = DetailViewModel.Factory(workoutId, repository))
) {
    val uiState by vm.uiState.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primary)
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 12.dp)
        ) {
            if (showBackButton) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Назад",
                        tint = MaterialTheme.colorScheme.onPrimary)
                }
            }
            Text("Деталі тренування",
                modifier = Modifier.align(Alignment.Center),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onPrimary)
        }

        when (val state = uiState) {
            is DetailUiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }
            is DetailUiState.Error -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Default.Warning, contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(48.dp))
                        Text(state.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center)
                        Button(onClick = { vm.retry() }) { Text("Повторити") }
                    }
                }
            }
            is DetailUiState.Success -> {
                DetailContent(
                    workout = state.workout,
                    related = state.related,
                    onFavoriteClick = { vm.toggleFavorite(state.workout) },
                    onRelatedClick = { navController.navigate(Routes.detail(it)) },
                    onMediaClick = { navController.navigate(Routes.media(state.workout.id)) }
                )
            }
        }
    }
}

@Composable
fun DetailContent(
    workout: WorkoutEntity,
    related: List<WorkoutEntity>,
    onFavoriteClick: () -> Unit,
    onRelatedClick: (Int) -> Unit,
    onMediaClick: () -> Unit
) {
    val categoryColor = FitnessColors.forCategory(workout.category)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
            contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.FitnessCenter, contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(52.dp))
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(3.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(workout.name,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f))
                    IconButton(onClick = onFavoriteClick) {
                        Icon(
                            if (workout.isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                            contentDescription = "Обране",
                            tint = if (workout.isFavorite) MaterialTheme.colorScheme.tertiary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(workout.category,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer)
                }

                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DetailChip(Modifier.weight(1f), Icons.Default.Schedule,
                        "Тривалість", "${workout.duration} хв")
                    DetailChip(Modifier.weight(1f), Icons.Default.LocalFireDepartment,
                        "Калорії", "${workout.calories} ккал")
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text("Опис", style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.height(8.dp))
                Text(workout.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        ExpandableSection(workout = workout)

        // Завдання 3, 4 — перехід на екран фото та локації
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = onMediaClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.CameraAlt, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Фото та локація")
        }

        if (related.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            Text("Схожі тренування",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground)
            Spacer(modifier = Modifier.height(8.dp))
            related.forEach { rel ->
                WorkoutListCard(
                    workout = rel,
                    onClick = { onRelatedClick(rel.id) },
                    onFavoriteClick = {}
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

// Завдання 2 — розгортувана секція з анімацією висоти, повороту іконки та кольору фону
@Composable
fun ExpandableSection(workout: WorkoutEntity) {
    var expanded by remember { mutableStateOf(false) }

    // Анімація повороту іконки
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(300),
        label = "arrow_rotation"
    )

    // Анімація кольору фону заголовка
    val headerColor by animateColorAsState(
        targetValue = if (expanded)
            MaterialTheme.colorScheme.primaryContainer
        else
            MaterialTheme.colorScheme.surfaceVariant,
        animationSpec = tween(300),
        label = "header_color"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Column {
            // Заголовок секції — клікабельний
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(headerColor)
                    .clickable { expanded = !expanded }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Info, contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Додаткова інформація",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface)
                }
                // Іконка зі анімованим поворотом
                Icon(
                    Icons.Default.KeyboardArrowDown,
                    contentDescription = if (expanded) "Згорнути" else "Розгорнути",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.rotate(rotation)
                )
            }

            // Завдання 2 — анімована поява/зникнення контенту
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(animationSpec = tween(300)) +
                        fadeIn(animationSpec = tween(300)),
                exit = shrinkVertically(animationSpec = tween(300)) +
                        fadeOut(animationSpec = tween(200))
            ) {
                Column(modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {

                    ExpandableInfoRow(
                        icon = Icons.Default.Speed,
                        label = "Інтенсивність",
                        value = when {
                            workout.calories < 100 -> "Низька"
                            workout.calories < 250 -> "Середня"
                            else -> "Висока"
                        }
                    )
                    ExpandableInfoRow(
                        icon = Icons.Default.Category,
                        label = "Тип навантаження",
                        value = workout.category
                    )
                    ExpandableInfoRow(
                        icon = Icons.Default.LocalFireDepartment,
                        label = "Калорії за хвилину",
                        value = if (workout.duration > 0)
                            "~${workout.calories / workout.duration} ккал/хв"
                        else "—"
                    )
                    ExpandableInfoRow(
                        icon = Icons.Default.Timer,
                        label = "Рекомендована частота",
                        value = when (workout.category) {
                            "Кардіо" -> "3–5 разів на тиждень"
                            "Сила" -> "2–4 рази на тиждень"
                            else -> "Щодня"
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ExpandableInfoRow(icon: ImageVector, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
fun DetailChip(modifier: Modifier, icon: ImageVector, label: String, value: String) {
    Surface(modifier = modifier, shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant) {
        Column(modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(value,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}