package com.example.fitnessapp_8.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fitnessapp_8.viewmodel.SettingsViewModel

// Завдання 1 — екран налаштувань, всі параметри зберігаються у DataStore
@Composable
fun SettingsTab(settingsVm: SettingsViewModel) {
    val userName by settingsVm.userName.collectAsStateWithLifecycle()
    val sortMode by settingsVm.sortMode.collectAsStateWithLifecycle()
    val showCalories by settingsVm.showCalories.collectAsStateWithLifecycle()

    val sortOptions = listOf("За замовчуванням", "За назвою", "За калоріями")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TabHeader("Профіль та налаштування")

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Аватар
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text("💪", style = MaterialTheme.typography.headlineLarge)
                }
            }

            // Ім'я — зберігається у DataStore
            SettingsCard(title = "Ім'я користувача") {
                var editName by remember(userName) { mutableStateOf(userName) }
                OutlinedTextField(
                    value = editName,
                    onValueChange = { editName = it },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true,
                    label = { Text("Ім'я") }
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = { settingsVm.saveUserName(editName) },
                    enabled = editName.isNotBlank() && editName != userName,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Зберегти ім'я", style = MaterialTheme.typography.labelLarge)
                }
                if (userName.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Привіт, $userName! 👋",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary)
                }
            }

            // Сортування за замовчуванням — Завдання 5
            SettingsCard(title = "Сортування списку за замовчуванням") {
                sortOptions.forEach { option ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        RadioButton(
                            selected = sortMode == option,
                            onClick = { settingsVm.saveSortMode(option) }
                        )
                        Text(option, style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }

            // Показувати калорії — Завдання 1 (додатковий параметр)
            SettingsCard(title = "Відображення") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Показувати калорії",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface)
                    Switch(
                        checked = showCalories,
                        onCheckedChange = { settingsVm.saveShowCalories(it) }
                    )
                }
            }

            // Інформація про додаток
            SettingsCard(title = "Про додаток") {
                listOf("Назва" to "FitnessApp", "Версія" to "1.0.0", "Розробник" to "Олег Петренко")
                    .forEach { (label, value) ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(label, style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(value, style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
            }
        }
    }
}

@Composable
fun SettingsCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface)
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}