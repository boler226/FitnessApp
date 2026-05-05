package com.example.fitnessapp_8.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// Завдання 2 — @Database реалізований як Singleton
// щоб уникнути одночасного відкриття кількох з'єднань до файлу бази
@Database(
    entities = [WorkoutEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun workoutDao(): WorkoutDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "fitness_database"
                ) .build().also { INSTANCE = it }
            }
        }
    }
}