package com.example.gymapp

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.gymapp.data.AppDatabase
import kotlinx.coroutines.launch

/**
 * Actividad que muestra el detalle de un entrenamiento (Workout) seleccionado,
 * incluyendo su imagen representativa, la lista de ejercicios asociados,
 * opciones de búsqueda en tiempo real y botones para marcar o desmarcar todos los ejercicios.
 */
class WorkoutDetail : AppCompatActivity() {

    private var idUser: Int = -1
    private var idWorkout: Int = -1
    private lateinit var exerciseAdapter: ExerciseAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_workout_detail)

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
        val database = AppDatabase.getDatabase(this)
        val exerciseDao = database.exerciseDao()
        val workoutDao = database.workoutDao()

        // Configuración del Header (flecha de retroceso y botón de perfil)
        val header = findViewById<View>(R.id.header)
        val backArrow = header.findViewById<TextView>(R.id.backArrow)
        backArrow.visibility = View.VISIBLE
        backArrow.setOnClickListener { finish() }

        val btnPerfilHeader = header.findViewById<ImageButton>(R.id.btnPerfilHeader)
        btnPerfilHeader?.setOnClickListener {
            val intentPerfil = Intent(this, Perfil::class.java).apply {
                putExtra("idUser", idUser)
                putExtra("idVentana", "WorkoutDetail")
            }
            startActivity(intentPerfil)
        }

        // Configuración del Subheader (título de pantalla)
        val subheader = findViewById<View>(R.id.subheader)
        subheader.findViewById<TextView>(R.id.nombrePantalla).text = getString(R.string.workouts)

        // Vistas principales (Nombre del workout e imagen)
        val tvWorkoutName = findViewById<TextView>(R.id.tvWorkoutName)
        val initialWorkoutName = intent.getStringExtra("workoutName") ?: "Detalle del workout"
        tvWorkoutName.text = initialWorkoutName

        val imgWorkout = findViewById<ImageView>(R.id.imgWorkout)
        imgWorkout.setImageResource(getWorkoutImageResId("", initialWorkoutName))

        // Configuración del RecyclerView para la lista de ejercicios
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerViewExercises)
        recyclerView.layoutManager = LinearLayoutManager(this)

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

            // Obtener los ejercicios asociados a este workout y configurar el adaptador
            val exercises = exerciseDao.getExercisesByWorkout(idWorkout)
            exerciseAdapter = ExerciseAdapter(exercises)
            recyclerView.adapter = exerciseAdapter

            // Configurar el filtro de búsqueda de ejercicios en tiempo real
            searchExercise.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    exerciseAdapter.filter(s.toString())
                }
                override fun afterTextChanged(s: Editable?) {}
            })

            // Botón para marcar todos los ejercicios como completados
            btnMarkAll.setOnClickListener {
                exerciseAdapter.markAllCompleted()
            }

            // Botón para desmarcar todos los ejercicios
            btnUnmarkAll.setOnClickListener {
                exerciseAdapter.unmarkAll()
            }
        }

        // Configuración del Footer (navegación inferior)
        val footer = findViewById<View>(R.id.footer)
        footer.findViewById<View>(R.id.btnNavWorkout).setOnClickListener {
            Toast.makeText(this, "Ya estás en Workouts", Toast.LENGTH_SHORT).show()
        }
        footer.findViewById<View>(R.id.btnNavProfile).setOnClickListener {
            val intentPerfil = Intent(this, Perfil::class.java).apply {
                putExtra("idUser", idUser)
                putExtra("idVentana", "WorkoutDetail")
            }
            startActivity(intentPerfil)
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
}
