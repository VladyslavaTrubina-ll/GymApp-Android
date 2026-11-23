package com.example.gymapp.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "t_user")
data class User(
    @PrimaryKey(autoGenerate = true) var idUser: Int,
    var login: String,
    var password: String,
    var nombre: String,
    var apellidos: String,
    var email: String,
    var fechaNacimiento: String,
    var tipoUsuario: String,
    var nivel: String,
    var fotoUser: String,

    )
