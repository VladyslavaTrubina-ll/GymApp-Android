package com.example.gymapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.gymapp.data.AppDatabase
import com.example.gymapp.data.ProgressUpdateResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class ExerciseDetail : AppCompatActivity() {

    private var idUser = -1
    private var idWorkout = -1
    private var idExercise = -1

    private lateinit var database: AppDatabase

    private lateinit var tvExerciseName: TextView
    private lateinit var tvExerciseDescription: TextView
    private lateinit var tvExerciseType: TextView
    private lateinit var tvExerciseTime: TextView
    private lateinit var tvExerciseStatus: TextView
    private lateinit var levelTextView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {


        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_exercise_detail)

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

        idUser = intent.getIntExtra("idUser", -1)
        if (idUser == -1) {
            idUser = getSharedPreferences("SesionApp", MODE_PRIVATE)
                .getInt("idUser", -1)
        }
        idWorkout = intent.getIntExtra("idWorkout", -1)
        idExercise = intent.getIntExtra("idExercise", -1)

        if (idUser == -1 || idWorkout == -1 || idExercise == -1) {
            Toast.makeText(
                this,
                "No se han recibido los datos del ejercicio",
                Toast.LENGTH_SHORT
            ).show()
            finish()
            return
        }

        database = AppDatabase.getDatabase(this)

        // Header: use the same header as WorkoutDetail.
        val header = findViewById<View>(R.id.header)
        val backArrow = header.findViewById<TextView>(R.id.backArrow)
        backArrow.visibility = View.VISIBLE
        backArrow.setOnClickListener { finish() }

        // Subheader.
        val subheader = findViewById<View>(R.id.subheader)
        subheader.findViewById<TextView>(R.id.nombrePantalla).text =
            "Detalle del Ejercicio"
        levelTextView = subheader.findViewById(R.id.userLevel)

        // Exercise details.
        tvExerciseName = findViewById(R.id.tvExerciseName)
        tvExerciseDescription = findViewById(R.id.tvExerciseDescription)
        tvExerciseType = findViewById(R.id.tvExerciseType)
        tvExerciseTime = findViewById(R.id.tvExerciseTime)
        tvExerciseStatus = findViewById(R.id.tvExerciseStatus)

        findViewById<com.google.android.material.button.MaterialButton>(
            R.id.btnCompleteExercise
        ).setOnClickListener {
            actualizarProgreso(completado = true)
        }

        findViewById<com.google.android.material.button.MaterialButton>(
            R.id.btnUnmarkExercise
        ).setOnClickListener {
            actualizarProgreso(completado = false)
        }

        // Footer: keep the same navigation destinations and Intent extras.
        val footer = findViewById<View>(R.id.footer)
        val btnNavWorkout = footer.findViewById<ImageButton>(R.id.btnNavWorkout)
        val btnNavProfile = footer.findViewById<ImageButton>(R.id.btnNavProfile)

        btnNavWorkout.setOnClickListener {
            val navigationIntent = Intent(this, Workouts::class.java).apply {
                putExtra("idUser", idUser)
            }
            startActivity(navigationIntent)
            finish()
        }

        btnNavProfile.setOnClickListener {
            val navigationIntent = Intent(this, Perfil::class.java).apply {
                putExtra("idUser", idUser)
                putExtra("idVentana", "MainActivity")
            }
            startActivity(navigationIntent)
        }

        cargarEjercicio()
    }

    private fun cargarEjercicio() {
        lifecycleScope.launch {
            try {
                val datos = withContext(Dispatchers.IO) {
                    val ejercicios = database.progressDao()
                        .getExercisesWithProgress(idUser, idWorkout)
                    val ejercicio = ejercicios.find { it.idExercise == idExercise }
                    val usuario = database.userDao().getUserById(idUser)
                    Pair(ejercicio, usuario?.nivel.orEmpty())
                }

                val ejercicio = datos.first
                if (ejercicio == null) {
                    Toast.makeText(
                        this@ExerciseDetail,
                        "No se ha encontrado el ejercicio en este workout",
                        Toast.LENGTH_SHORT
                    ).show()
                    finish()
                    return@launch
                }

                tvExerciseName.text = ejercicio.nombre
                tvExerciseDescription.text = ejercicio.descripcion
                tvExerciseType.text = ejercicio.tipo
                tvExerciseTime.text = "${ejercicio.tiempoEstimado} segundos"
                levelTextView.text = datos.second

                getSharedPreferences("SesionApp", MODE_PRIVATE)
                    .edit()
                    .putString("userLevel", datos.second)
                    .apply()

                mostrarEstado(ejercicio.completado)

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Toast.makeText(
                    this@ExerciseDetail,
                    "Error al cargar el ejercicio",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun actualizarProgreso(completado: Boolean) {
        lifecycleScope.launch {
            try {
                val resultado = withContext(Dispatchers.IO) {
                    database.setExerciseCompleted(
                        idUser = idUser,
                        idWorkout = idWorkout,
                        idExercise = idExercise,
                        completado = completado
                    )
                }

                when (resultado) {
                    ProgressUpdateResult.SUCCESS -> {
                        cargarEjercicio()
                        val mensaje = if (completado) {
                            "Ejercicio completado"
                        } else {
                            "Ejercicio desmarcado"
                        }
                        Toast.makeText(
                            this@ExerciseDetail,
                            mensaje,
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                    ProgressUpdateResult.USER_NOT_FOUND ->
                        mostrarError("No se ha encontrado el usuario")

                    ProgressUpdateResult.WORKOUT_NOT_FOUND ->
                        mostrarError("No se ha encontrado el workout")

                    ProgressUpdateResult.EXERCISE_NOT_FOUND ->
                        mostrarError("No se ha encontrado el ejercicio")

                    ProgressUpdateResult.NO_EXERCISES ->
                        mostrarError("El workout no tiene ejercicios")
                }

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                mostrarError("No se ha podido actualizar el progreso")
            }
        }
    }

    private fun mostrarEstado(completado: Boolean) {
        tvExerciseStatus.text = if (completado) {
            "Estado: Completado"
        } else {
            "Estado: Pendiente"
        }
    }

    private fun mostrarError(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
    }
}
