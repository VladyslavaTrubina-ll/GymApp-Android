package com.example.gymapp.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "t_workout_exercise",
    primaryKeys = ["idWorkout", "idExercise"],
    foreignKeys = [
        ForeignKey(
            entity = Workout::class,
            parentColumns = ["idWorkout"],
            childColumns = ["idWorkout"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Exercise::class,
            parentColumns = ["idExercise"],
            childColumns = ["idExercise"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["idExercise"]),
        Index(
            value = ["idWorkout", "orden"],
            unique = true
        )
    ]
)
data class WorkoutExercise(
    val idWorkout: Int,
    val idExercise: Int,
    val orden: Int
)
