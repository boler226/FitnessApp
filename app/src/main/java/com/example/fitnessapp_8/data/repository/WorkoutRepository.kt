package com.example.fitnessapp_8.data.repository

import com.example.fitnessapp_8.data.local.WorkoutDao
import com.example.fitnessapp_8.data.local.WorkoutEntity
import kotlinx.coroutines.flow.Flow

// Завдання 2 — Repository замінює List<T> на Flow<List<T>> як джерело даних
class WorkoutRepository(private val dao: WorkoutDao) {

    // Завдання 4 — початкові дані для першого запуску
    private val initialWorkouts = listOf(
        WorkoutEntity(name = "Віджимання",    category = "Сила",     duration = 15, calories = 120, description = "Класична вправа для грудей, плечей і трицепсів. Виконуй 3 підходи по 12 повторень."),
        WorkoutEntity(name = "Біг",           category = "Кардіо",   duration = 30, calories = 300, description = "Рівномірний біг підтримує серцево-судинну систему. Тримай темп 8–10 км/год."),
        WorkoutEntity(name = "Планка",        category = "Сила",     duration = 10, calories = 80,  description = "Статична вправа для кора. Тримай тіло рівно 30–60 секунд."),
        WorkoutEntity(name = "Йога",          category = "Розтяжка", duration = 40, calories = 150, description = "Покращує гнучкість і знімає стрес. Виконуй повільно, дихай рівно."),
        WorkoutEntity(name = "Присідання",    category = "Сила",     duration = 20, calories = 180, description = "Базова вправа для ніг і сідниць. 4 підходи по 15 повторень."),
        WorkoutEntity(name = "Велотренажер",  category = "Кардіо",   duration = 25, calories = 250, description = "Ефективне кардіо з низьким навантаженням на суглоби."),
        WorkoutEntity(name = "Розтяжка спини",category = "Розтяжка", duration = 15, calories = 60,  description = "Знімає напругу у попереку. Виконуй вранці після сну."),
        WorkoutEntity(name = "Станова тяга",  category = "Сила",     duration = 30, calories = 350, description = "Комплексна вправа для спини, ніг та кора. Важливо тримати спину прямо."),
    )

    // Завдання 4 — записати початкові дані лише якщо база порожня
    suspend fun seedIfEmpty() {
        if (dao.count() == 0) {
            dao.insertAll(initialWorkouts)
        }
    }

    // Завдання 2 — Flow як джерело даних для різних режимів сортування
    fun getAllByName(): Flow<List<WorkoutEntity>> = dao.getAllFlow()

    fun getAllByCalories(): Flow<List<WorkoutEntity>> = dao.getAllByCaloriesFlow()

    fun getAllByDefault(): Flow<List<WorkoutEntity>> = dao.getAllByDefaultFlow()

    // Завдання 3 — Flow лише обраних
    fun getFavorites(): Flow<List<WorkoutEntity>> = dao.getFavoritesFlow()

    suspend fun getById(id: Int): WorkoutEntity? = dao.getById(id)

    fun getRelated(category: String, excludeId: Int, all: List<WorkoutEntity>) =
        all.filter { it.category == category && it.id != excludeId }

    fun getCategories(all: List<WorkoutEntity>): List<String> =
        listOf("Всі") + all.map { it.category }.distinct()

    suspend fun insert(workout: WorkoutEntity) = dao.insert(workout)

    suspend fun delete(workout: WorkoutEntity) = dao.delete(workout)

    // Завдання 3 — оновлення isFavorite через DAO
    suspend fun toggleFavorite(id: Int, isFavorite: Boolean) =
        dao.updateFavorite(id, isFavorite)
}