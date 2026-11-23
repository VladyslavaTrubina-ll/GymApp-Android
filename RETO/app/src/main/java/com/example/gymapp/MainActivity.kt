package com.example.gymapp

import android.os.Bundle
import android.view.View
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
        val titleTextView = header.findViewById<android.widget.TextView>(R.id.backArrow)
        titleTextView.visibility = View.GONE // Oculta la flecha

        // Cambio de titulo en subheader
        val subheader = findViewById<android.view.View>(R.id.subheader)
        val screenTitle_titleTextView = subheader.findViewById<android.widget.TextView>(R.id.nombrePantalla)
        screenTitle_titleTextView.text=getString(R.string.workouts)



    }
}