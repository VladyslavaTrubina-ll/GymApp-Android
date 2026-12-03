package com.example.gymapp.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.gymapp.data.entity.Exercise

@Dao
interface ExerciseDao {

    /*
     * TODO INTEGRACIÓN ROOM
     *
     * Archivo externo: futura pantalla de administración de ejercicios (no existe actualmente).
     * Clase / método: listeners de creación, edición y eliminación del CRUD de ejercicios.
     * Ubicación aproximada: confirmación de los formularios del CRUD.
     *
     * Modificación necesaria:
     * Invocar estos métodos desde lifecycleScope.launch y comprobar el ID o las filas afectadas.
     * insertExercise crea únicamente la definición compartida: para crearla y asociarla a un
     * workout debe usarse la futura transacción de AppDatabase. Para retirar un ejercicio de un
     * solo workout debe usarse WorkoutExerciseDao.deleteWorkoutExercise; deleteExercise elimina
     * la definición y, por cascada, todas sus asociaciones y progresos.
     *
     * Métodos de ROOM: insertExercise(exercise), updateExercise(exercise), deleteExercise(exercise).
     * Parámetros: entidad Exercise validada, sin utilizar idWorkout u ordenInicial como columnas,
     * porque ambas propiedades son compatibilidad temporal ignorada por Room.
     * Resultado esperado: Long mayor que 0 al insertar; Int mayor que 0 al actualizar o borrar.
     * Gestión de errores: 0 significa registro inexistente; una FK inválida o cualquier otra
     * restricción debe tratarse como conflicto. Relanzar CancellationException.
     * Objetivo: CRUD de ejercicios con resultados comprobables e integridad referencial.
     * Requisito de la rúbrica: CRUD de ejercicios, corrutinas y gestión de errores.
     */
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertExercise(exercise: Exercise): Long

    @Update
    suspend fun updateExercise(exercise: Exercise): Int

    @Delete
    suspend fun deleteExercise(exercise: Exercise): Int

    @Query("SELECT * FROM t_exercise ORDER BY nombre, idExercise")
    suspend fun getAllExercises(): List<Exercise>

    /*
     * TODO INTEGRACIÓN ROOM
     *
     * Archivo externo: futura pantalla individual de ejercicio.
     * Clase / método: onCreate(), tras recibir idExercise desde la navegación.
     * Ubicación aproximada: carga inicial del ejercicio.
     * Modificación necesaria: invocar este método en una corrutina y utilizar el futuro
     * ProgressDao para consultar o modificar el estado del usuario activo.
     * Método de ROOM: getExerciseById(idExercise).
     * Parámetros: identificador del ejercicio seleccionado.
     * Resultado esperado: Exercise si existe o null si fue eliminado o el ID no es válido.
     * Gestión de errores: tratar null como registro inexistente; relanzar CancellationException
     * y diferenciar las excepciones técnicas de Room.
     * Objetivo: cargar un ejercicio concreto y preparar sus acciones de progreso.
     * Requisito de la rúbrica: consulta de ejercicios y resultados null.
     */
    @Query("SELECT * FROM t_exercise WHERE idExercise = :idExercise")
    suspend fun getExerciseById(idExercise: Int): Exercise?

    /*
     * TODO INTEGRACIÓN ROOM
     *
     * Archivo externo: futura pantalla de detalle de workout y ejercicios.
     * Clase / método: onCreate(), después de recibir y validar idWorkout.
     * Ubicación aproximada: carga del listado de ejercicios.
     * Modificación necesaria: invocar este método mediante lifecycleScope.launch y presentar los
     * elementos en el orden de la asociación WorkoutExercise. Cuando se necesite el estado del
     * usuario, usar ProgressDao.getExercisesWithProgress(idUser, idWorkout), que incluye el
     * contexto completo usuario + workout + ejercicio.
     * Método de ROOM: getExercisesByWorkout(idWorkout).
     * Parámetros: identificador del workout seleccionado.
     * Resultado esperado: lista ordenada por orden; puede estar vacía.
     * Gestión de errores: una lista vacía significa que el workout no tiene ejercicios y debe
     * comunicarse como estado funcional; las excepciones son errores técnicos. Relanzar
     * CancellationException.
     * Objetivo: recuperar ejercicios compartidos sin almacenar idWorkout en Exercise.
     * Requisito de la rúbrica: ejercicios asociados, orden, listas vacías y corrutinas.
     */
    @Query(
        """
        SELECT e.*
        FROM t_exercise AS e
        INNER JOIN t_workout_exercise AS we
          ON we.idExercise = e.idExercise
        WHERE we.idWorkout = :idWorkout
        ORDER BY we.orden
        """
    )
    suspend fun getExercisesByWorkout(idWorkout: Int): List<Exercise>
}
