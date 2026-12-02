package com.example.gymapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import android.widget.ToggleButton
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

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

        // Lista de datos de prueba
        val sampleWorkouts = listOf(
            Workout("Full Body Workout", "12 Ejercicios", "• Nivel 1"),
            Workout("Upper Body Workout", "10 Ejercicios", "• Nivel 2"),
            Workout("Leg Day Workout", "8 Ejercicios", "• Nivel 3"),
            Workout("Cardio Burn", "15 Ejercicios", "• Nivel 0"),
            Workout("Abs & Core", "6 Ejercicios", "• Nivel 1")
        )

        // Asignación del Adapter
        val adapter = WorkoutAdapter(sampleWorkouts) { workout ->
            Toast.makeText(this, "Reproduciendo: ${workout.title}", Toast.LENGTH_SHORT).show()
        }
        recyclerView.adapter = adapter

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
