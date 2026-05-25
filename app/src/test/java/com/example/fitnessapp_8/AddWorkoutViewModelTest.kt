package com.example.fitnessapp_8

import com.example.fitnessapp_8.data.remote.WorkoutDto
import com.example.fitnessapp_8.data.repository.WorkoutRepository
import com.example.fitnessapp_8.viewmodel.AddWorkoutState
import com.example.fitnessapp_8.viewmodel.AddWorkoutViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AddWorkoutViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: WorkoutRepository
    private lateinit var vm: AddWorkoutViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = mockk(relaxed = true)
        vm = AddWorkoutViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // Тест 1: початковий стан форми
    // Given: щойно створений ViewModel
    // When: читаємо стан форми
    // Assert: всі поля порожні, помилок немає, кнопка заблокована
    @Test
    fun `initial form state - all fields empty and invalid`() {
        // Assert
        val form = vm.form.value
        assertTrue(form.name.isBlank())
        assertTrue(form.category.isBlank())
        assertFalse(form.isValid)
        assertNull(form.nameError)   // помилки не показуються до торкання
    }

    // Тест 2: валідація назви
    // Given: порожня назва
    // When: onNameChange("")
    // Assert: nameError відображається після торкання
    @Test
    fun `onNameChange empty - sets name error`() {
        // Act
        vm.onNameChange("")

        // Assert
        assertNotNull(vm.form.value.nameError)
        assertEquals("Назва не може бути порожньою", vm.form.value.nameError)
    }

    // Тест 3: валідація мінімальної довжини назви
    @Test
    fun `onNameChange too short - sets min length error`() {
        // Act
        vm.onNameChange("AB")

        // Assert
        assertEquals("Мінімум 3 символи", vm.form.value.nameError)
    }

    // Тест 4: валідна назва
    @Test
    fun `onNameChange valid - clears error`() {
        // Act
        vm.onNameChange("Біг")

        // Assert
        assertNull(vm.form.value.nameError)
        assertEquals("Біг", vm.form.value.name)
    }

    // Тест 5: валідація тривалості
    @Test
    fun `onDurationChange out of range - sets range error`() {
        // Act
        vm.onDurationChange("500")

        // Assert
        assertEquals("Від 1 до 300 хвилин", vm.form.value.durationError)
    }

    // Тест 6: валідація URL
    @Test
    fun `onVideoUrlChange invalid URL - sets url error`() {
        // Act
        vm.onVideoUrlChange("не-url")

        // Assert
        assertNotNull(vm.form.value.videoUrlError)
    }

    @Test
    fun `onVideoUrlChange valid HTTPS URL - clears error`() {
        // Act
        vm.onVideoUrlChange("https://youtube.com/watch?v=123")

        // Assert
        assertNull(vm.form.value.videoUrlError)
    }

    @Test
    fun `onVideoUrlChange empty - no error (optional field)`() {
        // Act
        vm.onVideoUrlChange("")

        // Assert
        assertNull(vm.form.value.videoUrlError)
    }

    // Тест 7: isValid тільки коли всі обов'язкові поля заповнені
    @Test
    fun `form isValid - true only when all required fields filled correctly`() {
        // Act
        vm.onNameChange("Біг")
        vm.onCategoryChange("Кардіо")
        vm.onDurationChange("30")
        vm.onCaloriesChange("300")

        // Assert
        assertTrue(vm.form.value.isValid)
    }

    // Тест 8: submit з невалідною формою — не викликає API
    // Given: форма порожня
    // When: submit()
    // Assert: repository.createWorkout не викликається
    @Test
    fun `submit invalid form - does not call API`() = runTest {
        // Act
        vm.submit()
        advanceUntilIdle()

        // Assert
        coVerify(exactly = 0) { repository.createWorkout(any()) }
        assertNotEquals(AddWorkoutState.Success, vm.state.value)
    }

    // Тест 9: позитивний сценарій — успішний submit
    // Given: всі поля заповнені валідно
    // When: submit()
    // Assert: стан Success, API викликається з правильними даними
    @Test
    fun `submit valid form - calls API and sets Success state`() = runTest {
        // Arrange
        coEvery { repository.createWorkout(any()) } returns WorkoutDto(
            name = "Біг", category = "Кардіо", duration = 30, calories = 300
        )
        vm.onNameChange("Біг")
        vm.onCategoryChange("Кардіо")
        vm.onDurationChange("30")
        vm.onCaloriesChange("300")

        // Act
        vm.submit()
        advanceUntilIdle()

        // Assert
        assertEquals(AddWorkoutState.Success, vm.state.value)
        coVerify {
            repository.createWorkout(match {
                it.name == "Біг" && it.category == "Кардіо"
            })
        }
    }

    // Тест 10: негативний сценарій — помилка API при submit
    // Given: API кидає виняток
    // When: submit()
    // Assert: стан Error з повідомленням
    @Test
    fun `submit valid form API error - sets Error state`() = runTest {
        // Arrange
        coEvery { repository.createWorkout(any()) } throws Exception("500 Server Error")
        vm.onNameChange("Біг")
        vm.onCategoryChange("Кардіо")
        vm.onDurationChange("30")
        vm.onCaloriesChange("300")

        // Act
        vm.submit()
        advanceUntilIdle()

        // Assert
        assertTrue(vm.state.value is AddWorkoutState.Error)
        val error = vm.state.value as AddWorkoutState.Error
        assertTrue(error.message.contains("500 Server Error"))
    }

    // Тест 11: edge case — валідація калорій нечислове значення
    @Test
    fun `onCaloriesChange non-numeric - sets error`() {
        // Act
        vm.onCaloriesChange("abc")

        // Assert
        assertEquals("Введіть число", vm.form.value.caloriesError)
    }

    // Тест 12: submit примусово показує всі помилки
    @Test
    fun `submit empty form - marks all fields as touched with errors`() = runTest {
        // Act
        vm.submit()
        advanceUntilIdle()

        // Assert
        val form = vm.form.value
        assertTrue(form.nameTouched)
        assertTrue(form.categoryTouched)
        assertTrue(form.durationTouched)
        assertTrue(form.caloriesTouched)
        assertNotNull(form.nameError)
        assertNotNull(form.categoryError)
    }
}