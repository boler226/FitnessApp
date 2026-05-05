package com.example.fitnessapp_8.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

// Завдання 2 — @Entity для Room
@Entity(tableName = "workouts")
data class WorkoutEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val category: String,
    val duration: Int,
    val calories: Int,
    val description: String,
    // Завдання 3 — поле isFavorite є частиною запису в базі
    val isFavorite: Boolean = false,
    val apiId: String? = null
)