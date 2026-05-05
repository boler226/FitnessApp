package com.example.fitnessapp_8.data.repository

import com.example.fitnessapp_8.data.local.WorkoutDao
import com.example.fitnessapp_8.data.local.WorkoutEntity
import com.example.fitnessapp_8.data.remote.FitnessApiService
import com.example.fitnessapp_8.data.remote.WorkoutDto
import kotlinx.coroutines.flow.Flow

// Завдання 2 — Repository замінює List<T> на Flow<List<T>> як джерело даних
class WorkoutRepository(
    private val dao: WorkoutDao,
    private val api: FitnessApiService
) {
    // Локальний кеш (Flow для офлайн)
    fun getCachedWorkouts(): Flow<List<WorkoutEntity>> = dao.getAllByDefaultFlow()

    suspend fun getById(id: Int): WorkoutEntity? = dao.getById(id)

    fun getRelated(category: String, excludeId: Int, all: List<WorkoutEntity>) =
        all.filter { it.category == category && it.id != excludeId }

    suspend fun toggleFavorite(id: Int, isFavorite: Boolean) =
        dao.updateFavorite(id, isFavorite)

    // Мережеві операції

    // Завдання 3 — GET /workouts → кешуємо у Room
    suspend fun fetchAllAndCache(): List<WorkoutEntity> {
        val dtos = api.getAll()
        val entities = dtos.map { it.toEntity() }
        dao.clearAll() // очищаємо старий кеш
        dao.insertAll(entities) // зберігаємо свіжий
        return entities
    }

    // Завдання 3 — GET /workouts/{id}
    suspend fun fetchById(apiId: String): WorkoutDto =
        api.getById(apiId)

    // Завдання 4 — POST /workouts
    suspend fun createWorkout(dto: WorkoutDto): WorkoutDto =
        api.create(dto)

    // Завдання 4 — DELETE /workouts/{id}
    suspend fun deleteWorkout(apiId: String) =
        api.delete(apiId)

    // Конвертери
    private fun WorkoutDto.toEntity() = WorkoutEntity(
        name = name,
        category = category,
        duration = duration,
        calories = calories,
        description = description ?: "",
        isFavorite  = isFavorite ?: false,
        apiId = id // зберігаємо string-id з MockAPI
    )
}