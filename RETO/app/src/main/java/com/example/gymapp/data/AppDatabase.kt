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
