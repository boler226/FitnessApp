package com.example.fitnessapp_8.data.remote

import com.google.gson.annotations.SerializedName

// Завдання 2 — модель для JSON десеріалізації/серіалізації
data class WorkoutDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("name") val name: String,
    @SerializedName("category") val category: String,
    @SerializedName("duration") val duration: Int,
    @SerializedName("calories") val calories: Int,
    @SerializedName("description") val description: String? = null,
    @SerializedName("isFavorite") val isFavorite: Boolean? = false
)