package com.example.gymapp.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "t_user_exercise_progress",
    primaryKeys = ["idUser", "idExercise"],
    foreignKeys = [
        ForeignKey(
            entity = User::class,
            parentColumns = ["idUser"],
            childColumns = ["idUser"],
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
        Index(value = ["idUser"]),
        Index(value = ["idExercise"])
    ]
)
data class UserExerciseProgress(
    val idUser: Int,
    val idExercise: Int,
    val completado: Boolean = false
)
