package com.example.db

data class SetWithExercise(
    val setId: Long,
    val workoutId: Long,
    val exerciseName: String,
    val muscleGroup: String,
    val weight: Double,
    val reps: Int
)
