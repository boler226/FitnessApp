package com.example.fitnessapp_8.ui

import androidx.compose.foundation.background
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
    showBackButton: Boolean = true,   // новий параметр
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
            // кнопка "Назад" лише на телефоні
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
                    Column(horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Default.Warning, contentDescription = null,
                            tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(48.dp))
                        Text(state.message, style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center)
                        // Завдання 5 — кнопка "Повторити"
                        Button(onClick = { vm.retry() }) {
                            Text("Повторити")
                        }
                    }
                }
            }
            is DetailUiState.Success -> {
                DetailContent(
                    workout = state.workout,
                    related = state.related,
                    onFavoriteClick = { vm.toggleFavorite(state.workout) },
                    onRelatedClick = { navController.navigate(Routes.detail(it)) }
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
    onRelatedClick: (Int) -> Unit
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
                modifier = Modifier.size(100.dp).clip(CircleShape)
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
                    Text(workout.name, style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f))

                    // Завдання 3 — кнопка обраного зберігається у Room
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
                Surface(shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer) {
                    Text(workout.category,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer)
                }

                Spacer(modifier = Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    DetailChip(Modifier.weight(1f), Icons.Default.Schedule,
                        "Тривалість", "${workout.duration} хв")
                    DetailChip(Modifier.weight(1f), Icons.Default.LocalFireDepartment,
                        "Калорії", "${workout.calories} ккал")
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text("Опис", style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.height(8.dp))
                Text(workout.description, style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        if (related.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            Text("Схожі тренування", style = MaterialTheme.typography.titleMedium,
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

@Composable
fun DetailChip(modifier: Modifier, icon: ImageVector, label: String, value: String) {
    Surface(modifier = modifier, shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant) {
        Column(modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(label, style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}