package com.example.fitnessapp_8.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "workouts")
data class WorkoutEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val category: String,
    val duration: Int,
    val calories: Int,
    val description: String,
    val isFavorite: Boolean = false,
    val apiId: String? = null,
    // Завдання 3 — шлях до фото у filesDir (не бінарний вміст)
    val photoPath: String? = null,
    // Завдання 4 — координати локації
    val latitude: Double? = null,
    val longitude: Double? = null
)