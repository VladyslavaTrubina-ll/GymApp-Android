package com.example.gymapp.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.gymapp.data.entity.User

@Dao
interface UserDao {

    /*
     * TODO INTEGRACIÓN ROOM
     *
     * Archivo externo: Registro.kt
     * Clase / método: Registro.onCreate(), listener de botonRegistrar.
     * Ubicación aproximada: llamada actual a userDao.insertUser(nuevoUsuario).
     *
     * Modificación necesaria:
     * Invocar este método dentro de lifecycleScope.launch y comprobar que el ID devuelto
     * sea mayor que 0. La consulta previa por email puede mantenerse para informar antes,
     * pero la garantía definitiva contra duplicados es el índice único de t_user.email.
     *
     * Método de ROOM que debe utilizarse: insertUser(user).
     *
     * Parámetros: la entidad User validada y con el email normalizado.
     *
     * Resultado esperado: Long mayor que 0 con el ID del usuario insertado.
     *
     * Ejemplo breve:
     * lifecycleScope.launch {
     *     try {
     *         val idUser = userDao.insertUser(nuevoUsuario)
     *         if (idUser > 0L) { /* registro correcto */ }
     *     } catch (e: SQLiteConstraintException) {
     *         /* informar de que el email ya existe */
     *     }
     * }
     *
     * Gestión de errores:
     * Capturar SQLiteConstraintException como conflicto funcional de email duplicado;
     * relanzar CancellationException y tratar por separado otras excepciones técnicas.
     *
     * Objetivo: registrar usuarios sin duplicados y confirmar el resultado de la inserción.
     *
     * Requisito de la rúbrica: registro, restricciones, inserciones y gestión de errores.
     */
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: User): Long

    @Update
    suspend fun updateUser(user: User): Int

    @Delete
    suspend fun deleteUser(user: User): Int

    @Query("SELECT * FROM t_user")
    suspend fun getAllUsers(): List<User>

    /*
     * TODO INTEGRACIÓN ROOM
     *
     * Archivo externo: Login.kt
     * Clase / método: Login.onCreate(), listener de btnAceptar.
     * Ubicación aproximada: consulta actual de usuario por correo.
     *
     * Modificación necesaria:
     * Normalizar el email, invocar este método desde lifecycleScope.launch, comprobar el
     * resultado nullable y validar la contraseña. Tras autenticar, guardar usuario.idUser
     * en SharedPreferences "SesionApp" y utilizar usuario.tipoUsuario para decidir el flujo.
     *
     * Método de ROOM que debe utilizarse: getUserByEmail(email).
     *
     * Parámetros: email normalizado con trim().lowercase(Locale.ROOT).
     *
     * Resultado esperado: User si existe o null si no hay coincidencia.
     *
     * Gestión de errores:
     * null o contraseña distinta son credenciales incorrectas; una excepción de acceso a
     * Room es un error técnico distinto. Debe relanzarse CancellationException.
     *
     * Objetivo: autenticar, identificar el tipo de usuario y conservar la sesión activa.
     *
     * Requisito de la rúbrica: login, resultados null, corrutinas y gestión de errores.
     */
    @Query("SELECT * FROM t_user WHERE email = :email") // este metodo se llamaria en el login
    suspend fun getUserByEmail(email: String): User?

    /*
     * TODO INTEGRACIÓN ROOM
     *
     * Archivo externo: Perfil.kt
     * Clase / método: Perfil.onCreate(), bloque de carga de datos.
     * Ubicación aproximada: lectura de "SesionApp" y llamada actual a getUserById.
     *
     * Modificación necesaria:
     * Leer idUser de la sesión e invocar este método desde lifecycleScope.launch.
     * Si la sesión contiene -1 o el resultado es null, no intentar cargar ni guardar el perfil.
     *
     * Método de ROOM que debe utilizarse: getUserById(idUser).
     *
     * Parámetros: identificador del usuario autenticado.
     *
     * Resultado esperado: User si sigue existiendo o null si el registro no existe.
     *
     * Gestión de errores:
     * Diferenciar sesión ausente, usuario inexistente y excepción técnica de Room.
     * Relanzar CancellationException.
     *
     * Objetivo: cargar únicamente el perfil del usuario autenticado.
     *
     * Requisito de la rúbrica: modificación de perfil y consultas sin resultados.
     */
    @Query("SELECT * FROM t_user WHERE idUser = :idUser")
    suspend fun getUserById(idUser: Int): User?

    @Query("SELECT * FROM t_user WHERE userName = :userName LIMIT 1")
    suspend fun getUserByUsername(userName: String): User?
    @Query("INSERT INTO t_user(userName, nombre, apellidos, fechaNacimiento, tipoUsuario, fotoUser, password) VALUES (:userName, :nombre, :apellidos, :fechaNacimiento, :tipoUsuario, :fotoUser, :password)")
    suspend fun editUser(userName: String, nombre: String, apellidos: String, fechaNacimiento: String, tipoUsuario: String, fotoUser: String, password: String)

    /*
     * TODO INTEGRACIÓN ROOM
     *
     * Archivo externo: Perfil.kt
     * Clase / método: Perfil.onCreate(), listener de btnGuardarCambios.
     * Ubicación aproximada: llamada actual a userDao.editUserPerfil(...).
     *
     * Modificación necesaria:
     * Invocar este método desde lifecycleScope.launch y comprobar las filas afectadas antes
     * de mostrar el mensaje de éxito. No actualizar el nivel desde el formulario de perfil.
     *
     * Método de ROOM que debe utilizarse: editUserPerfil(...).
     *
     * Parámetros: idUser de sesión y valores de perfil previamente validados.
     *
     * Resultado esperado: 1 si se actualizó el usuario; 0 si el ID no existe.
     *
     * Gestión de errores:
     * El resultado 0 es un registro inexistente. Las excepciones de Room son errores técnicos;
     * debe relanzarse CancellationException y evitar mostrar "Guardado" si la operación falla.
     *
     * Objetivo: confirmar que la modificación del perfil se almacenó realmente.
     *
     * Requisito de la rúbrica: actualización, registros inexistentes y gestión de errores.
     */
    @Query(
        """
        UPDATE t_user
        SET userName = :userName,
            nombre = :nombre,
            apellidos = :apellidos,
            fechaNacimiento = :fechaNacimiento,
            fotoUser = :fotoUser,
            password = :password
        WHERE idUser = :idUser
        """
    )
    suspend fun editUserPerfil(
        idUser: Int,
        userName: String,
        nombre: String,
        apellidos: String,
        fechaNacimiento: String,
        fotoUser: String,
        password: String
    ): Int

    @Query("UPDATE t_user SET nivel = :nivel WHERE idUser = :idUser")
    suspend fun updateUserLevel(idUser: Int, nivel: String): Int
}



