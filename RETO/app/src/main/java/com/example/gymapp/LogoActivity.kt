package com.example.gymapp

import android.content.Intent
import android.graphics.drawable.AnimationDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity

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

                // Crea la intención (Intent) para abrir la pantalla principal
                val intent = Intent(this, MainActivity::class.java)
                startActivity(intent)

                // Cierra SplashActivity para evitar que el usuario vuelva a ella al pulsar "Atrás"
                finish()

            }, 2400)
        }
    }
}