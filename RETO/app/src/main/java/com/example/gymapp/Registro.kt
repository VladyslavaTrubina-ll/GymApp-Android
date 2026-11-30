package com.example.gymapp

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import android.text.Html
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.gymapp.data.AppDatabase
import com.example.gymapp.data.entity.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class Registro : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_registro)

        val titulo = findViewById<>(R.id.txtRegistro)
        val imgRegistro = findViewById<>(R.id.imgFotoPerfil)
        val AnadirFoto = findViewById<>(R.id.btnAnadirFoto)
        val nombreUsuario = findViewById<>(R.id.txtNombreUsuario)
        val usuario = findViewById<>(R.id.txtNombre)
        val apellidos = findViewById<>(R.id.txtApellidos)
        val fechaNacimiento = findViewById<>(R.id.txtFechaNacimiento)
        val correo = findViewById<EditText>(R.id.txtCorreoRegistro)
        val contrasenia = findViewById<>(R.id.txtContrasenaRegistro)
        val confirmarContrasenia = findViewById<>(R.id.txtConfirmarContrasena)
        val botonRegistrar = findViewById<>(R.id.btnRegistrar)
        val inicioSesion = findViewById<>(R.id.txtIniciarSesion)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}
