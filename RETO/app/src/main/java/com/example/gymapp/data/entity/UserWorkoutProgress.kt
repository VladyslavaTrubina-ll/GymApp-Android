package com.example.gymapp.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "t_user_workout_progress",
    primaryKeys = ["idUser", "idWorkout"],
    foreignKeys = [
        ForeignKey(
            entity = User::class,
            parentColumns = ["idUser"],
            childColumns = ["idUser"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Workout::class,
            parentColumns = ["idWorkout"],
            childColumns = ["idWorkout"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["idUser"]),
        Index(value = ["idWorkout"])
    ]
)
data class UserWorkoutProgress(
    val idUser: Int,
    val idWorkout: Int,
    val completado: Boolean = false
)
