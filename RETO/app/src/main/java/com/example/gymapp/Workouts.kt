package com.example.gymapp

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import android.widget.ToggleButton
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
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
import kotlinx.coroutines.withContext
import kotlin.coroutines.cancellation.CancellationException

class Workouts : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_workouts)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val baseDeDatos = AppDatabase.getDatabase(this)
        val workoutDAO = baseDeDatos.workoutDao()

        // Ocultamos el arrow back(para volver)
        val header = findViewById<View>(R.id.header)
        val titleTextView = header.findViewById<TextView>(R.id.backArrow)
        titleTextView.visibility = View.GONE // Oculta la flecha

        // Cambio de titulo en subheader
        val subheader = findViewById<View>(R.id.subheader)
        val screenTitleTextView = subheader.findViewById<TextView>(R.id.nombrePantalla)
        screenTitleTextView.text = getString(R.string.workouts)

        // Filtro Workouts - Listeners para botones "Todos" y "completados"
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

        // Configuración del RecyclerView
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerViewWorkouts)
        recyclerView.layoutManager = LinearLayoutManager(this)

        // Carga de workouts desde Room asegurando que los datos de prueba estén insertados primero
        lifecycleScope.launch(Dispatchers.IO) {
            // 1. Aseguramos insertar datos de prueba si la tabla está vacía
            val userDao = baseDeDatos.userDao()
            val exerciseDao = baseDeDatos.exerciseDao()
            
            baseDeDatos.withTransaction {
                insertarUsuariosPrueba(userDao)
                insertarWorkoutsPrueba(workoutDAO, exerciseDao)
            }

            // 2. Ahora consultamos directamente los workouts con su conteo en una sola consulta SQL
            val dbWorkouts = workoutDAO.getWorkoutsWithExerciseCount()
            
            // Mapeamos (transformamos) cada objeto al modelo de interfaz (Workout) que espera nuestro WorkoutAdapter
            val workoutList = dbWorkouts.map { item ->
                Workout(
                    title = item.nombre,
                    exercises = "${item.exerciseCount} Ejercicios",
                    level = item.nivel,
                    videoUrl = item.videoUrl
                )
            }

            // 3. Cambiamos al Hilo Principal (Main) para actualizar la UI de forma segura
            withContext(Dispatchers.Main) {
                val adapter = WorkoutAdapter(workoutList) { workout ->
                    if (workout.videoUrl.isNotEmpty()) {
                        try {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(workout.videoUrl))
                            startActivity(intent)
                        } catch (_: Exception) {
                            Toast.makeText(this@Workouts, "No se puede abrir el enlace", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Toast.makeText(this@Workouts, "No hay video disponible para ${workout.title}", Toast.LENGTH_SHORT).show()
                    }
                }
                recyclerView.adapter = adapter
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
        workout: com.example.gymapp.data.entity.Workout,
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

        // ==========================================
        // NIVEL 4 - RETO SPARTAN
        // ==========================================

        val workout13 = Workout(
            idWorkout = 0,
            nombre = "Reto Spartan",
            descripcion = "Circuito exigente de fuerza y resistencia.",
            nivel = "Nivel 4",
            videoUrl = "https://www.youtube.com/watch?v=spa401",
            fotoUrl = ""
        )

        val ejerciciosWorkout13 = listOf(
            Exercise(0, 1, "Burpees con flexión", "Burpee completo con flexión profunda.", "HIIT", 145),
            Exercise(0, 2, "Sentadilla búlgara", "Pie trasero elevado, baja controlado.", "Fuerza", 135),
            Exercise(0, 3, "Dominadas australianas", "Tira del cuerpo bajo una barra baja.", "Fuerza", 80),
            Exercise(0, 4, "Plancha con peso", "Plancha con mochila en la espalda.", "Core", 120)
        )

        insertarWorkoutConEjercicios(workoutDao, exerciseDao, workout13, ejerciciosWorkout13)

        // ==========================================
        // NIVEL 4 - RESISTENCIA TOTAL
        // ==========================================

        val workout14 = Workout(
            idWorkout = 0,
            nombre = "Resistencia total",
            descripcion = "Sesión larga para trabajar la resistencia.",
            nivel = "Nivel 4",
            videoUrl = "https://www.youtube.com/watch?v=res402",
            fotoUrl = ""
        )

        val ejerciciosWorkout14 = listOf(
            Exercise(0, 1, "Carrera en el sitio", "Ritmo sostenido de carrera.", "Cardio", 360),
            Exercise(0, 2, "Circuito de piernas", "Sentadilla, zancada y salto encadenados.", "Fuerza", 270),
            Exercise(0, 3, "Circuito de core", "Plancha, bicicleta y superman encadenados.", "Core", 160)
        )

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
        insertarWorkoutConEjercicios(workoutDao, exerciseDao, workout14, ejerciciosWorkout14)
    }
}
