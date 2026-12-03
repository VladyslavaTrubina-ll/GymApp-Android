package com.example.gymapp.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.room.withTransaction
import com.example.gymapp.data.dao.ExerciseDao
import com.example.gymapp.data.dao.ProgressDao
import com.example.gymapp.data.dao.UserDao
import com.example.gymapp.data.dao.WorkoutDao
import com.example.gymapp.data.dao.WorkoutExerciseDao
import com.example.gymapp.data.entity.Exercise
import com.example.gymapp.data.entity.User
import com.example.gymapp.data.entity.UserExerciseProgress
import com.example.gymapp.data.entity.UserWorkoutProgress
import com.example.gymapp.data.entity.Workout
import com.example.gymapp.data.entity.WorkoutExercise
import androidx.sqlite.db.SupportSQLiteDatabase

enum class ProgressUpdateResult {
    SUCCESS,
    USER_NOT_FOUND,
    WORKOUT_NOT_FOUND,
    EXERCISE_NOT_FOUND,
    NO_EXERCISES
}

@Database(
    entities = [
        User::class,
        Workout::class,
        Exercise::class,
        WorkoutExercise::class,
        UserWorkoutProgress::class,
        UserExerciseProgress::class
    ],
    version = 2,
    exportSchema = false
)

abstract class AppDatabase: RoomDatabase() {
    // Métodos para obtener los DAO

    abstract fun userDao(): UserDao

    abstract fun workoutDao(): WorkoutDao

    abstract fun exerciseDao(): ExerciseDao

    abstract fun workoutExerciseDao(): WorkoutExerciseDao

    abstract fun progressDao(): ProgressDao

    /*
     * TODO INTEGRACIÓN ROOM
     *
     * Archivo externo: futura pantalla de detalle de workout.
     * Clase / método: listener de completar o desmarcar workout.
     * Ubicación aproximada: acción del usuario sobre el estado global del workout.
     *
     * Modificación necesaria:
     * Obtener idUser de SharedPreferences "SesionApp", calcular el nuevo nivel solo si existe
     * una regla funcional acordada e invocar este método desde lifecycleScope.launch. No hacer
     * upserts individuales desde la Activity. Tras SUCCESS, recargar listado y porcentaje.
     *
     * Método de ROOM: AppDatabase.setWorkoutCompleted(...).
     * Parámetros: idUser, idWorkout, estado deseado y nuevoNivel opcional.
     * Resultado esperado: SUCCESS o un estado funcional que identifica el registro ausente.
     * Gestión de errores: tratar USER_NOT_FOUND, WORKOUT_NOT_FOUND y NO_EXERCISES; relanzar
     * CancellationException y comunicar por separado cualquier excepción técnica.
     * Objetivo: actualizar workout, ejercicios y nivel de forma atómica.
     * Requisito de la rúbrica: completar/desmarcar workout, nivel y transacciones.
     */
    suspend fun setWorkoutCompleted(
        idUser: Int,
        idWorkout: Int,
        completado: Boolean,
        nuevoNivel: String? = null
    ): ProgressUpdateResult = withTransaction {
        val userDao = userDao()
        val workoutDao = workoutDao()
        val progressDao = progressDao()

        if (userDao.getUserById(idUser) == null) {
            return@withTransaction ProgressUpdateResult.USER_NOT_FOUND
        }

        if (workoutDao.getWorkoutById(idWorkout) == null) {
            return@withTransaction ProgressUpdateResult.WORKOUT_NOT_FOUND
        }

        val exerciseIds = progressDao.getAllExerciseIds(idWorkout)
        if (exerciseIds.isEmpty()) {
            return@withTransaction ProgressUpdateResult.NO_EXERCISES
        }

        exerciseIds.forEach { idExercise ->
            progressDao.upsertExerciseProgress(
                UserExerciseProgress(
                    idUser = idUser,
                    idWorkout = idWorkout,
                    idExercise = idExercise,
                    completado = completado
                )
            )
        }

        progressDao.upsertWorkoutProgress(
            UserWorkoutProgress(
                idUser = idUser,
                idWorkout = idWorkout,
                completado = completado
            )
        )

        if (nuevoNivel != null && userDao.updateUserLevel(idUser, nuevoNivel) == 0) {
            error("El usuario dejó de existir durante la actualización del nivel")
        }

        ProgressUpdateResult.SUCCESS
    }

    /*
     * TODO INTEGRACIÓN ROOM
     *
     * Archivo externo: futura pantalla de ejercicios.
     * Clase / método: listener de completar o desmarcar un ejercicio.
     * Ubicación aproximada: acción sobre el ejercicio seleccionado.
     *
     * Modificación necesaria:
     * Obtener idUser de "SesionApp", idWorkout de la pantalla e idExercise del elemento.
     * Invocar este método desde lifecycleScope.launch. Al completar se marcarán también los
     * anteriores del mismo workout; al desmarcar, los posteriores. Tras SUCCESS, recargar datos.
     *
     * Método de ROOM: AppDatabase.setExerciseCompleted(...).
     * Parámetros: idUser, idWorkout, idExercise, estado deseado y nuevoNivel opcional.
     * Resultado esperado: SUCCESS o un estado funcional de usuario, ejercicio o workout ausente.
     * Gestión de errores: comprobar el enum; relanzar CancellationException y no presentar una
     * excepción técnica como actualización correcta.
     * Objetivo: mantener ejercicios, workout y nivel coherentes dentro de una transacción.
     * Requisito de la rúbrica: completar/desmarcar ejercicio, anteriores/posteriores y nivel.
     */
    suspend fun setExerciseCompleted(
        idUser: Int,
        idWorkout: Int,
        idExercise: Int,
        completado: Boolean,
        nuevoNivel: String? = null
    ): ProgressUpdateResult = withTransaction {
        val userDao = userDao()
        val workoutDao = workoutDao()
        val exerciseDao = exerciseDao()
        val workoutExerciseDao = workoutExerciseDao()
        val progressDao = progressDao()

        if (userDao.getUserById(idUser) == null) {
            return@withTransaction ProgressUpdateResult.USER_NOT_FOUND
        }

        if (exerciseDao.getExerciseById(idExercise) == null) {
            return@withTransaction ProgressUpdateResult.EXERCISE_NOT_FOUND
        }

        if (workoutDao.getWorkoutById(idWorkout) == null) {
            return@withTransaction ProgressUpdateResult.WORKOUT_NOT_FOUND
        }

        val relation = workoutExerciseDao.getWorkoutExercise(idWorkout, idExercise)
            ?: return@withTransaction ProgressUpdateResult.EXERCISE_NOT_FOUND

        val affectedExerciseIds = if (completado) {
            progressDao.getExerciseIdsUpToOrder(idWorkout, relation.orden)
        } else {
            progressDao.getExerciseIdsFromOrder(idWorkout, relation.orden)
        }

        affectedExerciseIds.forEach { affectedId ->
            progressDao.upsertExerciseProgress(
                UserExerciseProgress(
                    idUser = idUser,
                    idWorkout = idWorkout,
                    idExercise = affectedId,
                    completado = completado
                )
            )
        }

        val totalExercises = progressDao.countExercises(idWorkout)
        val completedExercises = progressDao.countCompletedExercises(idUser, idWorkout)
        val workoutCompleted = totalExercises > 0 && completedExercises == totalExercises

        progressDao.upsertWorkoutProgress(
            UserWorkoutProgress(
                idUser = idUser,
                idWorkout = idWorkout,
                completado = workoutCompleted
            )
        )

        if (nuevoNivel != null && userDao.updateUserLevel(idUser, nuevoNivel) == 0) {
            error("El usuario dejó de existir durante la actualización del nivel")
        }

        ProgressUpdateResult.SUCCESS
    }

    /*
     * TODO INTEGRACIÓN ROOM
     *
     * Archivo externo: LogoActivity.kt y futura pantalla CRUD de ejercicios.
     * Clase / método: población inicial y acción de crear un ejercicio dentro de un workout.
     * Ubicación aproximada: donde actualmente se asigna ejercicio.idWorkout y se inserta.
     * Modificación necesaria: sustituir esas operaciones por una llamada a este método usando
     * ejercicio.ordenInicial. El ID temporal idWorkout de Exercise está ignorado por Room.
     * Método de ROOM: AppDatabase.insertExerciseInWorkout(exercise, idWorkout, orden).
     * Parámetros: definición validada, workout existente y orden libre dentro del workout.
     * Resultado esperado: ID del ejercicio insertado o null si el workout no existe.
     * Gestión de errores: conflictos de orden o restricciones se propagan y revierten ambas
     * inserciones; relanzar CancellationException desde la clase externa.
     * Objetivo: crear definición y asociación de forma atómica.
     * Requisito de la rúbrica: población, relación muchos-a-muchos, transacciones y errores.
     */
    suspend fun insertExerciseInWorkout(
        exercise: Exercise,
        idWorkout: Int,
        orden: Int
    ): Long? = withTransaction {
        if (workoutDao().getWorkoutById(idWorkout) == null) {
            return@withTransaction null
        }

        val idExercise = exerciseDao().insertExercise(exercise)
        workoutExerciseDao().insertWorkoutExercise(
            WorkoutExercise(
                idWorkout = idWorkout,
                idExercise = idExercise.toInt(),
                orden = orden
            )
        )
        idExercise
    }

    /*
     * TODO INTEGRACIÓN ROOM
     *
     * Archivo externo: futura pantalla CRUD de workouts o ejercicios.
     * Clase / método: acción de añadir a un workout un ejercicio ya existente.
     * Ubicación aproximada: confirmación del selector de ejercicios existentes.
     * Modificación necesaria: invocar este método en lifecycleScope.launch y comprobar el
     * Boolean. No volver a insertar la definición Exercise.
     * Método de ROOM: AppDatabase.attachExerciseToWorkout(idWorkout, idExercise, orden).
     * Parámetros: IDs existentes y orden libre dentro del workout.
     * Resultado esperado: true si se creó la asociación; false si falta workout o ejercicio.
     * Gestión de errores: asociación repetida u orden ocupado producen una excepción de
     * restricción; relanzar CancellationException y no comunicar éxito.
     * Objetivo: compartir ejercicios entre workouts sin duplicarlos.
     * Requisito de la rúbrica: CRUD, relaciones, integridad y gestión de errores.
     */
    suspend fun attachExerciseToWorkout(
        idWorkout: Int,
        idExercise: Int,
        orden: Int
    ): Boolean = withTransaction {
        if (workoutDao().getWorkoutById(idWorkout) == null) {
            return@withTransaction false
        }
        if (exerciseDao().getExerciseById(idExercise) == null) {
            return@withTransaction false
        }

        workoutExerciseDao().insertWorkoutExercise(
            WorkoutExercise(
                idWorkout = idWorkout,
                idExercise = idExercise,
                orden = orden
            )
        )
        true
    }

    /*
     * TODO INTEGRACIÓN ROOM
     *
     * Archivo externo: futura pantalla CRUD de workouts o ejercicios.
     * Clase / método: acción de retirar un ejercicio de un workout.
     * Ubicación aproximada: confirmación de eliminación dentro del workout.
     * Modificación necesaria: usar este método en lugar de ExerciseDao.deleteExercise cuando se
     * quiera conservar la definición compartida.
     * Método de ROOM: AppDatabase.detachExerciseFromWorkout(idWorkout, idExercise).
     * Parámetros: IDs de la asociación que se desea retirar.
     * Resultado esperado: true si se eliminó; false si la asociación no existía.
     * Gestión de errores: las excepciones técnicas se propagan; el progreso contextual se elimina
     * por cascada y la definición Exercise permanece.
     * Objetivo: retirar pertenencia sin afectar a otros workouts.
     * Requisito de la rúbrica: CRUD, relaciones e integridad referencial.
     */
    suspend fun detachExerciseFromWorkout(
        idWorkout: Int,
        idExercise: Int
    ): Boolean = withTransaction {
        val relation = workoutExerciseDao().getWorkoutExercise(idWorkout, idExercise)
            ?: return@withTransaction false

        workoutExerciseDao().deleteWorkoutExercise(relation) > 0
    }


    companion object {

        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE UNIQUE INDEX IF NOT EXISTS index_t_user_email
                    ON t_user(email)
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE TEMP TABLE t_exercise_relation_backup AS
                    SELECT idWorkout,
                           idExercise,
                           ROW_NUMBER() OVER (
                               PARTITION BY idWorkout
                               ORDER BY idExercise
                           ) AS orden
                    FROM t_exercise
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE TABLE t_exercise_new (
                        idExercise INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        nombre TEXT NOT NULL,
                        descripcion TEXT NOT NULL,
                        tipo TEXT NOT NULL,
                        tiempoEstimado INTEGER NOT NULL
                    )
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    INSERT INTO t_exercise_new (
                        idExercise,
                        nombre,
                        descripcion,
                        tipo,
                        tiempoEstimado
                    )
                    SELECT idExercise,
                           nombre,
                           descripcion,
                           tipo,
                           tiempoEstimado
                    FROM t_exercise
                    """.trimIndent()
                )

                db.execSQL("DROP TABLE t_exercise")
                db.execSQL("ALTER TABLE t_exercise_new RENAME TO t_exercise")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS t_workout_exercise (
                        idWorkout INTEGER NOT NULL,
                        idExercise INTEGER NOT NULL,
                        orden INTEGER NOT NULL,
                        PRIMARY KEY(idWorkout, idExercise),
                        FOREIGN KEY(idWorkout) REFERENCES t_workout(idWorkout)
                            ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(idExercise) REFERENCES t_exercise(idExercise)
                            ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE INDEX index_t_workout_exercise_idExercise
                    ON t_workout_exercise(idExercise)
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE UNIQUE INDEX index_t_workout_exercise_idWorkout_orden
                    ON t_workout_exercise(idWorkout, orden)
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO t_workout_exercise (idWorkout, idExercise, orden)
                    SELECT idWorkout, idExercise, orden
                    FROM t_exercise_relation_backup
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE t_exercise_relation_backup")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS t_user_workout_progress (
                        idUser INTEGER NOT NULL,
                        idWorkout INTEGER NOT NULL,
                        completado INTEGER NOT NULL,
                        PRIMARY KEY(idUser, idWorkout),
                        FOREIGN KEY(idUser) REFERENCES t_user(idUser)
                            ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(idWorkout) REFERENCES t_workout(idWorkout)
                            ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE INDEX index_t_user_workout_progress_idUser
                    ON t_user_workout_progress(idUser)
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE INDEX index_t_user_workout_progress_idWorkout
                    ON t_user_workout_progress(idWorkout)
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS t_user_exercise_progress (
                        idUser INTEGER NOT NULL,
                        idWorkout INTEGER NOT NULL,
                        idExercise INTEGER NOT NULL,
                        completado INTEGER NOT NULL,
                        PRIMARY KEY(idUser, idWorkout, idExercise),
                        FOREIGN KEY(idUser) REFERENCES t_user(idUser)
                            ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(idWorkout, idExercise)
                            REFERENCES t_workout_exercise(idWorkout, idExercise)
                            ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE INDEX index_t_user_exercise_progress_idUser
                    ON t_user_exercise_progress(idUser)
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE INDEX index_t_user_exercise_progress_idWorkout_idExercise
                    ON t_user_exercise_progress(idWorkout, idExercise)
                    """.trimIndent()
                )
            }
        }

        /*
         * TODO INTEGRACIÓN ROOM
         *
         * Archivos externos: LogoActivity.kt y Workouts.kt.
         * Clase / método: LogoActivity.cargarDatosPrueba() y Workouts.onCreate().
         * Ubicación aproximada: bloques que insertan usuarios, workouts y ejercicios de prueba.
         *
         * Modificación necesaria:
         * Mantener una única población inicial. Eliminar la copia de Workouts.kt y hacer que la
         * función suspend de LogoActivity ejecute directamente la transacción, sin lanzar otro
         * lifecycleScope interno. Al insertar ejercicios, sustituir la asignación temporal de
         * idWorkout por insertExerciseInWorkout(ejercicio, idWorkout, ejercicio.ordenInicial).
         * No iniciar dos poblaciones concurrentes.
         *
         * Métodos de ROOM: getDatabase(context), withTransaction e insertExerciseInWorkout.
         * Parámetros: applicationContext, ejercicio, idWorkout real y ordenInicial.
         * Resultado esperado: datos insertados una sola vez antes de ser consultados.
         * Gestión de errores: relanzar CancellationException; registrar o comunicar las demás
         * excepciones sin continuar como si la población hubiera finalizado correctamente.
         * Objetivo: inicialización determinista, sin duplicados ni carreras.
         * Requisito de la rúbrica: población inicial, corrutinas, transacciones y errores.
         */
        fun getDatabase(context: Context): AppDatabase {

            synchronized(this) {

                if (INSTANCE == null) {

                    INSTANCE = Room.databaseBuilder(
                        context.applicationContext,
                        AppDatabase::class.java,
                        "gym_database"
                    )
                        .addMigrations(MIGRATION_1_2)
                        .build()

                }

                return INSTANCE!!
            }
        }
    }
}
