package com.example.gymapp.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.gymapp.data.entity.WorkoutExercise

@Dao
interface WorkoutExerciseDao {

    /*
     * TODO INTEGRACIÓN ROOM
     *
     * Archivo externo: LogoActivity.kt.
     * Clase / método: método que inserta cada workout junto con sus ejercicios iniciales.
     * Ubicación aproximada: después de obtener idWorkout y de insertar cada Exercise.
     *
     * Modificación necesaria:
     * No utilizar ejercicio.idWorkout como relación persistente, ya que es una propiedad
     * temporal ignorada por Room. Invocar la futura operación transaccional de AppDatabase que
     * insertará o reutilizará el ejercicio y creará WorkoutExercise con idWorkout, idExercise y
     * ejercicio.ordenInicial. No ejecutar ambas inserciones por separado desde la Activity.
     *
     * Método de ROOM relacionado: insertWorkoutExercise(workoutExercise), utilizado internamente
     * por la futura transacción de AppDatabase.
     * Parámetros: IDs existentes de workout y ejercicio, y orden dentro de ese workout.
     * Resultado esperado: Long de inserción; una relación duplicada o un orden ocupado falla.
     * Gestión de errores: tratar conflictos de PK, índice único o FK; relanzar
     * CancellationException y dejar que la transacción revierta todas las operaciones.
     * Objetivo: poblar la relación muchos-a-muchos sin eliminar ejercicios compartidos.
     * Requisito de la rúbrica: relaciones, población, integridad, transacciones y errores.
     */
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertWorkoutExercise(workoutExercise: WorkoutExercise): Long

    @Update
    suspend fun updateWorkoutExercise(workoutExercise: WorkoutExercise): Int

    @Delete
    suspend fun deleteWorkoutExercise(workoutExercise: WorkoutExercise): Int

    @Query(
        """
        SELECT * FROM t_workout_exercise
        WHERE idWorkout = :idWorkout
          AND idExercise = :idExercise
        """
    )
    suspend fun getWorkoutExercise(
        idWorkout: Int,
        idExercise: Int
    ): WorkoutExercise?

    @Query(
        """
        SELECT * FROM t_workout_exercise
        WHERE idWorkout = :idWorkout
        ORDER BY orden
        """
    )
    suspend fun getRelationsByWorkout(idWorkout: Int): List<WorkoutExercise>

    @Query(
        """
        SELECT * FROM t_workout_exercise
        WHERE idExercise = :idExercise
        ORDER BY idWorkout
        """
    )
    suspend fun getRelationsByExercise(idExercise: Int): List<WorkoutExercise>
}
