package com.example.gymapp.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.gymapp.data.entity.Exercise

@Dao
interface ExerciseDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertExercise(exercise: Exercise): Long

    @Update
    suspend fun updateExercise(exercise: Exercise): Int

    @Delete
    suspend fun deleteExercise(exercise: Exercise): Int

    @Query("SELECT * FROM t_exercise ORDER BY nombre, idExercise")
    suspend fun getAllExercises(): List<Exercise>

    @Query("SELECT * FROM t_exercise WHERE idExercise = :idExercise")
    suspend fun getExerciseById(idExercise: Int): Exercise?

    @Query(
        """
        SELECT e.*
        FROM t_exercise AS e
        INNER JOIN t_workout_exercise AS we
          ON we.idExercise = e.idExercise
        WHERE we.idWorkout = :idWorkout
        ORDER BY we.orden
        """
    )
    suspend fun getExercisesByWorkout(idWorkout: Int): List<Exercise>
}
