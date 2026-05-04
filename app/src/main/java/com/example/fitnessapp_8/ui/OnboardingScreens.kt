package com.example.fitnessapp_8.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.fitnessapp_8.Routes
import com.example.fitnessapp_8.viewmodel.SettingsViewModel

@Composable
fun OnboardingScreen(navController: NavController, settingsVm: SettingsViewModel) {
    val savedState = navController.currentBackStackEntry?.savedStateHandle
    val nameFromBack by savedState?.getStateFlow("userName", "")
        ?.collectAsState() ?: remember { mutableStateOf("") }
    val savedName by settingsVm.userName.collectAsStateWithLifecycle()
    val displayName = if (nameFromBack.isNotBlank()) nameFromBack else savedName

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(120.dp)
                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text("💪", style = MaterialTheme.typography.displayMedium)
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text("FitnessApp", style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground)
        Text("Твій персональний тренер", style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)

        Spacer(modifier = Modifier.height(48.dp))

        OutlinedButton(
            onClick = { navController.navigate(Routes.ENTER_NAME) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.Person, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                if (displayName.isBlank()) "Ввести ім'я" else "Змінити ім'я ($displayName)",
                style = MaterialTheme.typography.labelLarge
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                // Завдання 1 — зберігаємо ім'я у DataStore
                if (nameFromBack.isNotBlank()) settingsVm.saveUserName(nameFromBack)
                navController.navigate(Routes.MAIN) {
                    popUpTo(Routes.ONBOARDING) { inclusive = true }
                }
            },
            enabled = displayName.isNotBlank(),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                if (displayName.isBlank()) "Розпочати" else "Привіт, $displayName! Розпочати",
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
fun EnterNameScreen(navController: NavController, settingsVm: SettingsViewModel) {
    var inputText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Як тебе звати?", style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground)

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = inputText,
            onValueChange = { inputText = it },
            label = { Text("Ім'я") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                // Передаємо назад через savedStateHandle
                navController.previousBackStackEntry
                    ?.savedStateHandle
                    ?.set("userName", inputText.trim())
                navController.popBackStack()
            },
            enabled = inputText.isNotBlank(),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Зберегти", style = MaterialTheme.typography.labelLarge)
        }
    }
}