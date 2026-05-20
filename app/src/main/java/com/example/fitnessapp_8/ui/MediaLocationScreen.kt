package com.example.fitnessapp_8.ui


import android.Manifest
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fitnessapp_8.data.repository.WorkoutRepository
import com.example.fitnessapp_8.viewmodel.DetailViewModel
import java.io.File

// Завдання 2, 3, 4 — екран камери та геолокації
@Composable
fun MediaLocationScreen(
    workoutId: Int,
    repository: WorkoutRepository,
    cameraVm: DetailViewModel.CameraViewModel = viewModel(factory = DetailViewModel.CameraViewModel.Factory(repository)),
    locationVm: DetailViewModel.LocationViewModel = viewModel()
) {
    val context = LocalContext.current

    val cameraPermState by cameraVm.permissionState.collectAsStateWithLifecycle()
    val cameraState by cameraVm.cameraState.collectAsStateWithLifecycle()
    val locationPermState by locationVm.permissionState.collectAsStateWithLifecycle()
    val locationState by locationVm.locationState.collectAsStateWithLifecycle()

    // Завдання 2 — перевірка дозволів при старті
    LaunchedEffect(Unit) {
        cameraVm.checkPermission(context)
        locationVm.checkPermission(context)
        // Завантажуємо наявне фото якщо є
        val workout = repository.getById(workoutId)
        cameraVm.loadExistingPhoto(workout?.photoPath)
    }

    // Лаунчери дозволів
    val cameraPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { cameraVm.onPermissionResult(it) }

    val locationPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { locationVm.onPermissionResult(it) }

    // Завдання 3 — лаунчер камери (TakePicturePreview повертає Bitmap)
    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            val stream = java.io.ByteArrayOutputStream()
            bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 90, stream)
            cameraVm.savePhoto(context, workoutId, stream.toByteArray())
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Секція камери
        SectionCard(title = "Фото тренування", icon = Icons.Default.CameraAlt) {
            when (cameraPermState) {
                // Завдання 2 — дозвіл надано
                is DetailViewModel.PermissionState.Granted -> {
                    when (val cs = cameraState) {
                        is DetailViewModel.CameraUiState.Idle -> {
                            Button(
                                onClick = { cameraLauncher.launch(null) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.CameraAlt, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Зробити фото")
                            }
                        }
                        is DetailViewModel.CameraUiState.Loading -> {
                            Box(modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                            }
                        }
                        is DetailViewModel.CameraUiState.Success -> {
                            // Завдання 3 — відображення збереженого фото
                            val file = File(cs.photoPath)
                            if (file.exists()) {
                                val bitmap = BitmapFactory.decodeFile(cs.photoPath)
                                bitmap?.let {
                                    Image(
                                        bitmap = it.asImageBitmap(),
                                        contentDescription = "Фото тренування",
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(200.dp),
                                        contentScale = ContentScale.Crop
                                    )
                                    Spacer(Modifier.height(8.dp))
                                }
                            }
                            OutlinedButton(
                                onClick = { cameraLauncher.launch(null) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Перефотографувати")
                            }
                        }
                        is DetailViewModel.CameraUiState.Error -> {
                            Text(cs.message,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall)
                            Button(onClick = { cameraLauncher.launch(null) },
                                modifier = Modifier.fillMaxWidth()) {
                                Text("Спробувати знову")
                            }
                        }
                    }
                }
                // Завдання 2 — дозвіл відхилено
                is DetailViewModel.PermissionState.Denied -> {
                    PermissionDeniedBlock(
                        message = "Доступ до камери потрібен для фотографування тренувань.",
                        onRequestPermission = {
                            cameraPermLauncher.launch(Manifest.permission.CAMERA)
                        },
                        onOpenSettings = {
                            context.startActivity(
                                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                    data = Uri.fromParts("package", context.packageName, null)
                                }
                            )
                        }
                    )
                }
                is DetailViewModel.PermissionState.Unknown -> {
                    Button(
                        onClick = { cameraPermLauncher.launch(Manifest.permission.CAMERA) },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Надати доступ до камери") }
                }
            }
        }

        // Секція геолокації
        SectionCard(title = "Геолокація", icon = Icons.Default.LocationOn) {
            when (locationPermState) {
                // Завдання 2 — дозвіл надано
                is DetailViewModel.PermissionState.Granted -> {
                    when (val ls = locationState) {
                        is DetailViewModel.LocationUiState.Idle -> {
                            Button(
                                onClick = { locationVm.fetchLocation(context) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.MyLocation, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Визначити локацію")
                            }
                        }
                        is DetailViewModel.LocationUiState.Loading -> {
                            Box(modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                                Spacer(Modifier.width(12.dp))
                                Text("Отримуємо координати...",
                                    style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        // Завдання 4 — відображення координат, точності, часу, відстані
                        is DetailViewModel.LocationUiState.Success -> {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                LocationInfoRow("Широта", "%.6f".format(ls.latitude))
                                LocationInfoRow("Довгота", "%.6f".format(ls.longitude))
                                LocationInfoRow("Точність", "%.1f м".format(ls.accuracy))
                                LocationInfoRow("Оновлено", ls.updatedAt)
                                LocationInfoRow(
                                    "До Олімпійського стадіону (Київ)",
                                    "%.2f км".format(ls.distanceToTarget)
                                )
                                Spacer(Modifier.height(4.dp))
                                OutlinedButton(
                                    onClick = { locationVm.fetchLocation(context) },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Оновити")
                                }
                            }
                        }
                        is DetailViewModel.LocationUiState.Error -> {
                            Text(ls.message,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall)
                            Button(
                                onClick = { locationVm.fetchLocation(context) },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("Повторити") }
                        }
                    }
                }
                // Завдання 2 — дозвіл відхилено
                is DetailViewModel.PermissionState.Denied -> {
                    PermissionDeniedBlock(
                        message = "Доступ до геолокації потрібен для визначення місця тренування.",
                        onRequestPermission = {
                            locationPermLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                        },
                        onOpenSettings = {
                            context.startActivity(
                                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                    data = Uri.fromParts("package", context.packageName, null)
                                }
                            )
                        }
                    )
                }
                is DetailViewModel.PermissionState.Unknown -> {
                    Button(
                        onClick = {
                            locationPermLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Надати доступ до геолокації") }
                }
            }
        }
    }
}

// Допоміжні компоненти

@Composable
fun SectionCard(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface)
            }
            HorizontalDivider()
            content()
        }
    }
}

// Завдання 2 — блок відхиленого дозволу з кнопкою "Перейти в налаштування"
@Composable
fun PermissionDeniedBlock(message: String, onRequestPermission: () -> Unit, onOpenSettings: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.Top) {
            Icon(Icons.Default.Warning, contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onRequestPermission, modifier = Modifier.weight(1f)) {
                Text("Запитати знову")
            }
            Button(onClick = onOpenSettings, modifier = Modifier.weight(1f)) {
                Text("Налаштування")
            }
        }
    }
}

@Composable
fun LocationInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface)
    }
}