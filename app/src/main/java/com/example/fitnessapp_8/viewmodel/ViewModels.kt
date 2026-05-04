package com.example.fitnessapp_8.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.fitnessapp_8.data.local.WorkoutEntity
import com.example.fitnessapp_8.data.preferences.UserPreferences
import com.example.fitnessapp_8.data.repository.WorkoutRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

// Завдання 1 + 5 — SettingsViewModel читає/пише DataStore через StateFlow
class SettingsViewModel(
    private val prefs: UserPreferences
) : ViewModel() {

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

// Завдання 2 + 5 — ListViewModel читає з Room через Flow, застосовує сортування з DataStore
@OptIn(ExperimentalCoroutinesApi::class)
class ListViewModel(
    private val repository: WorkoutRepository,
    private val prefs: UserPreferences
) : ViewModel() {

    val sortOptions = listOf("За замовчуванням", "За назвою", "За калоріями")
    val categories = listOf("Всі", "Сила", "Кардіо", "Розтяжка")

    // Завдання 5 — sortMode читається з DataStore
    val sortMode: StateFlow<String> = prefs.sortModeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "За замовчуванням")

    val showFavoritesOnly = MutableStateFlow(false)

    // Завдання 5 — список автоматично оновлюється при зміні sortMode у DataStore
    val workouts: StateFlow<List<WorkoutEntity>> = sortMode.flatMapLatest { mode ->
        when (mode) {
            "За назвою"    -> repository.getAllByName()
            "За калоріями" -> repository.getAllByCalories()
            else           -> repository.getAllByDefault()
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Завдання 3 — відфільтрований список (обрані або всі)
    val displayedWorkouts: StateFlow<List<WorkoutEntity>> = combine(
        workouts, showFavoritesOnly
    ) { list, favOnly ->
        if (favOnly) list.filter { it.isFavorite } else list
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setSortMode(mode: String) = viewModelScope.launch { prefs.saveSortMode(mode) }

    fun toggleShowFavorites() { showFavoritesOnly.value = !showFavoritesOnly.value }

    // Завдання 3 — перемикання isFavorite зберігається у базі
    fun toggleFavorite(workout: WorkoutEntity) = viewModelScope.launch {
        repository.toggleFavorite(workout.id, !workout.isFavorite)
    }

    fun deleteWorkout(workout: WorkoutEntity) = viewModelScope.launch {
        repository.delete(workout)
    }

    class Factory(
        private val repository: WorkoutRepository,
        private val prefs: UserPreferences
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            ListViewModel(repository, prefs) as T
    }
}

// DetailViewModel — sealed interface стан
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

    init {
        viewModelScope.launch {
            val workout = repository.getById(workoutId)
            // Отримуємо всі вправи для знаходження пов'язаних
            repository.getAllByDefault().first().let { all ->
                _uiState.value = if (workout != null)
                    DetailUiState.Success(workout, repository.getRelated(workout.category, workoutId, all))
                else
                    DetailUiState.Error("Тренування не знайдено")
            }
        }
    }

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