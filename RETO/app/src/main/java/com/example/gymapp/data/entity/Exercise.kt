package com.example.gymapp.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
@Entity(tableName = "t_exercise",
        foreignKeys = [ForeignKey(
                            entity = Workout::class,
                            parentColumns = ["idWorkout"],
                            childColumns = ["idWorkout"]
                            )
                        ],
                        indices = [Index(value = ["idWorkout"])]
                    ) // se declara la foreign key aqui para establecer la relacion entre las tablas
data class Exercise(
    @PrimaryKey(autoGenerate = true) var idExercise: Int,
    var idWorkout: Int,
    var nombre: String,
    var descripcion: String,
    var tipo: String,
    var tiempoEstimado: Int

)
