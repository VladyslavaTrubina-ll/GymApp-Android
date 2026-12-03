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
import androidx.core.content.edit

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

        //ID recibido desde login (Intent o SharedPreferences)
        val idIntent = intent.getIntExtra("idUser", -1)
        val idPrefs = getSharedPreferences("SesionApp", MODE_PRIVATE).getInt("idUser", -1)
        val idUser = if (idIntent != -1) idIntent else idPrefs
        var tipoUsuario = ""
        //conexion a ROOM
        val baseDeDatos = AppDatabase.getDatabase(this)
        val workoutDAO = baseDeDatos.workoutDao()
        val userDao = baseDeDatos.userDao()

        val btnCrearWorkout = findViewById<ExtendedFloatingActionButton>(R.id.btnCrearWorkout)
        btnCrearWorkout.visibility = View.GONE

        // Mostramos la flecha de volver y configuramos su acción para regresar al Login
        val header = findViewById<View>(R.id.header)
        val titleTextView = header.findViewById<TextView>(R.id.backArrow)
        titleTextView.visibility = View.VISIBLE
        titleTextView.setOnClickListener {
            val intent = Intent(this, Login::class.java)
            startActivity(intent)
            finish()
        }

        // Cambio de titulo en subheader
        val subheader = findViewById<View>(R.id.subheader)
        val screenTitleTextView = subheader.findViewById<TextView>(R.id.nombrePantalla)
        screenTitleTextView.text = getString(R.string.workouts)
        val levelTextView = subheader.findViewById<TextView>(R.id.userLevel)
        val prefs = getSharedPreferences("SesionApp", MODE_PRIVATE)
        var userlevel = prefs.getString("userLevel", "") ?: ""
        if (userlevel.isNotEmpty()) {
            levelTextView.text = userlevel
        }

        irPerfil()

        // Configuración del RecyclerView y TextView de resultados
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerViewWorkouts)
        recyclerView.layoutManager = LinearLayoutManager(this)
        val tvResults = findViewById<TextView>(R.id.results)

        // Función para cargar los workouts (filtra por nivel o recupera todos si nivel es null)
        fun cargarWorkouts(nivel: String? = null) {
            lifecycleScope.launch(Dispatchers.IO) {

                //Se obtiene el tipo de usuario ("Entrenador" o "usuario") y nivel del usuario logeado si aún están vacíos
                if (tipoUsuario.isEmpty() || userlevel.isEmpty()) {
                    val user = userDao.getUserById(idUser)
                    if (tipoUsuario.isEmpty()) {
                        tipoUsuario = user?.tipoUsuario ?: ""
                    }
                    if (userlevel.isEmpty()) {
                        userlevel = user?.nivel ?: ""
                        prefs.edit { putString("userLevel", userlevel) }
                    }
                    withContext(Dispatchers.Main) {
                        levelTextView.text = userlevel
                        if (tipoUsuario.equals("Entrenador", ignoreCase = true)) {
                            btnCrearWorkout.visibility = View.VISIBLE
                        } else {
                            btnCrearWorkout.visibility = View.GONE
                        }
                    }
                }

                val dbWorkouts = if (nivel.isNullOrEmpty()) {
                    workoutDAO.getWorkoutsWithExerciseCount()
                } else {
                    workoutDAO.getWorkoutsByNivelWithExerciseCount(nivel)
                }

                val workoutList = dbWorkouts.map { item ->
                    Workout(
                        idWorkout = item.idWorkout,
                        title = item.nombre,
                        exercises = "${item.exerciseCount} Ejercicios",
                        level = item.nivel,
                        videoUrl = item.videoUrl
                    )
                }

                withContext(Dispatchers.Main) {
                    tvResults.text = "${workoutList.size} ${getString(R.string.numResults_txt)}"
                    val adapter = WorkoutAdapter(
                        workoutList = workoutList,
                        tipoUsuario = tipoUsuario,
                        onButtonClick = { workout ->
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
                        },
                        onEditClick = { workout ->
                            Toast.makeText(this@Workouts, "Editar: ${workout.title}", Toast.LENGTH_SHORT).show()
                        },
                        onDeleteClick = { workout ->
                            lifecycleScope.launch(Dispatchers.IO) {
                                val entityToDelete = workoutDAO.getAllWorkouts().find { it.idWorkout == workout.idWorkout }
                                if (entityToDelete != null) {
                                    workoutDAO.deleteWorkout(entityToDelete)
                                    withContext(Dispatchers.Main) {
                                        Toast.makeText(this@Workouts, "Workout borrado", Toast.LENGTH_SHORT).show()
                                        cargarWorkouts()
                                    }
                                }
                            }
                        },
                        onItemClick = { workout ->
                            val intent = Intent(this@Workouts, WorkoutDetail::class.java).apply {
                                putExtra("idUser", idUser)
                                putExtra("idWorkout", workout.idWorkout)
                                putExtra("workoutName", workout.title)
                                putExtra("tipoUsuario", tipoUsuario)
                            }
                            startActivity(intent)
                        }
                    )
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
