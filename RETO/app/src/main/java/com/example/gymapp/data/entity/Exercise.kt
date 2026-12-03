package com.example.gymapp.data.entity

import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey

@Entity(tableName = "t_exercise")
data class Exercise(
    @PrimaryKey(autoGenerate = true) var idExercise: Int,
    var nombre: String,
    var descripcion: String,
    var tipo: String,
    var tiempoEstimado: Int
) {
    @Ignore
    var ordenInicial: Int = 0

    @Ignore
    var idWorkout: Int = 0

    @Ignore
    constructor(
        idExercise: Int,
        orden: Int,
        nombre: String,
        descripcion: String,
        tipo: String,
        tiempoEstimado: Int
    ) : this(
        idExercise = idExercise,
        nombre = nombre,
        descripcion = descripcion,
        tipo = tipo,
        tiempoEstimado = tiempoEstimado
    ) {
        ordenInicial = orden
    }
}
