package com.example.fitnessapp_8.data.remote

import retrofit2.http.*

// Завдання 1 — 4 ендпоінти CRUD
interface FitnessApiService {

    @GET("workouts")
    suspend fun getAll(): List<WorkoutDto>

    @GET("workouts/{id}")
    suspend fun getById(@Path("id") id: String): WorkoutDto

    @POST("workouts")
    suspend fun create(@Body workout: WorkoutDto): WorkoutDto

    @DELETE("workouts/{id}")
    suspend fun delete(@Path("id") id: String)
}