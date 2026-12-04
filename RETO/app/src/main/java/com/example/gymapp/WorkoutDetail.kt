package com.example.gymapp

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.gymapp.data.AppDatabase
import kotlinx.coroutines.launch
import com.example.gymapp.data.entity.Exercise

/**
 * Actividad que muestra el detalle de un entrenamiento (Workout) seleccionado,
 * incluyendo su imagen representativa, la lista de ejercicios asociados,
 * opciones de búsqueda en tiempo real y botones para marcar o desmarcar todos los ejercicios.
 */
class WorkoutDetail : AppCompatActivity() {

    private var idUser: Int = -1
    private var idWorkout: Int = -1
    private lateinit var exerciseAdapter: ExerciseAdapter

    private lateinit var database: AppDatabase
    private lateinit var recyclerView: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_workout_detail)


        recyclerView = findViewById(R.id.recyclerViewExercises)
        recyclerView.layoutManager = LinearLayoutManager(this)

        // Configuración de inserciones Edge-to-Edge para barras del sistema
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )
            insets
        }

        // Recuperar idUser e idWorkout desde el Intent (con fallback a SharedPreferences)
        idUser = intent.getIntExtra("idUser", -1)
        if (idUser == -1) {
            idUser = getSharedPreferences("SesionApp", MODE_PRIVATE).getInt("idUser", -1)
        }
        idWorkout = intent.getIntExtra("idWorkout", -1)

        // Inicialización de la base de datos de Room y DAOs
        database = AppDatabase.getDatabase(this)
        val workoutDao = database.workoutDao()

        // Configuración del Header (flecha de retroceso y botón de perfil)
        val header = findViewById<View>(R.id.header)
        val backArrow = header.findViewById<TextView>(R.id.backArrow)
        backArrow.visibility = View.VISIBLE
        backArrow.setOnClickListener { finish() }

        // Cambio de titulo en subheader
        val subheader = findViewById<View>(R.id.subheader)

        val screenTitleTextView = subheader.findViewById<TextView>(R.id.nombrePantalla)
        screenTitleTextView.text = getString(R.string.ejercicios)

        val levelTextView = subheader.findViewById<TextView>(R.id.userLevel)

        val prefs = getSharedPreferences("SesionApp", MODE_PRIVATE)
        val userlevel = prefs.getString("userLevel", "") ?: ""

        if (userlevel.isNotEmpty()) {
            levelTextView.text = userlevel
        }
        // Vistas principales (Nombre del workout e imagen)
        val tvWorkoutName = findViewById<TextView>(R.id.tvWorkoutName)
        val initialWorkoutName = intent.getStringExtra("workoutName") ?: "Detalle del workout"
        tvWorkoutName.text = initialWorkoutName

        val imgWorkout = findViewById<ImageView>(R.id.imgWorkout)
        imgWorkout.setImageResource(getWorkoutImageResId("", initialWorkoutName))


        val searchExercise = findViewById<EditText>(R.id.etSearchExercise)
        val btnMarkAll = findViewById<Button>(R.id.btnMarkAll)
        val btnUnmarkAll = findViewById<Button>(R.id.btnUnmarkAll)

        // Carga de datos asíncrona mediante corrutinas de ciclo de vida
        lifecycleScope.launch {
            if (idWorkout == -1) {
                finish()
                return@launch
            }

            // Consultar los datos actualizados del workout en la base de datos (Room)
            val workoutEntity = workoutDao.getWorkoutById(idWorkout)
            if (workoutEntity != null) {
                tvWorkoutName.text = workoutEntity.nombre
                imgWorkout.setImageResource(getWorkoutImageResId(workoutEntity.fotoUrl, workoutEntity.nombre))
            }
        }

        searchExercise.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (::exerciseAdapter.isInitialized) {
                    exerciseAdapter.filter(s.toString())
                }
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        btnMarkAll.setOnClickListener {
            lifecycleScope.launch {
                database.setWorkoutCompleted(idUser, idWorkout, true)
                cargarEjercicios()
            }
        }

        btnUnmarkAll.setOnClickListener {
            lifecycleScope.launch {
                database.setWorkoutCompleted(idUser, idWorkout, false)
                cargarEjercicios()
            }
        }
        // Configuración del Footer (navegación inferior)
        val footer = findViewById<View>(R.id.footer)
        val btnNavWorkout = footer.findViewById<android.widget.ImageButton>(R.id.btnNavWorkout)
        val btnNavProfile = footer.findViewById<android.widget.ImageButton>(R.id.btnNavProfile)

        btnNavWorkout.setOnClickListener {
            val intent = Intent(this, Workouts::class.java)
            startActivity(intent)
            finish()
        }
        btnNavProfile.setOnClickListener {
            val intent = Intent(this, Perfil::class.java)
            startActivity(intent)
        }

    }

    /**
     * Resuelve el ID del recurso drawable (imagen PNG) según el campo fotoUrl del workout o su nombre.
     */
    private fun getWorkoutImageResId(fotoUrl: String, workoutName: String): Int {
        val cleanFotoUrl = fotoUrl.lowercase().replace(Regex("^[0-9]+_"), "")
        if (cleanFotoUrl.isNotEmpty()) {
            val resId = resources.getIdentifier(cleanFotoUrl, "drawable", packageName)
            if (resId != 0) return resId
        }

        val cleanName = workoutName.lowercase()
            .replace("á", "a")
            .replace("é", "e")
            .replace("í", "i")
            .replace("ó", "o")
            .replace("ú", "u")
            .replace("ñ", "n")

        val drawableName = when {
            cleanName.contains("movilidad") -> "movilidad_matinal"
            cleanName.contains("estiramientos") -> "estiramientos_suaves"
            cleanName.contains("caminata") -> "caminata_activa"
            cleanName.contains("pilates") -> "sesion_pilates_core"
            cleanName.contains("cardio suave") -> "cardio_suave"
            cleanName.contains("yoga") -> "yoga_flow"
            cleanName.contains("piernas") -> "fuerza_de_piernas"
            cleanName.contains("tren superior") -> "tren_superior"
            cleanName.contains("core avanzado") -> "core_avanzado"
            cleanName.contains("hiit") -> "hiit_express"
            cleanName.contains("cardio intenso") -> "cardio_intenso"
            cleanName.contains("fuerza completa") -> "fuerza_completa"
            cleanName.contains("spartan") -> "reto_spartan"
            cleanName.contains("resistencia total") -> "resistencia_total"
            else -> "movilidad_matinal"
        }

        val resId = resources.getIdentifier(drawableName, "drawable", packageName)
        if (resId != 0) return resId

        return R.mipmap.ic_launcher
    }

    private suspend fun cargarEjercicios() {
        val exercisesWithProgress = database.progressDao()
            .getExercisesWithProgress(idUser, idWorkout)

        val exercises = exercisesWithProgress.map { item ->
            Exercise(
                idExercise = item.idExercise,
                nombre = item.nombre,
                descripcion = item.descripcion,
                tipo = item.tipo,
                tiempoEstimado = item.tiempoEstimado
            )
        }

        val completedIds = exercisesWithProgress
            .filter { it.completado }
            .map { it.idExercise }
            .toSet()

        exerciseAdapter = ExerciseAdapter(exercises, { exercise ->
            val intent = Intent(this@WorkoutDetail, ExerciseDetail::class.java).apply {
                putExtra("idUser", idUser)
                putExtra("idWorkout", idWorkout)
                putExtra("idExercise", exercise.idExercise)
            }
            startActivity(intent)
        }, completedIds)

        recyclerView.adapter = exerciseAdapter
    }

    override fun onResume() {
        super.onResume()

        if (idWorkout != -1 && ::recyclerView.isInitialized) {
            lifecycleScope.launch {
                cargarEjercicios()
            }
        }
    }
}

