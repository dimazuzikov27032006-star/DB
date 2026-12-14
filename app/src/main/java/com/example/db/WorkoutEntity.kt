package com.example.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "workouts")
data class WorkoutEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: String,          // Формат "ГГГГ-ММ-ДД" (например, "2026-12-14")
    val notes: String? = null
)