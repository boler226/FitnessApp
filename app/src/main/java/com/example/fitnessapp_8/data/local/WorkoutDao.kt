package com.example.fitnessapp_8.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

// Завдання 2 — @Dao, SQL-запити перевіряються під час компіляції
@Dao
interface WorkoutDao {
    @Query("DELETE FROM workouts")
    suspend fun clearAll()

    // Повертає Flow — реактивне оновлення UI при зміні бази (Завдання 2)
    @Query("SELECT * FROM workouts ORDER BY name ASC")
    fun getAllFlow(): Flow<List<WorkoutEntity>>

    @Query("SELECT * FROM workouts ORDER BY calories DESC")
    fun getAllByCaloriesFlow(): Flow<List<WorkoutEntity>>

    @Query("SELECT * FROM workouts ORDER BY id ASC")
    fun getAllByDefaultFlow(): Flow<List<WorkoutEntity>>

    // Завдання 3 — запит лише обраних
    @Query("SELECT * FROM workouts WHERE isFavorite = 1 ORDER BY name ASC")
    fun getFavoritesFlow(): Flow<List<WorkoutEntity>>

    @Query("SELECT * FROM workouts WHERE id = :id")
    suspend fun getById(id: Int): WorkoutEntity?

    @Query("SELECT COUNT(*) FROM workouts")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(workout: WorkoutEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(workouts: List<WorkoutEntity>)

    @Delete
    suspend fun delete(workout: WorkoutEntity)

    // Завдання 3 — оновлення поля isFavorite через @Query
    @Query("UPDATE workouts SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavorite(id: Int, isFavorite: Boolean)

    @Update
    suspend fun update(workout: WorkoutEntity)
}