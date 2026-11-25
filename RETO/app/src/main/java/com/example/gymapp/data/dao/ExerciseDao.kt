package com.example.gymapp.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.gymapp.data.entity.Exercise
@Dao
interface ExerciseDao {
    @Insert
    suspend fun insertExercise(exercise: Exercise)
    @Update
    suspend fun updateExercise(exercise: Exercise)
    @Delete
    suspend fun deleteExercise(exercise: Exercise)
    @Query("SELECT * FROM t_exercise")
    suspend fun getAllExercises(): List<Exercise>
}