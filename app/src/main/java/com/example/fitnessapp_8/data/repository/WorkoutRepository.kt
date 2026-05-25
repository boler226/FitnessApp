package com.example.fitnessapp_8.data.repository

import android.content.Context
import com.example.fitnessapp_8.data.local.WorkoutDao
import com.example.fitnessapp_8.data.local.WorkoutEntity
import com.example.fitnessapp_8.data.remote.FitnessApiService
import com.example.fitnessapp_8.data.remote.WorkoutDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.io.File

class WorkoutRepository(
    private val dao: WorkoutDao,
    private val api: FitnessApiService
) {
    fun getCachedWorkouts(): Flow<List<WorkoutEntity>> = dao.getAllByDefaultFlow()

    suspend fun getById(id: Int): WorkoutEntity? = dao.getById(id)

    fun getRelated(category: String, excludeId: Int, all: List<WorkoutEntity>) =
        all.filter { it.category == category && it.id != excludeId }

    suspend fun toggleFavorite(id: Int, isFavorite: Boolean) =
        dao.updateFavorite(id, isFavorite)

    suspend fun fetchAllAndCache(): List<WorkoutEntity> {
        val dtos = api.getAll()
        val existing = dao.getAllByDefaultFlow().first()
        val existingByApiId = existing.associateBy { it.apiId }

        val entities = dtos.map { dto ->
            val old = existingByApiId[dto.id]
            WorkoutEntity(
                id = old?.id ?: 0,
                name = dto.name,
                category = dto.category,
                duration = dto.duration,
                calories = dto.calories,
                description = dto.description ?: "",
                isFavorite = old?.isFavorite ?: (dto.isFavorite ?: false),
                apiId = dto.id,
                photoPath = old?.photoPath,
                latitude = old?.latitude,
                longitude = old?.longitude
            )
        }
        dao.insertAll(entities)

        // ── Видаляємо старі API-записи яких більше немає на сервері ──
        val freshApiIds = dtos.map { it.id }.toSet()
        val staleApiRecords = existing.filter {
            it.apiId != null && it.apiId !in freshApiIds
        }
        if (staleApiRecords.isNotEmpty()) {
            dao.deleteAll(staleApiRecords)
        }

        return dao.getAllByDefaultFlow().first()
    }

    suspend fun fetchById(apiId: String): WorkoutDto = api.getById(apiId)

    suspend fun createWorkout(dto: WorkoutDto): WorkoutDto = api.create(dto)

    suspend fun deleteWorkout(apiId: String) = api.delete(apiId)

    // Завдання 3 — збереження фото у filesDir, в базі лише шлях
    suspend fun savePhoto(context: Context, workoutId: Int, bytes: ByteArray): String {
        val file = File(context.filesDir, "workout_photo_$workoutId.jpg")
        file.writeBytes(bytes)
        dao.updatePhotoPath(workoutId, file.absolutePath)
        return file.absolutePath
    }

    // Завдання 4 — збереження координат
    suspend fun saveLocation(workoutId: Int, lat: Double, lng: Double) =
        dao.updateLocation(workoutId, lat, lng)

    // Завдання 4 — видалення запису + файлу фото
    suspend fun deleteWithPhoto(workout: WorkoutEntity) {
        workout.photoPath?.let { File(it).delete() }
        dao.delete(workout)
    }

    private fun WorkoutDto.toEntity() = WorkoutEntity(
        name = name,
        category = category,
        duration = duration,
        calories = calories,
        description = description ?: "",
        isFavorite = isFavorite ?: false,
        apiId = id
    )
}