package com.example.fitnessapp_8.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Завдання 1 — DataStore Preferences, ключі з явним типом
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_prefs")

class UserPreferences(private val context: Context) {

    companion object Keys {
        val USER_NAME       = stringPreferencesKey("user_name")
        val SORT_MODE       = stringPreferencesKey("sort_mode")        // режим сортування
        val SHOW_CALORIES   = booleanPreferencesKey("show_calories")   // показувати калорії
        val DEFAULT_CATEGORY= stringPreferencesKey("default_category") // фільтр за замовч.
    }

    // Читання через Flow (Завдання 1)
    val userNameFlow: Flow<String> = context.dataStore.data
        .map { it[USER_NAME] ?: "" }

    val sortModeFlow: Flow<String> = context.dataStore.data
        .map { it[SORT_MODE] ?: "За замовчуванням" }

    val showCaloriesFlow: Flow<Boolean> = context.dataStore.data
        .map { it[SHOW_CALORIES] ?: true }

    val defaultCategoryFlow: Flow<String> = context.dataStore.data
        .map { it[DEFAULT_CATEGORY] ?: "Всі" }

    suspend fun saveUserName(name: String) {
        context.dataStore.edit { it[USER_NAME] = name }
    }

    suspend fun saveSortMode(mode: String) {
        context.dataStore.edit { it[SORT_MODE] = mode }
    }

    suspend fun saveShowCalories(show: Boolean) {
        context.dataStore.edit { it[SHOW_CALORIES] = show }
    }

    suspend fun saveDefaultCategory(category: String) {
        context.dataStore.edit { it[DEFAULT_CATEGORY] = category }
    }
}