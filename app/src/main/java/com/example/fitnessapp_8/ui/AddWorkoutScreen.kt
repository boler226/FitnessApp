package com.example.fitnessapp_8.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.fitnessapp_8.data.repository.WorkoutRepository
import com.example.fitnessapp_8.viewmodel.AddWorkoutState
import com.example.fitnessapp_8.viewmodel.AddWorkoutViewModel

// Завдання 2, 3, 4, 5 — складна форма з валідацією та адаптивністю
@Composable
fun AddWorkoutScreen(
    navController: NavController,
    repository: WorkoutRepository,
    windowSizeClass: WindowWidthSizeClass,
    vm: AddWorkoutViewModel = viewModel(factory = AddWorkoutViewModel.Factory(repository))
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val form  by vm.form.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current

    LaunchedEffect(state) {
        if (state is AddWorkoutState.Success) navController.popBackStack()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            // Завдання 4 — приховати клавіатуру при тапі поза полями
            .pointerInput(Unit) { detectTapGestures { focusManager.clearFocus() } }
    ) {
        // Топ-бар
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
            Text("Нове тренування",
                modifier = Modifier.align(Alignment.Center),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onPrimary)
        }

        // Завдання 5 — адаптивна ширина форми
        val formModifier = if (windowSizeClass == WindowWidthSizeClass.Expanded) {
            Modifier
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
        } else {
            Modifier.fillMaxWidth()
        }

        Column(
            modifier = formModifier
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // ── Секція 1: Основна інформація ─────────────────────────
            FormSectionHeader("Основна інформація")

            // Завдання 2, 3, 4 — Назва
            ValidatedTextField(
                value = form.name,
                onValueChange = vm::onNameChange,
                onFocusLost = vm::onNameFocusLost,
                label = "Назва тренування",
                error = form.nameError.takeIf { form.nameTouched },
                imeAction = ImeAction.Next,
                onImeAction = { focusManager.moveFocus(FocusDirection.Down) }
            )

            // Завдання 2 — Dropdown категорія
            CategoryDropdown(
                selected = form.category,
                onSelect = vm::onCategoryChange,
                onFocusLost = vm::onCategoryFocusLost,
                error = form.categoryError.takeIf { form.categoryTouched }
            )

            // Завдання 2, 3, 4 — Тривалість (числове)
            ValidatedTextField(
                value = form.duration,
                onValueChange = vm::onDurationChange,
                onFocusLost = vm::onDurationFocusLost,
                label = "Тривалість (хв)",
                error = form.durationError.takeIf { form.durationTouched },
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Next,
                onImeAction = { focusManager.moveFocus(FocusDirection.Down) }
            )

            // Завдання 2, 3, 4 — Калорії (числове)
            ValidatedTextField(
                value = form.calories,
                onValueChange = vm::onCaloriesChange,
                onFocusLost = vm::onCaloriesFocusLost,
                label = "Калорії (ккал)",
                error = form.caloriesError.takeIf { form.caloriesTouched },
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Next,
                onImeAction = { focusManager.moveFocus(FocusDirection.Down) }
            )

            // Додаткові параметри
            Spacer(Modifier.height(8.dp))
            FormSectionHeader("Додаткові параметри")

            // Завдання 2 — Опис (останнє текстове поле → Done)
            ValidatedTextField(
                value = form.description,
                onValueChange = vm::onDescriptionChange,
                onFocusLost = {},
                label = "Опис",
                error = null,
                minLines = 3,
                imeAction = ImeAction.Next,
                onImeAction = { focusManager.moveFocus(FocusDirection.Down) }
            )

            // Завдання 2, 3 — URL відео (regex валідація)
            ValidatedTextField(
                value = form.videoUrl,
                onValueChange = vm::onVideoUrlChange,
                onFocusLost = vm::onVideoUrlFocusLost,
                label = "Посилання на відео (необов'язково)",
                error = form.videoUrlError.takeIf { form.videoUrlTouched },
                keyboardType = KeyboardType.Uri,
                // Завдання 4 — останнє поле → Done + сховати клавіатуру
                imeAction = ImeAction.Done,
                onImeAction = { focusManager.clearFocus() }
            )

            // Завдання 2 — Повзунок інтенсивності
            Column {
                val label = when {
                    form.intensity <= 1f -> "Легка"
                    form.intensity <= 2f -> "Середня"
                    else -> "Висока"
                }
                Text("Інтенсивність: $label",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Slider(
                    value = form.intensity,
                    onValueChange = vm::onIntensityChange,
                    valueRange = 1f..3f,
                    steps = 1,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Завдання 2 — Перемикач "На вулиці"
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Тренування на вулиці",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface)
                Switch(checked = form.isOutdoor, onCheckedChange = vm::onOutdoorChange)
            }

            Spacer(Modifier.height(8.dp))

            // Помилка POST-запиту
            if (state is AddWorkoutState.Error) {
                Text((state as AddWorkoutState.Error).message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall)
            }

            // Завдання 3 — кнопка заблокована до проходження валідації
            Button(
                onClick  = { vm.submit() },
                modifier = Modifier.fillMaxWidth(),
                enabled  = form.isValid && state !is AddWorkoutState.Loading
            ) {
                if (state is AddWorkoutState.Loading) {
                    CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary)
                    Spacer(Modifier.width(8.dp))
                }
                Text("Зберегти")
            }
        }
    }
}

// Допоміжні компоненти

@Composable
fun FormSectionHeader(title: String) {
    Text(title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 4.dp, bottom = 2.dp))
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    Spacer(Modifier.height(4.dp))
}

// Завдання 3, 4 — текстове поле з валідацією та керуванням фокусом
@Composable
fun ValidatedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    onFocusLost: () -> Unit,
    label: String,
    error: String?,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    onImeAction: () -> Unit = {},
    minLines: Int = 1
) {
    Column(modifier = modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            isError = error != null,
            singleLine = minLines == 1,
            minLines = minLines,
            modifier = Modifier
                .fillMaxWidth()
                // Завдання 3 — валідація при втраті фокусу
                .onFocusChanged { if (!it.isFocused) onFocusLost() },
            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType,
                imeAction = imeAction
            ),
            keyboardActions = KeyboardActions(
                onNext = { onImeAction() },
                onDone = { onImeAction() }
            )
        )
        if (error != null) {
            Text(error,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(start = 4.dp, top = 2.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryDropdown(
    selected: String,
    onSelect: (String) -> Unit,
    onFocusLost: () -> Unit,
    error: String?
) {
    val categories = listOf("Сила", "Кардіо", "Розтяжка")
    var expanded by remember { mutableStateOf(false) }

    Column {
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            OutlinedTextField(
                value = selected,
                onValueChange = {},
                readOnly = true,
                label = { Text("Категорія") },
                isError = error != null,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    .onFocusChanged { if (!it.isFocused) onFocusLost() }
            )
            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                categories.forEach { cat ->
                    DropdownMenuItem(
                        text = { Text(cat) },
                        onClick = { onSelect(cat); expanded = false }
                    )
                }
            }
        }
        if (error != null) {
            Text(error,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(start = 4.dp, top = 2.dp))
        }
    }
}