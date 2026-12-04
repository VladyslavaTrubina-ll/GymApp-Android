package com.example.gymapp.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.gymapp.data.entity.WorkoutExercise

@Dao
interface WorkoutExerciseDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertWorkoutExercise(workoutExercise: WorkoutExercise): Long

    @Update
    suspend fun updateWorkoutExercise(workoutExercise: WorkoutExercise): Int

    @Delete
    suspend fun deleteWorkoutExercise(workoutExercise: WorkoutExercise): Int

    @Query(
        """
        SELECT * FROM t_workout_exercise
        WHERE idWorkout = :idWorkout
          AND idExercise = :idExercise
        """
    )
    suspend fun getWorkoutExercise(
        idWorkout: Int,
        idExercise: Int
    ): WorkoutExercise?

    @Query(
        """
        SELECT * FROM t_workout_exercise
        WHERE idWorkout = :idWorkout
        ORDER BY orden
        """
    )
    suspend fun getRelationsByWorkout(idWorkout: Int): List<WorkoutExercise>

    @Query(
        """
        SELECT * FROM t_workout_exercise
        WHERE idExercise = :idExercise
        ORDER BY idWorkout
        """
    )
    suspend fun getRelationsByExercise(idExercise: Int): List<WorkoutExercise>
}
