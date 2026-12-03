package com.example.gymapp

import android.content.Intent
import android.graphics.drawable.AnimationDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.room.withTransaction
import com.example.gymapp.data.AppDatabase
import com.example.gymapp.data.dao.ExerciseDao
import com.example.gymapp.data.dao.UserDao
import com.example.gymapp.data.dao.WorkoutDao
import com.example.gymapp.data.entity.Exercise
import com.example.gymapp.data.entity.User
import com.example.gymapp.data.entity.Workout
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

/**
 * Pantalla de bienvenida (Splash Screen) que reproduce una animación por fotogramas
 * antes de redirigir automáticamente a la pantalla principal (MainActivity).
 */
class LogoActivity : AppCompatActivity() {

    // Variable para controlar la animación cuadro por cuadro (AnimationDrawable)
    private lateinit var logoAnimation: AnimationDrawable

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Vincula esta clase con su archivo de diseño XML
        setContentView(R.layout.activity_logo)

        // Obtiene la referencia del ImageView desde el diseño
        val imgLogo = findViewById<ImageView>(R.id.imgLogo)

        // Asigna el recurso XML con la lista de fotogramas (logo_animation.xml) como fondo
        imgLogo.setBackgroundResource(R.drawable.logo_animation)

        // Convierte (cast) el fondo asignado en un objeto AnimationDrawable para poder iniciarlo
        logoAnimation = imgLogo.background as AnimationDrawable

        lifecycleScope.launch {
            cargarDatosPrueba()
        }
    }

    /**
     * Se ejecuta cuando la ventana de la actividad gana o pierde el foco.
     * Nota para estudiantes: AnimationDrawable no puede iniciarse dentro de onCreate()
     * porque la vista aún no está completamente dibujada en pantalla.
     */
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)

        // Cuando la pantalla ya es visible y tiene el foco, se inicia la animación
        if (hasFocus) {
            logoAnimation.start()

            // Programa una tarea con retraso en el hilo principal (UI Thread).
            // Cálculo de tiempo: 5 fotogramas x 200 ms = 1000 ms (1 segundo) por ciclo.
            // Se configura un retraso de 1500 ms (1.5 segundos) antes de cambiar de pantalla.
            Handler(Looper.getMainLooper()).postDelayed({

                // Crea la intención (Intent) para abrir la pantalla de Login
                val intent = Intent(this, Login::class.java)
                startActivity(intent)

                // Cierra SplashActivity para evitar que el usuario vuelva a ella al pulsar "Atrás"
                finish()

            }, 2400)
        }
    }
    private suspend fun cargarDatosPrueba() {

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
                "usuario_entrenador",
                "Test1234",
                "entrenador@gym.com",
                "Andrea",
                "Fernández",
                "12/06/1998",
                "Entrenador",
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