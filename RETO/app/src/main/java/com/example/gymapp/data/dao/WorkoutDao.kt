package com.example.gymapp.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.gymapp.data.entity.Workout
import com.example.gymapp.data.entity.WorkoutWithExerciseCount

@Dao
interface WorkoutDao {

    /*
     * TODO INTEGRACIÓN ROOM
     *
     * Archivo externo: pantalla futura de administración de workouts (no existe actualmente).
     * Clase / método: listeners de creación, edición y eliminación del CRUD de entrenador.
     * Ubicación aproximada: confirmación de los formularios del CRUD.
     *
     * Modificación necesaria:
     * Invocar insertWorkout, updateWorkout y deleteWorkout desde lifecycleScope.launch y
     * comprobar sus retornos antes de informar de éxito. La eliminación de un workout elimina
     * por cascada sus asociaciones y su progreso contextual, pero conserva las definiciones de
     * ejercicios compartidos para que otros workouts puedan seguir utilizándolas.
     *
     * Métodos de ROOM: insertWorkout(workout), updateWorkout(workout), deleteWorkout(workout).
     * Parámetros: entidad Workout validada y, al editar o borrar, con un ID existente.
     * Resultado esperado: ID Long mayor que 0 al insertar; Int mayor que 0 al editar o borrar.
     * Gestión de errores: 0 significa registro inexistente; relanzar CancellationException y
     * tratar por separado conflictos de restricciones y errores técnicos.
     * Objetivo: CRUD de workouts con resultados comprobables e integridad referencial.
     * Requisito de la rúbrica: CRUD, corrutinas y gestión de errores.
     */
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertWorkout(workout: Workout): Long // devuelve el id del workout insertado

    @Update
    suspend fun updateWorkout(workout: Workout): Int

    @Delete
    suspend fun deleteWorkout(workout: Workout): Int

    @Query("SELECT * FROM t_workout ORDER BY nivel, nombre")
    suspend fun getAllWorkouts(): List<Workout>

    /*
     * TODO INTEGRACIÓN ROOM
     *
     * Archivo externo: futura pantalla de detalle de workout y ejercicios.
     * Clase / método: onCreate(), tras recibir idWorkout desde la navegación.
     * Ubicación aproximada: carga inicial del detalle.
     * Modificación necesaria: invocar este método en una corrutina y, si devuelve un workout,
     * consultar ExerciseDao.getExercisesByWorkout(idWorkout) para las definiciones asociadas o
     * ProgressDao.getExercisesWithProgress(idUser, idWorkout) cuando se necesite estado y orden.
     * Método de ROOM: getWorkoutById(idWorkout).
     * Parámetros: identificador del workout seleccionado.
     * Resultado esperado: Workout si existe o null si el registro no existe.
     * Gestión de errores: tratar null, lista de ejercicios vacía y excepción técnica de forma
     * diferenciada; relanzar CancellationException.
     * Objetivo: cargar de forma segura el workout seleccionado y sus ejercicios.
     * Requisito de la rúbrica: consultas por ID, ejercicios y resultados sin datos.
     */
    @Query("SELECT * FROM t_workout WHERE idWorkout = :idWorkout")
    suspend fun getWorkoutById(idWorkout: Int): Workout?

    /*
     * TODO INTEGRACIÓN ROOM
     *
     * Archivo externo: Workouts.kt
     * Clase / método: Workouts.onCreate(), bloque de carga del RecyclerView.
     * Ubicación aproximada: corrutina que actualmente también inserta datos de prueba.
     * Modificación necesaria: consultar este método con lifecycleScope.launch, retirar de esa
     * pantalla la población duplicada, gestionar la lista vacía y mapear el resultado al modelo
     * visual. Usar alias o nombre cualificado para distinguir los dos tipos llamados Workout.
     * El progreso y porcentaje deben consultarse mediante ProgressDao.
     * Método de ROOM: getWorkoutsWithExerciseCount().
     * Parámetros: ninguno.
     * Resultado esperado: lista ordenada, posiblemente vacía, con nivel, vídeo y exerciseCount.
     * Gestión de errores: mostrar estado vacío; relanzar CancellationException y comunicar por
     * separado fallos técnicos. videoUrl vacío significa que no hay vídeo asociado.
     * Objetivo: mostrar los workouts persistidos y su número real de ejercicios.
     * Requisito de la rúbrica: workouts, listas vacías, vídeo, consultas y corrutinas.
     */
    @Query("""
        SELECT t_workout.*, 
               (
                   SELECT COUNT(*)
                   FROM t_workout_exercise
                   WHERE t_workout_exercise.idWorkout = t_workout.idWorkout
               ) AS exerciseCount
        FROM t_workout
        ORDER BY t_workout.nivel, t_workout.nombre
    """)
    suspend fun getWorkoutsWithExerciseCount(): List<WorkoutWithExerciseCount>

    /*
     * TODO INTEGRACIÓN ROOM
     *
     * Archivo externo: Workouts.kt.
     * Clase / método: Workouts.onCreate(), filtro por nivel del RecyclerView.
     * Ubicación aproximada: selección de nivel previa a cargar el adaptador.
     * Modificación necesaria: invocar este método en una corrutina pasando exactamente el valor
     * persistido, por ejemplo "Nivel 0". Gestionar una lista vacía como ausencia funcional. El
     * filtro de completados y los porcentajes deben obtenerse mediante ProgressDao.
     * Método de ROOM: getWorkoutsByNivelWithExerciseCount(nivel).
     * Parámetros: nivel normalizado con el mismo formato almacenado en t_workout.
     * Resultado esperado: lista ordenada de workouts del nivel; puede estar vacía.
     * Gestión de errores: diferenciar lista vacía y excepción técnica; relanzar
     * CancellationException.
     * Objetivo: filtrar por nivel manteniendo el recuento correcto de ejercicios asociados.
     * Requisito de la rúbrica: workouts, nivel, listas vacías, consultas y corrutinas.
     */
    @Query("""
        SELECT t_workout.*, 
               (
                   SELECT COUNT(*)
                   FROM t_workout_exercise
                   WHERE t_workout_exercise.idWorkout = t_workout.idWorkout
               ) AS exerciseCount
        FROM t_workout
        WHERE t_workout.nivel = :nivel
        ORDER BY t_workout.nombre
    """)
    suspend fun getWorkoutsByNivelWithExerciseCount(nivel: String): List<WorkoutWithExerciseCount>
}
