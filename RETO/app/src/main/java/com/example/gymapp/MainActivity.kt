package com.example.gymapp

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.ToggleButton
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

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

    }
}