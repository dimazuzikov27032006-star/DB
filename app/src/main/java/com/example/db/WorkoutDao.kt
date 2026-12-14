package com.example.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao {

    // --- Упражнения ---
    @Insert
    suspend fun insertExercise(exercise: ExerciseEntity): Long

    @Query("SELECT * FROM exercises ORDER BY name ASC")
    fun getAllExercises(): Flow<List<ExerciseEntity>>

    // --- Тренировки ---
    @Insert
    suspend fun insertWorkout(workout: WorkoutEntity): Long

    @Delete
    suspend fun deleteWorkout(workout: WorkoutEntity) // Удалит тренировку + все её сеты (CASCADE)

    @Query("SELECT * FROM workouts ORDER BY date DESC")
    fun getAllWorkouts(): Flow<List<WorkoutEntity>>

    // --- Подходы (Сеты) ---
    @Insert
    suspend fun insertSet(set: WorkoutSetEntity): Long

    @Delete
    suspend fun deleteSet(set: WorkoutSetEntity)

    // Получить все подходы конкретной тренировки сразу с названием упражнения и группой мышц
    @Query("""
        SELECT 
            ws.id AS setId,
            ws.workoutId AS workoutId,
            e.name AS exerciseName,
            e.muscleGroup AS muscleGroup,
            ws.weight AS weight,
            ws.reps AS reps
        FROM workout_sets ws
        INNER JOIN exercises e ON ws.exerciseId = e.id
        WHERE ws.workoutId = :workoutId
        ORDER BY ws.id ASC
    """)
    fun getSetsForWorkout(workoutId: Long): Flow<List<SetWithExercise>>
}