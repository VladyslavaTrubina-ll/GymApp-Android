package com.example.gymapp.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.gymapp.data.dao.ExerciseDao
import com.example.gymapp.data.dao.UserDao
import com.example.gymapp.data.dao.WorkoutDao
import com.example.gymapp.data.entity.Exercise
import com.example.gymapp.data.entity.User
import com.example.gymapp.data.entity.Workout
import androidx.room.withTransaction

@Database(
    entities = [
        User::class,
        Workout::class,
        Exercise::class
    ],
    version = 1,
    exportSchema = false
)

abstract class AppDatabase: RoomDatabase() {
    // Métodos para obtener los DAO

    abstract fun userDao(): UserDao

    abstract fun workoutDao(): WorkoutDao

    abstract fun exerciseDao(): ExerciseDao


    companion object {

        @Volatile
        private var INSTANCE: AppDatabase? = null


        fun getDatabase(context: Context): AppDatabase {

            synchronized(this) {

                if (INSTANCE == null) {

                    INSTANCE = Room.databaseBuilder(
                        context.applicationContext,
                        AppDatabase::class.java,
                        "gym_database"
                    ).build()

                }

                return INSTANCE!!
            }
        }
    }
}
