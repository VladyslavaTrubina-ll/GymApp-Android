package com.example.gymapp

import android.content.Intent
import android.graphics.drawable.AnimationDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.Toast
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

//    private suspend fun insertarWorkoutsPrueba(
//
//        workoutDao: WorkoutDao,
//        exerciseDao: ExerciseDao
//
//    ) {
//
//        // ==========================================
//        // NIVEL 0 - MOVILIDAD MATINAL
//        // ==========================================
//
//        val workout1 = Workout(
//
//            idWorkout = 0,
//            nombre = "Movilidad matinal",
//            descripcion = "Rutina suave para activar articulaciones al empezar el día.",
//            nivel = "Nivel 0",
//            videoUrl = "https://www.youtube.com/watch?v=mov001",
//            fotoUrl = ""
//
//        )
//
//        val ejerciciosWorkout1 = listOf(
//
//            // Ejercicio original de Firebase
//
//            Exercise(
//                0,
//                1,
//                "Círculos de cadera",
//                "Gira la cadera en círculos amplios.",
//                "Movilidad",
//                90
//            ),
//
//            // Ejercicio original de Firebase
//
//            Exercise(
//                0,
//                2,
//                "Rotación de hombros",
//                "Hombros hacia atrás con el brazo extendido.",
//                "Movilidad",
//                80
//            ),
//
//            // Ejercicio original de Firebase
//
//            Exercise(
//                0,
//                3,
//                "Gato-vaca",
//                "Alterna la espalda arqueada y redondeada.",
//                "Movilidad",
//                120
//            ),
//
//            // Ejercicio adicional propuesto
//
//            Exercise(
//                0,
//                4,
//                "Rotación de tobillos",
//                "Realiza círculos suaves con cada tobillo.",
//                "Movilidad",
//                90
//            ),
//
//            // Ejercicio adicional propuesto
//
//            Exercise(
//                0,
//                5,
//                "Rotación de tronco",
//                "Gira suavemente el tronco hacia ambos lados.",
//                "Movilidad",
//                90
//            )
//
//        )
//
//        insertarWorkoutConEjercicios(
//            workoutDao,
//            exerciseDao,
//            workout1,
//            ejerciciosWorkout1
//        )
//
//    }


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
            Exercise(0, 1, "Círculos de cadera", "Gira la cadera en círculos amplios.", "Movilidad", 90),
            Exercise(0, 2, "Rotación de hombros", "Hombros hacia atrás con el brazo extendido.", "Movilidad", 80),
            Exercise(0, 3, "Gato-vaca", "Alterna la espalda arqueada y redondeada.", "Movilidad", 120),
            Exercise(0, 4, "Rotación de tobillos", "Realiza círculos suaves con cada tobillo.", "Movilidad", 90),
            Exercise(0, 5, "Rotación de tronco", "Gira suavemente el tronco hacia ambos lados.", "Movilidad", 90)
        )

        insertarWorkoutConEjercicios(workoutDao, exerciseDao, workout1, ejerciciosWorkout1)

        // ==========================================
        // NIVEL 0 - ESTIRAMIENTOS SUAVES
        // ==========================================

        val workout2 = Workout(
            idWorkout = 0,
            nombre = "Estiramientos suaves",
            descripcion = "Estiramientos globales para terminar el día.",
            nivel = "Nivel 0",
            videoUrl = "https://www.youtube.com/watch?v=est002",
            fotoUrl = ""
        )

        val ejerciciosWorkout2 = listOf(
            Exercise(0, 1, "Estiramiento de isquios", "Sentado, inclínate hacia los pies.", "Estiramientos", 80),
            Exercise(0, 2, "Estiramiento de pecho", "Brazos atrás con las manos entrelazadas.", "Estiramientos", 60),
            Exercise(0, 3, "Postura del niño", "Sentado sobre los talones, brazos al frente.", "Estiramientos", 90)
        )

        insertarWorkoutConEjercicios(workoutDao, exerciseDao, workout2, ejerciciosWorkout2)

        // ==========================================
        // NIVEL 0 - CAMINATA ACTIVA
        // ==========================================

        val workout3 = Workout(
            idWorkout = 0,
            nombre = "Caminata activa",
            descripcion = "Marcha en el sitio con cambios de ritmo.",
            nivel = "Nivel 0",
            videoUrl = "https://www.youtube.com/watch?v=cam003",
            fotoUrl = ""
        )

        val ejerciciosWorkout3 = listOf(
            Exercise(0, 1, "Marcha en el sitio", "Eleva las rodillas a ritmo moderado.", "Cardio", 180),
            Exercise(0, 2, "Marcha con brazos", "Marcha coordinando brazos arriba.", "Cardio", 90)
        )

        insertarWorkoutConEjercicios(workoutDao, exerciseDao, workout3, ejerciciosWorkout3)

        // ==========================================
        // NIVEL 1 - PILATES CORE
        // ==========================================

        val workout4 = Workout(
            idWorkout = 0,
            nombre = "Sesión de Pilates Core",
            descripcion = "Trabajo de zona media con control de la respiración.",
            nivel = "Nivel 1",
            videoUrl = "https://www.youtube.com/watch?v=pil101",
            fotoUrl = ""
        )

        val ejerciciosWorkout4 = listOf(
            Exercise(0, 1, "Plancha abdominal", "Mantén el cuerpo recto apoyado en antebrazos.", "Core", 137),
            Exercise(0, 2, "Puente de glúteos", "Eleva la cadera manteniendo la espalda alineada.", "Core", 55)
        )

        insertarWorkoutConEjercicios(workoutDao, exerciseDao, workout4, ejerciciosWorkout4)

        // ==========================================
        // NIVEL 1 - CARDIO SUAVE
        // ==========================================

        val workout5 = Workout(
            idWorkout = 0,
            nombre = "Cardio suave",
            descripcion = "Cardio de bajo impacto para ganar resistencia.",
            nivel = "Nivel 1",
            videoUrl = "https://www.youtube.com/watch?v=car102",
            fotoUrl = ""
        )

        val ejerciciosWorkout5 = listOf(
            Exercise(0, 1, "Paso lateral", "Desplázate de lado a lado con flexión de rodillas.", "Cardio", 120),
            Exercise(0, 2, "Talones al glúteo", "Lleva los talones hacia atrás alternando.", "Cardio", 70),
            Exercise(0, 3, "Escaladores lentos", "Rodillas al pecho en posición de plancha.", "Cardio", 60)
        )

        insertarWorkoutConEjercicios(workoutDao, exerciseDao, workout5, ejerciciosWorkout5)

        // ==========================================
        // NIVEL 1 - YOGA FLOW
        // ==========================================

        val workout6 = Workout(
            idWorkout = 0,
            nombre = "Yoga flow",
            descripcion = "Secuencia fluida de posturas básicas.",
            nivel = "Nivel 1",
            videoUrl = "https://www.youtube.com/watch?v=yog103",
            fotoUrl = ""
        )

        val ejerciciosWorkout6 = listOf(
            Exercise(0, 1, "Saludo al sol", "Secuencia completa enlazada.", "Yoga", 120),
            Exercise(0, 2, "Guerrero II", "Mantén la postura con las rodillas firmes.", "Yoga", 80),
            Exercise(0, 3, "Perro boca abajo", "Empuja el suelo con las manos.", "Yoga", 105)
        )

        insertarWorkoutConEjercicios(workoutDao, exerciseDao, workout6, ejerciciosWorkout6)

        // ==========================================
        // NIVEL 2 - FUERZA DE PIERNAS
        // ==========================================

        val workout7 = Workout(
            idWorkout = 0,
            nombre = "Fuerza de piernas",
            descripcion = "Sentadillas y zancadas para tren inferior.",
            nivel = "Nivel 2",
            videoUrl = "https://www.youtube.com/watch?v=pie201",
            fotoUrl = ""
        )

        val ejerciciosWorkout7 = listOf(
            Exercise(0, 1, "Sentadilla", "Baja hasta 90° con la espalda recta.", "Fuerza", 130),
            Exercise(0, 2, "Zancada alterna", "Alterna las piernas dando un paso largo.", "Fuerza", 80),
            Exercise(0, 3, "Elevación de talones", "De pie, sube y baja sobre las puntas.", "Fuerza", 60)
        )

        insertarWorkoutConEjercicios(workoutDao, exerciseDao, workout7, ejerciciosWorkout7)

        // ==========================================
        // NIVEL 2 - TREN SUPERIOR
        // ==========================================

        val workout8 = Workout(
            idWorkout = 0,
            nombre = "Tren superior",
            descripcion = "Flexiones y remos para pecho, espalda y brazos.",
            nivel = "Nivel 2",
            videoUrl = "https://www.youtube.com/watch?v=sup202",
            fotoUrl = ""
        )

        val ejerciciosWorkout8 = listOf(
            Exercise(0, 1, "Flexiones", "Cuerpo recto, baja el pecho al suelo.", "Fuerza", 100),
            Exercise(0, 2, "Remo con mochila", "Tira de la mochila hacia la cadera.", "Fuerza", 80),
            Exercise(0, 3, "Fondos de tríceps", "Apoyado en una silla, baja y sube.", "Fuerza", 60)
        )

        insertarWorkoutConEjercicios(workoutDao, exerciseDao, workout8, ejerciciosWorkout8)

        // ==========================================
        // NIVEL 2 - CORE AVANZADO
        // ==========================================

        val workout9 = Workout(
            idWorkout = 0,
            nombre = "Core avanzado",
            descripcion = "Plancha dinámica y abdominales con control.",
            nivel = "Nivel 2",
            videoUrl = "https://www.youtube.com/watch?v=cor203",
            fotoUrl = ""
        )

        val ejerciciosWorkout9 = listOf(
            Exercise(0, 1, "Plancha lateral", "Apoya un antebrazo y eleva la cadera.", "Core", 115),
            Exercise(0, 2, "Bicicleta abdominal", "Codo a rodilla contraria.", "Core", 80),
            Exercise(0, 3, "Superman", "Eleva brazos y piernas tumbado boca abajo.", "Core", 60)
        )

        insertarWorkoutConEjercicios(workoutDao, exerciseDao, workout9, ejerciciosWorkout9)

        // ==========================================
        // NIVEL 3 - HIIT EXPRESS
        // ==========================================

        val workout10 = Workout(
            idWorkout = 0,
            nombre = "HIIT Express",
            descripcion = "Intervalos de alta intensidad en poco tiempo.",
            nivel = "Nivel 3",
            videoUrl = "https://www.youtube.com/watch?v=hit301",
            fotoUrl = ""
        )

        val ejerciciosWorkout10 = listOf(
            Exercise(0, 1, "Burpees", "Salto, flexión y vuelta a la posición inicial.", "HIIT", 115),
            Exercise(0, 2, "Mountain climbers", "Lleva las rodillas al pecho alternando.", "HIIT", 90),
            Exercise(0, 3, "Saltos de tijera", "Salta abriendo y cerrando piernas y brazos.", "HIIT", 60)
        )

        insertarWorkoutConEjercicios(workoutDao, exerciseDao, workout10, ejerciciosWorkout10)

        // ==========================================
        // NIVEL 3 - CARDIO INTENSO
        // ==========================================

        val workout11 = Workout(
            idWorkout = 0,
            nombre = "Cardio intenso",
            descripcion = "Series largas de cardio a alta intensidad.",
            nivel = "Nivel 3",
            videoUrl = "https://www.youtube.com/watch?v=car302",
            fotoUrl = ""
        )

        val ejerciciosWorkout11 = listOf(
            Exercise(0, 1, "Saltos de cuerda", "Salta con una cuerda imaginaria.", "Cardio", 180),
            Exercise(0, 2, "Sprint en el sitio", "Corre en el sitio a máxima velocidad.", "Cardio", 120),
            Exercise(0, 3, "Rodillas altas", "Eleva las rodillas a la altura de la cadera.", "Cardio", 80)
        )

        insertarWorkoutConEjercicios(workoutDao, exerciseDao, workout11, ejerciciosWorkout11)

        // ==========================================
        // NIVEL 3 - FUERZA COMPLETA
        // ==========================================

        val workout12 = Workout(
            idWorkout = 0,
            nombre = "Fuerza completa",
            descripcion = "Circuito de cuerpo entero con peso corporal.",
            nivel = "Nivel 3",
            videoUrl = "https://www.youtube.com/watch?v=fue303",
            fotoUrl = ""
        )

        val ejerciciosWorkout12 = listOf(
            Exercise(0, 1, "Sentadilla con salto", "Sentadilla explosiva con salto.", "Fuerza", 120),
            Exercise(0, 2, "Flexiones diamante", "Manos juntas bajo el pecho.", "Fuerza", 70),
            Exercise(0, 3, "Zancada con salto", "Cambio de pierna en el aire.", "Fuerza", 80),
            Exercise(0, 4, "Plancha con toque de hombro", "Plancha alternando toques de hombro.", "Core", 90)
        )

        insertarWorkoutConEjercicios(workoutDao, exerciseDao, workout12, ejerciciosWorkout12)





        //FOOTER
        // 1. Encontramos el footer completo por su ID
        val footer = findViewById<View>(R.id.footer)

        // 2. Encontramos los botones dentro del footer
        val btnNavWorkout = footer.findViewById<android.widget.ImageButton>(R.id.btnNavWorkout)
        val btnNavProfile = footer.findViewById<android.widget.ImageButton>(R.id.btnNavProfile)

        // 3. Configurar clic en el botón de Workout (foto3)
        btnNavWorkout.setOnClickListener {
            // Como ya estamos en Workouts, podemos mostrar un mensaje o recargar
            Toast.makeText(this, "Ya estás en Workouts", Toast.LENGTH_SHORT).show()
        }

        // 4. Configurar clic en el botón de Perfil (foto4)
        btnNavProfile.setOnClickListener {
            // Aquí abrimos la pantalla de Perfil
            val intent = Intent(this, Perfil::class.java)
            startActivity(intent)
        }
    }
}