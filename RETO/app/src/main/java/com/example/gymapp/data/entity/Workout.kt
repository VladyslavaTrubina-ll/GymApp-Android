package com.example.gymapp.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "t_workout")
data class Workout(
    @PrimaryKey (autoGenerate = true) var idWorkout: Int,
    var nombre: String,
    var descripcion: String,
    var nivel: String,
    var videoUrl: String,
    var fotoUrl: String
)

data class WorkoutWithExerciseCount(
    val idWorkout: Int,
    val nombre: String,
    val descripcion: String,
    val nivel: String,
    val videoUrl: String,
    val fotoUrl: String,
    val exerciseCount: Int
)
