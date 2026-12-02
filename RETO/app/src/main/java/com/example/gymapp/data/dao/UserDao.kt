package com.example.gymapp.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.gymapp.data.entity.User
@Dao
interface UserDao {
    @Insert
    suspend fun insertUser(user: User)
    @Update
    suspend fun updateUser(user: User)
    @Delete
    suspend fun deleteUser(user: User)
    @Query("SELECT * FROM t_user")
    suspend fun getAllUsers(): List<User>
    @Query( "INSERT INTO t_user (nombre, apellidos, email, password, fechaNacimiento) VALUES (:nombre, :apellidos, :email, :password, :fechaNacimiento)")
    suspend fun registerUserInit(nombre: String, apellidos: String, email: String, password: String, fechaNacimiento: String)
    @Query("SELECT * FROM t_user WHERE email = :email") // este metodo se llamaria en el login
    suspend fun getUserByEmail(email: String): User?
    @Query("SELECT * FROM t_user WHERE idUser = :idUser")
    suspend fun getUserById(idUser: Int): User?

    @Query("SELECT * FROM t_user WHERE userName = :userName LIMIT 1")
    suspend fun getUserByUsername(userName: String): User?
    @Query("INSERT INTO t_user(userName, nombre, apellidos, fechaNacimiento, tipoUsuario, fotoUser, password) VALUES (:userName, :nombre, :apellidos, :fechaNacimiento, :tipoUsuario, :fotoUser, :password)")
    suspend fun editUser(userName: String, nombre: String, apellidos: String, fechaNacimiento: String, tipoUsuario: String, fotoUser: String, password: String)

    @Query("UPDATE t_user SET userName = :userName, nombre = :nombre, apellidos = :apellidos, fechaNacimiento = :fechaNacimiento, fotoUser = :fotoUser, password = :password WHERE idUser = :idUser")
    suspend fun editUserPerfil(idUser: Int, userName: String, nombre: String, apellidos: String, fechaNacimiento: String, fotoUser: String, password: String)

}



