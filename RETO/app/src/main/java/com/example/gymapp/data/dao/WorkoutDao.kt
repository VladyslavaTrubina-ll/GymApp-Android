package com.example.gymapp.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.gymapp.data.entity.Workout
import com.example.gymapp.data.entity.WorkoutWithExerciseCount

@Dao
interface WorkoutDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertWorkout(workout: Workout): Long // devuelve el id del workout insertado

    @Update
    suspend fun updateWorkout(workout: Workout): Int

    @Delete
    suspend fun deleteWorkout(workout: Workout): Int

    @Query("SELECT * FROM t_workout ORDER BY nivel, nombre")
    suspend fun getAllWorkouts(): List<Workout>

    @Query("SELECT * FROM t_workout WHERE idWorkout = :idWorkout")
    suspend fun getWorkoutById(idWorkout: Int): Workout?

    @Query("""
        SELECT t_workout.*, 
               (
                   SELECT COUNT(*)
                   FROM t_workout_exercise
                   WHERE t_workout_exercise.idWorkout = t_workout.idWorkout
               ) AS exerciseCount
        FROM t_workout
        ORDER BY t_workout.nivel, t_workout.nombre
    """)
    suspend fun getWorkoutsWithExerciseCount(): List<WorkoutWithExerciseCount>

    @Query("""
        SELECT t_workout.*, 
               (
                   SELECT COUNT(*)
                   FROM t_workout_exercise
                   WHERE t_workout_exercise.idWorkout = t_workout.idWorkout
               ) AS exerciseCount
        FROM t_workout
        WHERE t_workout.nivel = :nivel
        ORDER BY t_workout.nombre
    """)
    suspend fun getWorkoutsByNivelWithExerciseCount(nivel: String): List<WorkoutWithExerciseCount>
}
