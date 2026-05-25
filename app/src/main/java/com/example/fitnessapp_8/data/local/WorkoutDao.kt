package com.example.fitnessapp_8.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao {
    @Query("DELETE FROM workouts")
    suspend fun clearAll()

    @Query("SELECT * FROM workouts ORDER BY name ASC")
    fun getAllFlow(): Flow<List<WorkoutEntity>>

    @Query("SELECT * FROM workouts ORDER BY calories DESC")
    fun getAllByCaloriesFlow(): Flow<List<WorkoutEntity>>

    @Query("SELECT * FROM workouts ORDER BY id ASC")
    fun getAllByDefaultFlow(): Flow<List<WorkoutEntity>>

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

    @Query("UPDATE workouts SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavorite(id: Int, isFavorite: Boolean)

    @Update
    suspend fun update(workout: WorkoutEntity)

    // Завдання 3 — оновлення шляху до фото
    @Query("UPDATE workouts SET photoPath = :path WHERE id = :id")
    suspend fun updatePhotoPath(id: Int, path: String)

    // Завдання 4 — оновлення координат
    @Query("UPDATE workouts SET latitude = :lat, longitude = :lng WHERE id = :id")
    suspend fun updateLocation(id: Int, lat: Double, lng: Double)

    @Delete
    suspend fun deleteAll(workouts: List<WorkoutEntity>)
}