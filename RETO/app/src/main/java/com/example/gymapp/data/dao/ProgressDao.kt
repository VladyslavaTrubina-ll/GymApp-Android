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
