package com.example.gymapp.data.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.gymapp.data.entity.UserExerciseProgress
import com.example.gymapp.data.entity.UserWorkoutProgress

data class ExerciseProgressItem(
    val idExercise: Int,
    val idWorkout: Int,
    val orden: Int,
    val nombre: String,
    val descripcion: String,
    val tipo: String,
    val tiempoEstimado: Int,
    val completado: Boolean
)

data class WorkoutProgressSummary(
    val idWorkout: Int,
    val nombre: String,
    val descripcion: String,
    val nivel: String,
    val videoUrl: String,
    val fotoUrl: String,
    val totalEjercicios: Int,
    val ejerciciosCompletados: Int,
    val porcentaje: Int,
    val completado: Boolean
)

@Dao
interface ProgressDao {

    /*
     * TODO INTEGRACIÓN ROOM
     *
     * Archivo externo: clases que implementen completar o desmarcar workouts y ejercicios.
     * Clase / método: listeners de completar/desmarcar de las futuras pantallas de detalle.
     * Ubicación aproximada: acciones del usuario sobre el progreso.
     *
     * Modificación necesaria:
     * No encadenar varios upsert directamente desde una Activity. Invocar los futuros métodos
     * transaccionales de AppDatabase, que utilizarán estas operaciones primitivas junto con los
     * recuentos y rangos de ejercicios de este DAO.
     *
     * Métodos de ROOM: upsertWorkoutProgress(progress) y upsertExerciseProgress(progress).
     * Parámetros: progreso de workout con idUser + idWorkout o progreso de ejercicio con
     * idUser + idWorkout + idExercise perteneciente a una asociación existente.
     * Resultado esperado: inserción si no existe la clave compuesta o actualización si existe.
     * Gestión de errores: una FK inválida produce una excepción; relanzar CancellationException
     * y no convertir un fallo transaccional en un resultado correcto.
     * Objetivo: evitar estados parciales al actualizar varias filas relacionadas.
     * Requisito de la rúbrica: progreso, operaciones dependientes, transacciones y errores.
     */
    @Upsert
    suspend fun upsertWorkoutProgress(progress: UserWorkoutProgress)

    @Upsert
    suspend fun upsertExerciseProgress(progress: UserExerciseProgress)

    @Query(
        """
        SELECT * FROM t_user_workout_progress
        WHERE idUser = :idUser AND idWorkout = :idWorkout
        """
    )
    suspend fun getWorkoutProgress(
        idUser: Int,
        idWorkout: Int
    ): UserWorkoutProgress?

    @Query(
        """
        SELECT * FROM t_user_exercise_progress
        WHERE idUser = :idUser
          AND idWorkout = :idWorkout
          AND idExercise = :idExercise
        """
    )
    suspend fun getExerciseProgress(
        idUser: Int,
        idWorkout: Int,
        idExercise: Int
    ): UserExerciseProgress?

    /*
     * TODO INTEGRACIÓN ROOM
     *
     * Archivo externo: futura pantalla de detalle de workout y ejercicios.
     * Clase / método: onCreate() y recarga posterior a completar o desmarcar.
     * Ubicación aproximada: carga del listado de ejercicios.
     *
     * Modificación necesaria:
     * Obtener idUser de SharedPreferences "SesionApp" e idWorkout de la navegación. Invocar
     * este método mediante lifecycleScope.launch y mostrar los elementos en el orden devuelto.
     * Las acciones de progreso deben usar los futuros métodos transaccionales de AppDatabase.
     *
     * Método de ROOM: getExercisesWithProgress(idUser, idWorkout).
     * Parámetros: usuario autenticado y workout seleccionado.
     * Resultado esperado: lista ordenada con descripción, tipo, tiempo y estado; puede estar vacía.
     * Gestión de errores: lista vacía significa ausencia funcional de ejercicios; relanzar
     * CancellationException y comunicar por separado las excepciones técnicas.
     * Objetivo: mostrar los ejercicios y el progreso individual del usuario.
     * Requisito de la rúbrica: ejercicios, estado, listas vacías, orden y corrutinas.
     */
    @Query(
        """
        SELECT e.idExercise,
               we.idWorkout,
               we.orden,
               e.nombre,
               e.descripcion,
               e.tipo,
               e.tiempoEstimado,
               COALESCE(p.completado, 0) AS completado
        FROM t_workout_exercise AS we
        INNER JOIN t_exercise AS e
          ON e.idExercise = we.idExercise
        LEFT JOIN t_user_exercise_progress AS p
          ON p.idWorkout = we.idWorkout
         AND p.idExercise = we.idExercise
         AND p.idUser = :idUser
        WHERE we.idWorkout = :idWorkout
        ORDER BY we.orden
        """
    )
    suspend fun getExercisesWithProgress(
        idUser: Int,
        idWorkout: Int
    ): List<ExerciseProgressItem>

    /*
     * TODO INTEGRACIÓN ROOM
     *
     * Archivo externo: Workouts.kt
     * Clase / método: Workouts.onCreate(), carga y filtros del RecyclerView.
     * Ubicación aproximada: corrutina de consulta y listeners "Todos" / "Completados".
     *
     * Modificación necesaria:
     * Leer idUser de "SesionApp". Usar getWorkoutsProgress(idUser) para el listado completo y
     * getCompletedWorkoutsProgress(idUser) para el filtro de completados. Mostrar porcentaje,
     * recuentos, nivel y vídeo. Eliminar de la Activity la población duplicada de datos.
     *
     * Métodos de ROOM: getWorkoutsProgress(idUser), getCompletedWorkoutsProgress(idUser).
     * Parámetros: identificador del usuario autenticado.
     * Resultado esperado: lista ordenada con total, completados, porcentaje y estado; puede vaciarse.
     * Gestión de errores: tratar lista vacía como estado funcional, sesión ausente por separado y
     * excepciones de Room como errores técnicos; relanzar CancellationException.
     * Objetivo: mostrar y filtrar el progreso real e independiente de cada usuario.
     * Requisito de la rúbrica: workouts, completados, porcentaje, nivel, vídeo y listas vacías.
     */
    @Query(
        """
        SELECT w.idWorkout,
               w.nombre,
               w.descripcion,
               w.nivel,
               w.videoUrl,
               w.fotoUrl,
               COUNT(we.idExercise) AS totalEjercicios,
               COALESCE(SUM(CASE WHEN ep.completado = 1 THEN 1 ELSE 0 END), 0)
                   AS ejerciciosCompletados,
               CASE
                   WHEN COUNT(we.idExercise) = 0 THEN 0
                   ELSE CAST(
                       100 * SUM(CASE WHEN ep.completado = 1 THEN 1 ELSE 0 END)
                       / COUNT(we.idExercise)
                       AS INTEGER
                   )
               END AS porcentaje,
               COALESCE(MAX(wp.completado), 0) AS completado
        FROM t_workout AS w
        LEFT JOIN t_workout_exercise AS we
          ON we.idWorkout = w.idWorkout
        LEFT JOIN t_user_exercise_progress AS ep
          ON ep.idWorkout = we.idWorkout
         AND ep.idExercise = we.idExercise
         AND ep.idUser = :idUser
        LEFT JOIN t_user_workout_progress AS wp
          ON wp.idWorkout = w.idWorkout
         AND wp.idUser = :idUser
        GROUP BY w.idWorkout,
                 w.nombre,
                 w.descripcion,
                 w.nivel,
                 w.videoUrl,
                 w.fotoUrl
        ORDER BY w.nivel, w.nombre
        """
    )
    suspend fun getWorkoutsProgress(idUser: Int): List<WorkoutProgressSummary>

    @Query(
        """
        SELECT w.idWorkout,
               w.nombre,
               w.descripcion,
               w.nivel,
               w.videoUrl,
               w.fotoUrl,
               COUNT(we.idExercise) AS totalEjercicios,
               COALESCE(SUM(CASE WHEN ep.completado = 1 THEN 1 ELSE 0 END), 0)
                   AS ejerciciosCompletados,
               CASE
                   WHEN COUNT(we.idExercise) = 0 THEN 0
                   ELSE CAST(
                       100 * SUM(CASE WHEN ep.completado = 1 THEN 1 ELSE 0 END)
                       / COUNT(we.idExercise)
                       AS INTEGER
                   )
               END AS porcentaje,
               COALESCE(MAX(wp.completado), 0) AS completado
        FROM t_workout AS w
        LEFT JOIN t_workout_exercise AS we
          ON we.idWorkout = w.idWorkout
        LEFT JOIN t_user_exercise_progress AS ep
          ON ep.idWorkout = we.idWorkout
         AND ep.idExercise = we.idExercise
         AND ep.idUser = :idUser
        LEFT JOIN t_user_workout_progress AS wp
          ON wp.idWorkout = w.idWorkout
         AND wp.idUser = :idUser
        GROUP BY w.idWorkout,
                 w.nombre,
                 w.descripcion,
                 w.nivel,
                 w.videoUrl,
                 w.fotoUrl
        HAVING COALESCE(MAX(wp.completado), 0) = 1
        ORDER BY w.nivel, w.nombre
        """
    )
    suspend fun getCompletedWorkoutsProgress(idUser: Int): List<WorkoutProgressSummary>

    @Query(
        """
        SELECT COUNT(*)
        FROM t_user_exercise_progress
        WHERE idUser = :idUser
          AND idWorkout = :idWorkout
          AND completado = 1
        """
    )
    suspend fun countCompletedExercises(idUser: Int, idWorkout: Int): Int

    @Query("SELECT COUNT(*) FROM t_workout_exercise WHERE idWorkout = :idWorkout")
    suspend fun countExercises(idWorkout: Int): Int

    @Query(
        """
        SELECT COUNT(*) FROM t_user_workout_progress
        WHERE idUser = :idUser AND completado = 1
        """
    )
    suspend fun countCompletedWorkouts(idUser: Int): Int

    @Query(
        """
        SELECT idExercise FROM t_workout_exercise
        WHERE idWorkout = :idWorkout AND orden <= :orden
        ORDER BY orden
        """
    )
    suspend fun getExerciseIdsUpToOrder(idWorkout: Int, orden: Int): List<Int>

    @Query(
        """
        SELECT idExercise FROM t_workout_exercise
        WHERE idWorkout = :idWorkout AND orden >= :orden
        ORDER BY orden
        """
    )
    suspend fun getExerciseIdsFromOrder(idWorkout: Int, orden: Int): List<Int>

    @Query(
        """
        SELECT idExercise FROM t_workout_exercise
        WHERE idWorkout = :idWorkout
        ORDER BY orden
        """
    )
    suspend fun getAllExerciseIds(idWorkout: Int): List<Int>

    @Query(
        """
        DELETE FROM t_user_workout_progress
        WHERE idUser = :idUser AND idWorkout = :idWorkout
        """
    )
    suspend fun deleteWorkoutProgress(idUser: Int, idWorkout: Int): Int

    @Query(
        """
        DELETE FROM t_user_exercise_progress
        WHERE idUser = :idUser
          AND idWorkout = :idWorkout
          AND idExercise = :idExercise
        """
    )
    suspend fun deleteExerciseProgress(
        idUser: Int,
        idWorkout: Int,
        idExercise: Int
    ): Int
}
