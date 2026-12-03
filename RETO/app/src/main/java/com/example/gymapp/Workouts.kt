package com.example.gymapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import android.widget.ImageButton
import android.widget.ToggleButton
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.gymapp.data.AppDatabase
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.core.net.toUri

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

        irPerfil()

        // Configuración del RecyclerView y TextView de resultados
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerViewWorkouts)
        recyclerView.layoutManager = LinearLayoutManager(this)
        val tvResults = findViewById<TextView>(R.id.results)

        // Función para cargar los workouts (filtra por nivel o recupera todos si nivel es null)
        fun cargarWorkouts(nivel: String? = null) {
            lifecycleScope.launch(Dispatchers.IO) {
                val dbWorkouts = if (nivel.isNullOrEmpty()) {
                    workoutDAO.getWorkoutsWithExerciseCount()
                } else {
                    workoutDAO.getWorkoutsByNivelWithExerciseCount(nivel)
                }

                val workoutList = dbWorkouts.map { item ->
                    Workout(
                        title = item.nombre,
                        exercises = "${item.exerciseCount} Ejercicios",
                        level = item.nivel,
                        videoUrl = item.videoUrl
                    )
                }

                withContext(Dispatchers.Main) {
                    tvResults.text = "${workoutList.size} ${getString(R.string.numResults_txt)}"
                    val adapter = WorkoutAdapter(workoutList) { workout ->
                        if (workout.videoUrl.isNotEmpty()) {
                            try {
                                val intent = Intent(Intent.ACTION_VIEW, workout.videoUrl.toUri())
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

        // Filtro Workouts - Listeners para botones "Todos" y "completados"
        val toggleButtonAll = findViewById<ToggleButton>(R.id.toggleButton_all)
        val toggleButtonCompleted = findViewById<ToggleButton>(R.id.toggleButton_completed)

        toggleButtonAll.setOnClickListener {
            toggleButtonCompleted.isChecked = false
            toggleButtonAll.isChecked = true
            cargarWorkouts()
        }

        toggleButtonCompleted.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                toggleButtonAll.isChecked = false
                // Acción al activar "Completados"
            }
        }

        // Listener único para los botones de nivel (Nivel 0, Nivel 1, Nivel 2, Nivel 3)
        val levelClickListener = View.OnClickListener { view ->
            val nivelSelected = when (view.id) {
                R.id.level0_button -> "Nivel 0"
                R.id.level1_button -> "Nivel 1"
                R.id.level2_button -> "Nivel 2"
                R.id.level3_button -> "Nivel 3"
                else -> null
            }
            cargarWorkouts(nivelSelected)
        }

        // Se asigna el listener a los botones de nivel (level0_button, level1_button, level2_button, level3_button)
        val levelButtons = listOf<View>(
            findViewById(R.id.level0_button),
            findViewById(R.id.level1_button),
            findViewById(R.id.level2_button),
            findViewById(R.id.level3_button)
        )
        levelButtons.forEach { it.setOnClickListener(levelClickListener) }

        // Variable local que indica el tipo de usuario (hardcoded por ahora, editable para probar)
        val tipoUsuario = intent.getStringExtra("tipoUsuario") ?: "Entrenador"
        val btnCrearWorkout = findViewById<ExtendedFloatingActionButton>(R.id.btnCrearWorkout)
        if (tipoUsuario == "Entrenador") {
            btnCrearWorkout.visibility = View.VISIBLE
        } else {
            btnCrearWorkout.visibility = View.GONE
        }

        // Carga inicial (Todos los workouts)
        cargarWorkouts()

        // FOOTER
        val footer = findViewById<View>(R.id.footer)
        val btnNavWorkout = footer.findViewById<android.widget.ImageButton>(R.id.btnNavWorkout)
        val btnNavProfile = footer.findViewById<android.widget.ImageButton>(R.id.btnNavProfile)

        btnNavWorkout.setOnClickListener {
            Toast.makeText(this, "Ya estás en Workouts", Toast.LENGTH_SHORT).show()
        }

        btnNavProfile.setOnClickListener {
            val intent = Intent(this, Perfil::class.java)
            startActivity(intent)
        }


    }

    private fun irPerfil() {
        val idUser = intent.getIntExtra("idUser", -1)
        val btnPerfil = findViewById<ImageButton>(R.id.btnPerfilHeader)

        btnPerfil?.setOnClickListener {
            val intentPerfil = Intent(this, Perfil::class.java).apply {
                putExtra("idUser", idUser)
                putExtra("idVentana", "MainActivity")
            }
            startActivity(intentPerfil)
        }
    }
}
