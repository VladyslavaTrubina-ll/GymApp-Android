package com.example.gymapp.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.gymapp.data.entity.Workout
import com.example.gymapp.data.entity.WorkoutWithExerciseCount

@Dao
interface WorkoutDao {
    @Insert
    suspend fun insertWorkout(workout: Workout): Long // devuelve el id del workout insertado
    @Update
    suspend fun updateWorkout(workout: Workout)
    @Delete
    suspend fun deleteWorkout(workout: Workout)
    @Query("SELECT * FROM t_workout")
    suspend fun getAllWorkouts(): List<Workout>

    @Query("""
        SELECT t_workout.*, 
               (SELECT COUNT(*) FROM t_exercise WHERE t_exercise.idWorkout = t_workout.idWorkout) AS exerciseCount 
        FROM t_workout
    """)
    suspend fun getWorkoutsWithExerciseCount(): List<WorkoutWithExerciseCount>

    @Query("""
        SELECT t_workout.*, 
               (SELECT COUNT(*) FROM t_exercise WHERE t_exercise.idWorkout = t_workout.idWorkout) AS exerciseCount 
        FROM t_workout 
        WHERE nivel = :nivel
    """)
    suspend fun getWorkoutsByNivelWithExerciseCount(nivel: String): List<WorkoutWithExerciseCount>
}
