package com.example.fitnessapp_8

import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppNavigationTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    // UI тест — сценарій: онбординг → головний екран → додавання тренування
    // Охоплює 3 екрани: OnboardingScreen, MainScreen, AddWorkoutScreen
    @Test
    fun fullUserFlow_onboarding_to_addWorkout() {

        composeTestRule.onNodeWithText("Ввести ім'я").performClick()

// Чекаємо поки діалог відкриється
        composeTestRule.waitForIdle()

// Крок 2: вводимо ім'я в TextField (шукаємо по placeholder "Ім'я")
        composeTestRule.onNodeWithText("Ім'я").performTextInput("Тестовий Користувач")

// Крок 3: натискаємо Зберегти
        composeTestRule.onNodeWithText("Зберегти").performClick()

        composeTestRule.onNodeWithText("Розпочати", substring = true).performClick()

        composeTestRule.waitForIdle()

        // ── Крок 3: Головний екран зі списком ────────────────────────
        // Перевіряємо що відображається заголовок "Тренування"
        composeTestRule.onNodeWithText("Тренування").assertIsDisplayed()

        // Перевіряємо що FAB кнопка додавання є
        composeTestRule.onNodeWithContentDescription("Додати тренування").assertIsDisplayed()

        // Натискаємо FAB
        composeTestRule.onNodeWithContentDescription("Додати тренування").performClick()

        // ── Крок 4: Екран додавання тренування ───────────────────────
        // Перевіряємо заголовок екрану
        composeTestRule.onNodeWithText("Нове тренування").assertIsDisplayed()

        // Назва тренування
        composeTestRule.onNodeWithText("Назва тренування").performTextInput("Тестове тренування")

// Категорія — dropdown
        composeTestRule.onNodeWithText("Категорія").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Кардіо").performClick()

// Тривалість
        composeTestRule.onNodeWithText("Тривалість (хв)").performTextInput("45")

// Калорії
        composeTestRule.onNodeWithText("Калорії (ккал)").performTextInput("300")

        // Опис
        composeTestRule.onNodeWithText("Опис").performTextInput("Тестовий опис тренування")

        // Зберегти
        composeTestRule.onNodeWithText("Зберегти").performClick()

        // Чекаємо повернення на головний екран з таймаутом 10 секунд
        composeTestRule.waitUntil(timeoutMillis = 10_000) {
            composeTestRule
                .onAllNodesWithText("Тренування")
                .fetchSemanticsNodes()
                .isNotEmpty()
        }

// Перевіряємо що повернулись на головний екран
        composeTestRule.onNodeWithText("Тренування").assertIsDisplayed()
    }
}