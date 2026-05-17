package com.example.fitnessapp_8.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.fitnessapp_8.data.local.WorkoutEntity
import com.example.fitnessapp_8.data.preferences.UserPreferences
import com.example.fitnessapp_8.data.remote.WorkoutDto
import com.example.fitnessapp_8.data.repository.WorkoutRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class SettingsViewModel(private val prefs: UserPreferences) : ViewModel() {

    val userName: StateFlow<String> = prefs.userNameFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    val sortMode: StateFlow<String> = prefs.sortModeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "За замовчуванням")

    val showCalories: StateFlow<Boolean> = prefs.showCaloriesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val defaultCategory: StateFlow<String> = prefs.defaultCategoryFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Всі")

    val isOnboardingRequired: StateFlow<Boolean> = prefs.userNameFlow
        .map { it.isBlank() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    fun saveUserName(name: String) = viewModelScope.launch { prefs.saveUserName(name) }
    fun saveSortMode(mode: String) = viewModelScope.launch { prefs.saveSortMode(mode) }
    fun saveShowCalories(show: Boolean) = viewModelScope.launch { prefs.saveShowCalories(show) }
    fun saveDefaultCategory(cat: String) = viewModelScope.launch { prefs.saveDefaultCategory(cat) }

    class Factory(private val prefs: UserPreferences) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = SettingsViewModel(prefs) as T
    }
}

// Стани мережі
sealed interface NetworkState {
    data object Loading : NetworkState
    data object Success : NetworkState
    data object Offline : NetworkState // показуємо кеш
    data class Error(val message: String) : NetworkState
}

class ListViewModel(
    private val repository: WorkoutRepository,
    private val prefs: UserPreferences
) : ViewModel() {

    val sortOptions = listOf("За замовчуванням", "За назвою", "За калоріями")

    // Завдання 5 — стан мережі
    private val _networkState = MutableStateFlow<NetworkState>(NetworkState.Loading)
    val networkState: StateFlow<NetworkState> = _networkState.asStateFlow()

    // Завдання 5 — Snackbar для помилок CRUD
    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    val showFavoritesOnly = MutableStateFlow(false)

    // Локальний кеш як Flow — показується завжди (офлайн / завантаження)
    val cachedWorkouts: StateFlow<List<WorkoutEntity>> = repository.getCachedWorkouts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Свіжий список після fetchAll
    private val _workouts = MutableStateFlow<List<WorkoutEntity>>(emptyList())

    val displayedWorkouts: StateFlow<List<WorkoutEntity>> = combine(
        _workouts, showFavoritesOnly
    ) { list, favOnly ->
        if (favOnly) list.filter { it.isFavorite } else list
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init { loadWorkouts() }

    // Завдання 3 + 5 — завантаження з мережі, fallback на кеш
    fun loadWorkouts() {
        viewModelScope.launch {
            _networkState.value = NetworkState.Loading
            try {
                val fresh = repository.fetchAllAndCache()
                _workouts.value = fresh
                _networkState.value = NetworkState.Success
            } catch (e: Exception) {
                // Офлайн — беремо кеш
                val cached = cachedWorkouts.value
                _workouts.value = cached
                _networkState.value = if (cached.isNotEmpty())
                    NetworkState.Offline
                else
                    NetworkState.Error(e.message ?: "Помилка мережі")
            }
        }
    }

    fun toggleShowFavorites() { showFavoritesOnly.value = !showFavoritesOnly.value }

    fun toggleFavorite(workout: WorkoutEntity) = viewModelScope.launch {
        repository.toggleFavorite(workout.id, !workout.isFavorite)
        loadWorkouts()
    }

    // Завдання 4 — DELETE через API
    fun deleteWorkout(workout: WorkoutEntity) = viewModelScope.launch {
        val apiId = workout.apiId ?: return@launch
        try {
            repository.deleteWorkout(apiId)
            loadWorkouts()
        } catch (e: Exception) {
            _snackbarMessage.value = "Помилка видалення: ${e.message}"
        }
    }

    fun clearSnackbar() { _snackbarMessage.value = null }

    class Factory(
        private val repository: WorkoutRepository,
        private val prefs: UserPreferences
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            ListViewModel(repository, prefs) as T
    }
}

data class WorkoutFormState(
    val name: String        = "",
    val category: String    = "",
    val duration: String    = "",
    val calories: String    = "",
    val description: String = "",
    val videoUrl: String    = "",
    val intensity: Float    = 1f,
    val isOutdoor: Boolean  = false,

    // Помилки (null = немає помилки)
    val nameError: String?        = null,
    val categoryError: String?    = null,
    val durationError: String?    = null,
    val caloriesError: String?    = null,
    val videoUrlError: String?    = null,

    // Чи торкались поля (щоб не показувати помилки одразу)
    val nameTouched: Boolean     = false,
    val categoryTouched: Boolean = false,
    val durationTouched: Boolean = false,
    val caloriesTouched: Boolean = false,
    val videoUrlTouched: Boolean = false,
) {
    val isValid: Boolean get() =
        nameError == null && categoryError == null &&
                durationError == null && caloriesError == null &&
                videoUrlError == null &&
                name.isNotBlank() && category.isNotBlank() &&
                duration.isNotBlank() && calories.isNotBlank()
}

sealed interface AddWorkoutState {
    data object Idle : AddWorkoutState
    data object Loading : AddWorkoutState
    data object Success : AddWorkoutState
    data class  Error(val message: String) : AddWorkoutState
}

class AddWorkoutViewModel(private val repository: WorkoutRepository) : ViewModel() {

    private val _state = MutableStateFlow<AddWorkoutState>(AddWorkoutState.Idle)
    val state: StateFlow<AddWorkoutState> = _state.asStateFlow()

    private val _form = MutableStateFlow(WorkoutFormState())
    val form: StateFlow<WorkoutFormState> = _form.asStateFlow()

    // Оновлення полів

    fun onNameChange(v: String) {
        _form.value = _form.value.copy(name = v, nameTouched = true,
            nameError = validateName(v))
    }

    fun onCategoryChange(v: String) {
        _form.value = _form.value.copy(category = v, categoryTouched = true,
            categoryError = validateCategory(v))
    }

    fun onDurationChange(v: String) {
        _form.value = _form.value.copy(duration = v, durationTouched = true,
            durationError = validateDuration(v))
    }

    fun onCaloriesChange(v: String) {
        _form.value = _form.value.copy(calories = v, caloriesTouched = true,
            caloriesError = validateCalories(v))
    }

    fun onDescriptionChange(v: String) {
        _form.value = _form.value.copy(description = v)
    }

    fun onVideoUrlChange(v: String) {
        _form.value = _form.value.copy(videoUrl = v, videoUrlTouched = true,
            videoUrlError = validateUrl(v))
    }

    fun onIntensityChange(v: Float) {
        _form.value = _form.value.copy(intensity = v)
    }

    fun onOutdoorChange(v: Boolean) {
        _form.value = _form.value.copy(isOutdoor = v)
    }

    // Завдання 3 — валідація при втраті фокусу
    fun onNameFocusLost() { _form.value = _form.value.copy(nameTouched = true,
        nameError = validateName(_form.value.name)) }
    fun onCategoryFocusLost() { _form.value = _form.value.copy(categoryTouched = true,
        categoryError = validateCategory(_form.value.category)) }
    fun onDurationFocusLost() { _form.value = _form.value.copy(durationTouched = true,
        durationError = validateDuration(_form.value.duration)) }
    fun onCaloriesFocusLost() { _form.value = _form.value.copy(caloriesTouched = true,
        caloriesError = validateCalories(_form.value.calories)) }
    fun onVideoUrlFocusLost() { _form.value = _form.value.copy(videoUrlTouched = true,
        videoUrlError = validateUrl(_form.value.videoUrl)) }

    // Правила валідації

    private fun validateName(v: String): String? = when {
        v.isBlank()    -> "Назва не може бути порожньою"
        v.length < 3   -> "Мінімум 3 символи"
        else           -> null
    }

    private fun validateCategory(v: String): String? =
        if (v.isBlank()) "Оберіть категорію" else null

    private fun validateDuration(v: String): String? {
        val n = v.toIntOrNull() ?: return "Введіть число"
        return if (n < 1 || n > 300) "Від 1 до 300 хвилин" else null
    }

    private fun validateCalories(v: String): String? {
        val n = v.toIntOrNull() ?: return "Введіть число"
        return if (n < 1 || n > 5000) "Від 1 до 5000 ккал" else null
    }

    // Завдання 3 — валідація URL за regex
    private fun validateUrl(v: String): String? {
        if (v.isBlank()) return null
        val pattern = Regex("^(https?://).+")
        return if (!pattern.matches(v)) "Некоректний URL (має починатись з http:// або https://)" else null
    }

    // Завдання 4 — валідація всього перед сабмітом
    fun submit() {
        val f = _form.value
        // Примусово торкаємось всіх полів
        _form.value = f.copy(
            nameTouched     = true, nameError     = validateName(f.name),
            categoryTouched = true, categoryError = validateCategory(f.category),
            durationTouched = true, durationError = validateDuration(f.duration),
            caloriesTouched = true, caloriesError = validateCalories(f.calories),
            videoUrlTouched = true, videoUrlError = validateUrl(f.videoUrl),
        )
        if (!_form.value.isValid) return

        viewModelScope.launch {
            _state.value = AddWorkoutState.Loading
            try {
                val intensityLabel = when {
                    f.intensity <= 1f -> "Легка"
                    f.intensity <= 2f -> "Середня"
                    else -> "Висока"
                }
                val desc = buildString {
                    if (f.description.isNotBlank()) append(f.description)
                    append(" | Інтенсивність: $intensityLabel")
                    if (f.isOutdoor) append(" | На вулиці")
                    if (f.videoUrl.isNotBlank()) append(" | Відео: ${f.videoUrl}")
                }
                repository.createWorkout(
                    WorkoutDto(
                        name        = f.name,
                        category    = f.category,
                        duration    = f.duration.toInt(),
                        calories    = f.calories.toInt(),
                        description = desc.trim()
                    )
                )
                _state.value = AddWorkoutState.Success
            } catch (e: Exception) {
                _state.value = AddWorkoutState.Error(e.message ?: "Помилка збереження")
            }
        }
    }

    class Factory(private val repository: WorkoutRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            AddWorkoutViewModel(repository) as T
    }
}

sealed interface DetailUiState {
    data object Loading : DetailUiState
    data class Success(val workout: WorkoutEntity, val related: List<WorkoutEntity>) : DetailUiState
    data class Error(val message: String) : DetailUiState
}

class DetailViewModel(
    private val workoutId: Int,
    private val repository: WorkoutRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<DetailUiState>(DetailUiState.Loading)
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    init { load() }

    // Завдання 3 — GET by id з мережі (apiId), fallback на Room
    private fun load() {
        viewModelScope.launch {
            _uiState.value = DetailUiState.Loading
            try {
                val local = repository.getById(workoutId)
                if (local?.apiId != null) {
                    // Намагаємося отримати свіжі дані з мережі
                    val dto = repository.fetchById(local.apiId)
                    val fresh = local.copy(
                        name = dto.name,
                        category = dto.category,
                        duration = dto.duration,
                        calories = dto.calories,
                        description = dto.description ?: local.description
                    )
                    val all = repository.getCachedWorkouts().first()
                    _uiState.value = DetailUiState.Success(
                        fresh,
                        repository.getRelated(fresh.category, workoutId, all)
                    )
                } else if (local != null) {
                    val all = repository.getCachedWorkouts().first()
                    _uiState.value = DetailUiState.Success(
                        local,
                        repository.getRelated(local.category, workoutId, all)
                    )
                } else {
                    _uiState.value = DetailUiState.Error("Тренування не знайдено")
                }
            } catch (e: Exception) {
                // Мережева помилка — показуємо кешовані дані
                val local = repository.getById(workoutId)
                if (local != null) {
                    val all = repository.getCachedWorkouts().first()
                    _uiState.value = DetailUiState.Success(
                        local,
                        repository.getRelated(local.category, workoutId, all)
                    )
                } else {
                    _uiState.value = DetailUiState.Error("Немає з'єднання та кешу")
                }
            }
        }
    }

    fun retry() { load() }

    fun toggleFavorite(workout: WorkoutEntity) = viewModelScope.launch {
        repository.toggleFavorite(workout.id, !workout.isFavorite)
    }

    class Factory(
        private val workoutId: Int,
        private val repository: WorkoutRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            DetailViewModel(workoutId, repository) as T
    }
}