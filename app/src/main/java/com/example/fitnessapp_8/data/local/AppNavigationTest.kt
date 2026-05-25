package com.example.fitnessapp_8.data.local

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.fitnessapp_8.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppNavigationTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    // UI тест — сценарій онбординг, головний екран, додавання тренування
    // Охоплює 3 екрани OnboardingScreen, MainScreen, AddWorkoutScreen
    @Test
    fun fullUserFlow_onboarding_to_addWorkout() {

        // Екран онбордингу
        composeTestRule.onNodeWithText("Почати").assertIsDisplayed()

        composeTestRule.onNodeWithText("Почати").performClick()

        // Екран введення імені
        composeTestRule.onNodeWithText("Ваше ім'я").assertIsDisplayed()

        composeTestRule.onNodeWithText("Ваше ім'я").performTextInput("Тестовий Користувач")

        composeTestRule.onNodeWithText("Продовжити").performClick()

        // Головний екран зі списком
        // Перевіряємо що відображається заголовок "Тренування"
        composeTestRule.onNodeWithText("Тренування").assertIsDisplayed()

        // Перевіряємо що FAB кнопка додавання є
        composeTestRule.onNodeWithContentDescription("Додати тренування").assertIsDisplayed()

        // Натискаємо FAB
        composeTestRule.onNodeWithContentDescription("Додати тренування").performClick()

        // Крок 4: Екран додавання тренування
        // Перевіряємо заголовок екрану
        composeTestRule.onNodeWithText("Нове тренування").assertIsDisplayed()

        // Вводимо назву тренування
        composeTestRule.onNodeWithText("Назва тренування").performTextInput("Тестове тренування")

        // Перевіряємо що кнопка "Зберегти" є на екрані
        composeTestRule.onNodeWithText("Зберегти").assertIsDisplayed()

        composeTestRule.onNodeWithText("Зберегти").assertIsNotEnabled()

        // Повернення назад
        composeTestRule.onNodeWithContentDescription("Назад").performClick()

        composeTestRule.onNodeWithText("Тренування").assertIsDisplayed()
    }
}