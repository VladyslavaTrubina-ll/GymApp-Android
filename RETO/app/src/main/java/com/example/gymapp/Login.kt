package com.example.gymapp

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.content.res.ColorStateList
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.gymapp.data.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class Login : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)

        val etCorreo = findViewById<EditText>(R.id.txtCorreoLogin)
        val etPassword = findViewById<EditText>(R.id.txtContraseñaLogin)
        val cbRecuerdame = findViewById<CheckBox>(R.id.chBoxRecuerdame)
        val btnAceptar = findViewById<Button>(R.id.btnAceptar)
        val btnRegistro = findViewById<Button>(R.id.btnRegistro)

        val baseDeDatos = AppDatabase.getDatabase(this)
        val userDAO = baseDeDatos.userDao()

        //Apartado de Remember me
        val prefs = getSharedPreferences("GymAppPrefs", MODE_PRIVATE)
        val credencialesGuardadas = prefs.getString("correo recordado", null)

        if (credencialesGuardadas != null) {
            etCorreo.setText(credencialesGuardadas)
            cbRecuerdame.isChecked = true
        }

        //Apartado intents botones
        btnAceptar.setOnClickListener {
            val correo = etCorreo.toString().trim()
            val pass = etPassword.text.toString().trim()

            if (correo.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "rellena todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val usuario = userDAO.getUserByEmail(correo)

                if (usuario != null && usuario.password == pass) {
                    val esEntrenador = (correo == "entrenador@gym.com")
                    if (esEntrenador) {
                        Toast.makeText(this@Login, "Bienvenido entrenador", Toast.LENGTH_SHORT).show()
                        //val intent = Intent(this, )
                        //startActivity(intent)
                    } else {
                        Toast.makeText(this@Login, "Bienvenido cliente", Toast.LENGTH_SHORT).show()
                        val intent = Intent(this@Login, MainActivity::class.java)
                        startActivity(intent)
                    }
                    finish()
                } else {
                    Toast.makeText(this@Login, "Correo o contraseña incorrectos", Toast.LENGTH_SHORT).show()
                }
            }

            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
        }

        // Estado inicial al abrir la pantalla (Cliente por defecto)
        updateRoleLabels(switchRol.isChecked)

        // Listener para cambios en el switch
        switchRol.setOnCheckedChangeListener { _, isChecked ->
            updateRoleLabels(isChecked)
        }

        // Botón de Registro -> Abre la pantalla de Registro
        btnRegistro.setOnClickListener {
            val intent = Intent(this, Registro::class.java)
            startActivity(intent)
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}
