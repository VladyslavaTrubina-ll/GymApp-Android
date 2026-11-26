package com.example.gymapp

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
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

        val etNombreUsuario = findViewById<EditText>(R.id.txtNombreUsuario)
        val etNombre = findViewById<EditText>(R.id.txtNombre)
        val etApellidos = findViewById<EditText>(R.id.txtApellidos)
        val etFechaNacimiento = findViewById<EditText>(R.id.txtFechaNacimiento)
        val etCorreo = findViewById<EditText>(R.id.txtCorreoRegistro)
        val etPassword = findViewById<EditText>(R.id.txtContrasenaRegistro)
        val etConfirmPassword = findViewById<EditText>(R.id.txtConfirmarContrasena)
        val btnRegistrar = findViewById<Button>(R.id.btnRegistrar)
        val txtIniciarSesion = findViewById<TextView>(R.id.txtIniciarSesion)

        // Botón de Registrar -> Guarda el usuario en Room y vuelve al Login
        btnRegistrar.setOnClickListener {
            val userName = etNombreUsuario.text.toString().trim()
            val nombre = etNombre.text.toString().trim()
            val apellidos = etApellidos.text.toString().trim()
            val fechaNacimiento = etFechaNacimiento.text.toString().trim()
            val email = etCorreo.text.toString().trim()
            val password = etPassword.text.toString().trim()
            val confirmPassword = etConfirmPassword.text.toString().trim()

            if (userName.isEmpty() || nombre.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Por favor completa los campos obligatorios", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password != confirmPassword) {
                Toast.makeText(this, "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Guardar en la base de datos Room usando una corrutina
            lifecycleScope.launch(Dispatchers.IO) {
                val db = AppDatabase.getDatabase(applicationContext)
                val userDao = db.userDao()

                // Verificar si ya existe una cuenta con este correo
                val existingUser = userDao.getUserByEmail(email)
                if (existingUser != null) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@Registro, "El correo ya está registrado", Toast.LENGTH_SHORT).show()
                    }
                    return@launch
                }

                // Crear objeto User con nivel inicial "Nivel 0"
                val newUser = User(
                    idUser = 0,
                    userName = userName,
                    password = password,
                    email = email,
                    nombre = nombre,
                    apellidos = apellidos,
                    fechaNacimiento = fechaNacimiento,
                    tipoUsuario = "Usuario",
                    nivel = "Nivel 0",
                    fotoUser = ""
                )

                userDao.insertUser(newUser)

                withContext(Dispatchers.Main) {
                    Toast.makeText(this@Registro, "¡Registro exitoso!", Toast.LENGTH_SHORT).show()
                    finish() // Cierra la pantalla de registro y regresa al Login
                }
            }
        }

        // Texto "¿Ya tienes cuenta? Inicia sesión" -> Vuelve al Login
        txtIniciarSesion.setOnClickListener {
            finish()
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}
