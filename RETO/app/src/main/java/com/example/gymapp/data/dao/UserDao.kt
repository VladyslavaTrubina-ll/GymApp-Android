package com.example.gymapp.data.dao

import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.gymapp.data.entity.User

interface UserDao {
    @Insert
    suspend fun insertUser(user: User)
    @Update
    suspend fun updateUser(user: User)
    @Delete
    suspend fun deleteUser(user: User)
    @Query("SELECT * FROM t_user")
    suspend fun getAllUsers(): List<User>
    @Query( "INSERT INTO t_user (userName, password,email) VALUES (:userName, :password, :email)")
    suspend fun registerUserInit(userName: String, password: String, email: String)
    @Query("SELECT * FROM t_user WHERE email = :email") // este metodo se llamaria en el login
    suspend fun getUserByEmail(email: String): User?
    @Query("INSERT INTO t_user(nombre, apellidos, fechaNacimiento, fotoUser, password) VALUES (:nombre, :apellidos, :fechaNacimiento, :fotoUser, :password)")
    suspend fun editUser(nombre: String, apellidos: String, fechaNacimiento: String, tipoUsuario: String, fotoUser: String, password: String)
}

