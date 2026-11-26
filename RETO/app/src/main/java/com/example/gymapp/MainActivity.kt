package com.example.gymapp

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.TextView
import android.widget.ToggleButton
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.room.withTransaction
import com.example.gymapp.data.entity.Exercise
import kotlinx.coroutines.Dispatchers
import com.example.gymapp.data.AppDatabase
import com.example.gymapp.data.dao.UserDao
import com.example.gymapp.data.entity.User
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException
import com.example.gymapp.data.dao.ExerciseDao
import com.example.gymapp.data.dao.WorkoutDao
import com.example.gymapp.data.entity.Workout

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Ocultamos el arrow back(para volver)
        val header = findViewById<View>(R.id.header)
        val titleTextView = header.findViewById<TextView>(R.id.backArrow)
        titleTextView.visibility = View.GONE // Oculta la flecha

        // Cambio de titulo en subheader
        val subheader = findViewById<View>(R.id.subheader)
        val screenTitleTextView = subheader.findViewById<TextView>(R.id.nombrePantalla)
        screenTitleTextView.text = getString(R.string.workouts)

        // Filtro Workouts - Listeners para ToggleButtons
        val toggleButtonAll = findViewById<ToggleButton>(R.id.toggleButton_all)
        val toggleButtonCompleted = findViewById<ToggleButton>(R.id.toggleButton_completed)

        toggleButtonAll.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                // Acción al activar "Todos"
            } else {
                // Acción al desactivar "Todos"
            }
        }

        toggleButtonCompleted.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                // Acción al activar "Completados"
            } else {
                // Acción al desactivar "Completados"
            }
        }
        cargarDatosPrueba();
    }

    private fun cargarDatosPrueba() {

        lifecycleScope.launch(Dispatchers.IO) {

            try {

                val db = AppDatabase.getDatabase(applicationContext)

                db.withTransaction {

                    insertarUsuariosPrueba(db.userDao())

                    insertarWorkoutsPrueba(
                        db.workoutDao(),
                        db.exerciseDao()
                    )
                }

                Log.d("ROOM", "Datos de prueba insertados correctamente")

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                Log.e("ROOM", "Error al insertar los datos", e)

            }
        }
    }

    private suspend fun insertarUsuariosPrueba(userDao: UserDao) {

        val usuarios = listOf(

            User(
                0,
                "usuario_inicial",
                "Test1234",
                "inicial@example.com",
                "Carlos",
                "García",
                "15/05/2002",
                "Usuario",
                "Nivel 0",
                ""
            ),

            User(
                0,
                "usuario_principiante",
                "Test1234",
                "principiante@example.com",
                "Laura",
                "Martínez",
                "20/08/1999",
                "Usuario",
                "Nivel 1",
                ""
            ),

            User(
                0,
                "usuario_intermedio",
                "Test1234",
                "intermedio@example.com",
                "Pedro",
                "Rodríguez",
                "10/03/1995",
                "Usuario",
                "Nivel 2",
                ""
            ),

            User(
                0,
                "usuario_avanzado",
                "Test1234",
                "avanzado@example.com",
                "Andrea",
                "Fernández",
                "12/06/1998",
                "Usuario",
                "Nivel 3",
                ""
            )
        )

        for (usuario in usuarios) {

            if (userDao.getUserByEmail(usuario.email) == null) {

                userDao.insertUser(usuario)

            }
        }
    }

    private suspend fun insertarWorkoutConEjercicios(

        workoutDao: WorkoutDao,
        exerciseDao: ExerciseDao,
        workout: Workout,
        ejercicios: List<Exercise>

    ) {

        val workoutsExistentes = workoutDao.getAllWorkouts()

        for (existente in workoutsExistentes) {

            if (existente.nombre == workout.nombre) {

                return

            }
        }

        // Insertamos el workout y recuperamos su ID

        val idWorkout = workoutDao.insertWorkout(workout).toInt()

        // Insertamos sus ejercicios

        for (ejercicio in ejercicios) {

            ejercicio.idWorkout = idWorkout

            exerciseDao.insertExercise(ejercicio)

        }
    }

    private suspend fun insertarWorkoutsPrueba(

        workoutDao: WorkoutDao,
        exerciseDao: ExerciseDao

    ) {

        // ==========================================
        // NIVEL 0 - MOVILIDAD MATINAL
        // ==========================================

        val workout1 = Workout(

            idWorkout = 0,
            nombre = "Movilidad matinal",
            descripcion = "Rutina suave para activar articulaciones al empezar el día.",
            nivel = "Nivel 0",
            videoUrl = "https://www.youtube.com/watch?v=mov001",
            fotoUrl = ""

        )

        val ejerciciosWorkout1 = listOf(

            // Ejercicio original de Firebase

            Exercise(
                0,
                1,
                "Círculos de cadera",
                "Gira la cadera en círculos amplios.",
                "Movilidad",
                90
            ),

            // Ejercicio original de Firebase

            Exercise(
                0,
                2,
                "Rotación de hombros",
                "Hombros hacia atrás con el brazo extendido.",
                "Movilidad",
                80
            ),

            // Ejercicio original de Firebase

            Exercise(
                0,
                3,
                "Gato-vaca",
                "Alterna la espalda arqueada y redondeada.",
                "Movilidad",
                120
            ),

            // Ejercicio adicional propuesto

            Exercise(
                0,
                4,
                "Rotación de tobillos",
                "Realiza círculos suaves con cada tobillo.",
                "Movilidad",
                90
            ),

            // Ejercicio adicional propuesto

            Exercise(
                0,
                5,
                "Rotación de tronco",
                "Gira suavemente el tronco hacia ambos lados.",
                "Movilidad",
                90
            )

        )

        insertarWorkoutConEjercicios(
            workoutDao,
            exerciseDao,
            workout1,
            ejerciciosWorkout1
        )




    }


}