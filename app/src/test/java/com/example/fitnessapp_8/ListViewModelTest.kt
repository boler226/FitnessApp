package com.example.fitnessapp_8

import com.example.fitnessapp_8.data.local.WorkoutEntity
import com.example.fitnessapp_8.data.preferences.UserPreferences
import com.example.fitnessapp_8.data.repository.WorkoutRepository
import com.example.fitnessapp_8.viewmodel.ListViewModel
import com.example.fitnessapp_8.viewmodel.NetworkState
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ListViewModelTest {

    // Тестовий диспетчер замість Main
    private val testDispatcher = StandardTestDispatcher()

    private lateinit var repository: WorkoutRepository
    private lateinit var prefs: UserPreferences
    private lateinit var vm: ListViewModel

    // Тестові дані
    private val workout1 = WorkoutEntity(
        id = 1, name = "Біг", category = "Кардіо",
        duration = 30, calories = 300, description = "Опис",
        apiId = "api_1"
    )
    private val workout2 = WorkoutEntity(
        id = 2, name = "Планка", category = "Сила",
        duration = 10, calories = 80, description = "Опис",
        isFavorite = true, apiId = "api_2"
    )
    private val workoutList = listOf(workout1, workout2)

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = mockk(relaxed = true)
        prefs = mockk(relaxed = true)

        // За замовчуванням кеш порожній
        every { repository.getCachedWorkouts() } returns flowOf(emptyList())
        every { prefs.sortModeFlow } returns flowOf("За замовчуванням")
        every { prefs.userNameFlow } returns flowOf("Тест")
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // Тест 1: позитивний сценарій
    // Given: API повертає список тренувань
    // When: викликається loadWorkouts()
    // Assert: стан Success, список відображається коректно
    @Test
    fun `loadWorkouts success - displays fetched workouts`() = runTest {
        // Arrange
        coEvery { repository.fetchAllAndCache() } returns workoutList
        every { repository.getCachedWorkouts() } returns flowOf(workoutList)

        vm = ListViewModel(repository, prefs)
        advanceUntilIdle()

        // Assert
        assertEquals(NetworkState.Success, vm.networkState.value)
        assertEquals(2, vm.displayedWorkouts.value.size)
        assertEquals("Біг", vm.displayedWorkouts.value[0].name)
    }

    // Тест 2: негативний сценарій — помилка мережі з порожнім кешем
    // Given: API кидає виняток, кеш порожній
    // When: викликається loadWorkouts()
    // Assert: стан Error з повідомленням
    @Test
    fun `loadWorkouts network error with empty cache - shows error state`() = runTest {
        // Arrange
        coEvery { repository.fetchAllAndCache() } throws Exception("Немає з'єднання")
        every { repository.getCachedWorkouts() } returns flowOf(emptyList())

        vm = ListViewModel(repository, prefs)
        advanceUntilIdle()

        // Assert
        assertTrue(vm.networkState.value is NetworkState.Error)
        val error = vm.networkState.value as NetworkState.Error
        assertTrue(error.message.contains("Немає з'єднання"))
        assertEquals(0, vm.displayedWorkouts.value.size)
    }

    // Тест 3: негативний сценарій — помилка мережі з наявним кешем
    // Given: API кидає виняток, але кеш містить дані
    // When: викликається loadWorkouts()
    // Assert: стан Offline, кешовані дані відображаються
    @Test
    fun `loadWorkouts network error with cached data - shows offline state`() = runTest {
        // Arrange
        coEvery { repository.fetchAllAndCache() } throws Exception("Timeout")
        every { repository.getCachedWorkouts() } returns flowOf(workoutList)

        vm = ListViewModel(repository, prefs)
        advanceUntilIdle()

        // Assert
        assertEquals(NetworkState.Offline, vm.networkState.value)
        assertEquals(2, vm.displayedWorkouts.value.size)
    }

    // Тест 4: фільтр "лише обрані"
    // Given: список містить 2 тренування, одне обране
    // When: toggleShowFavorites()
    // Assert: відображається лише обране тренування
    @Test
    fun `toggleShowFavorites - filters only favorite workouts`() = runTest {
        // Arrange
        coEvery { repository.fetchAllAndCache() } returns workoutList
        every { repository.getCachedWorkouts() } returns flowOf(workoutList)

        vm = ListViewModel(repository, prefs)
        advanceUntilIdle()

        // Act
        vm.toggleShowFavorites()
        advanceUntilIdle()

        // Assert
        assertEquals(1, vm.displayedWorkouts.value.size)
        assertEquals("Планка", vm.displayedWorkouts.value[0].name)
        assertTrue(vm.displayedWorkouts.value[0].isFavorite)
    }

    // Тест 5: edge case — повторний виклик toggleShowFavorites
    // Given: фільтр обраних увімкнений
    // When: toggleShowFavorites() викликається двічі
    // Assert: повертається повний список
    @Test
    fun `toggleShowFavorites twice - returns full list`() = runTest {
        // Arrange
        coEvery { repository.fetchAllAndCache() } returns workoutList
        every { repository.getCachedWorkouts() } returns flowOf(workoutList)

        vm = ListViewModel(repository, prefs)
        advanceUntilIdle()

        // Act
        vm.toggleShowFavorites()
        advanceUntilIdle()
        vm.toggleShowFavorites()
        advanceUntilIdle()

        // Assert
        assertEquals(2, vm.displayedWorkouts.value.size)
        assertFalse(vm.showFavoritesOnly.value)
    }

    // Тест 6: видалення тренування
    // Given: тренування з apiId існує
    // When: deleteWorkout()
    // Assert: repository.deleteWorkout викликається з правильним apiId
    @Test
    fun `deleteWorkout - calls repository with correct apiId`() = runTest {
        // Arrange
        coEvery { repository.fetchAllAndCache() } returns workoutList
        every { repository.getCachedWorkouts() } returns flowOf(workoutList)
        coEvery { repository.deleteWorkout(any()) } returns Unit

        vm = ListViewModel(repository, prefs)
        advanceUntilIdle()

        // Act
        vm.deleteWorkout(workout1)
        advanceUntilIdle()

        // Assert
        coVerify { repository.deleteWorkout("api_1") }
    }

    // Тест 7: edge case — видалення тренування без apiId
    // Given: тренування без apiId (локальний запис)
    // When: deleteWorkout()
    // Assert: repository.deleteWorkout НЕ викликається
    @Test
    fun `deleteWorkout without apiId - does not call repository`() = runTest {
        // Arrange
        val localWorkout = WorkoutEntity(
            id = 3, name = "Локальне", category = "Сила",
            duration = 15, calories = 100, description = "",
            apiId = null
        )
        coEvery { repository.fetchAllAndCache() } returns listOf(localWorkout)
        every { repository.getCachedWorkouts() } returns flowOf(listOf(localWorkout))

        vm = ListViewModel(repository, prefs)
        advanceUntilIdle()

        // Act
        vm.deleteWorkout(localWorkout)
        advanceUntilIdle()

        // Assert
        coVerify(exactly = 0) { repository.deleteWorkout(any()) }
    }

    // ── Тест 8: snackbar при помилці видалення ────────────────────────────────
    // Given: API повертає помилку при видаленні
    // When: deleteWorkout()
    // Assert: snackbarMessage містить повідомлення про помилку
    @Test
    fun `deleteWorkout API error - shows snackbar message`() = runTest {
        // Arrange
        coEvery { repository.fetchAllAndCache() } returns workoutList
        every { repository.getCachedWorkouts() } returns flowOf(workoutList)
        coEvery { repository.deleteWorkout(any()) } throws Exception("Server error")

        vm = ListViewModel(repository, prefs)
        advanceUntilIdle()

        // Act
        vm.deleteWorkout(workout1)
        advanceUntilIdle()

        // Assert
        assertNotNull(vm.snackbarMessage.value)
        assertTrue(vm.snackbarMessage.value!!.contains("Помилка видалення"))

        // clearSnackbar очищає повідомлення
        vm.clearSnackbar()
        assertNull(vm.snackbarMessage.value)
    }
}