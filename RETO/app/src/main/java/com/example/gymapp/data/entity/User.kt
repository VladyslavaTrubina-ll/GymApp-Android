package com.example.gymapp.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "t_user",
    indices = [
        Index(value = ["email"], unique = true)
    ]
)
data class User(
    @PrimaryKey(autoGenerate = true) var idUser: Int,
    @ColumnInfo(defaultValue = "NoAsignado")
    var userName: String,
    var password: String,
    var email: String,
    @ColumnInfo(defaultValue = "NoAsignado")
    var nombre: String,
    @ColumnInfo(defaultValue = "NoAsignado")
    var apellidos: String,
    @ColumnInfo(defaultValue = "NoAsignado")
    var fechaNacimiento: String,
    @ColumnInfo(defaultValue = "NoAsignado")
    var tipoUsuario: String,
    @ColumnInfo(defaultValue = "NoAsignado")
    var nivel: String,
    @ColumnInfo(defaultValue = "NoAsignado")
    var fotoUser: String,

    )
