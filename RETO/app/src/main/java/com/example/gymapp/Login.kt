package com.example.gymapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Switch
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
        val switchRol = findViewById<Switch>(R.id.switchClienteEntrenador)
        val btnAceptar = findViewById<Button>(R.id.btnAceptar)
        val btnRegistro = findViewById<Button>(R.id.btnRegistro)

        // Botón de Registro -> Abre la pantalla de Registro
        btnRegistro.setOnClickListener {
            val intent = Intent(this, Registro::class.java)
            startActivity(intent)
        }

        // Botón de Aceptar -> Valida usuario en la base de datos Room
        btnAceptar.setOnClickListener {
            val correo = etCorreo.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (correo.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Por favor llena todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Usamos AppDatabase en lugar de User.getDatabase
            lifecycleScope.launch(Dispatchers.IO) {
                val db = AppDatabase.getDatabase(applicationContext)
                val userDao = db.userDao()

                // Buscamos al usuario por correo
                val user = userDao.getUserByEmail(correo)

                withContext(Dispatchers.Main) {
                    if (user != null && user.password == password) {
                        Toast.makeText(this@Login, "¡Bienvenido, ${user.nombre}!", Toast.LENGTH_SHORT).show()
                        val intent = Intent(this@Login, MainActivity::class.java)
                        startActivity(intent)
                        finish()
                    } else {
                        Toast.makeText(this@Login, "Correo o contraseña incorrectos", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}
