package com.example.gymapp

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.content.res.ColorStateList
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Switch
import android.widget.TextView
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
        val lblCliente = findViewById<TextView>(R.id.lblCliente)
        val lblEntrenador = findViewById<TextView>(R.id.lblEntrenador)
        val btnAceptar = findViewById<Button>(R.id.btnAceptar)
        val btnRegistro = findViewById<Button>(R.id.btnRegistro)

        // 1. Configuración de colores del Checkbox (Recuérdame): #0D3B66 al marcar, #7A7A7A desmarcado
        val cbStates = arrayOf(
            intArrayOf(android.R.attr.state_checked),
            intArrayOf(-android.R.attr.state_checked)
        )
        val cbColors = intArrayOf(
            Color.parseColor("#0D3B66"), // Checked (Dark Blue)
            Color.parseColor("#7A7A7A")  // Unchecked (Medium Gray)
        )
        cbRecuerdame.buttonTintList = ColorStateList(cbStates, cbColors)

        // 2. Configuración de colores del Switch (thumb y track)
        val switchStates = arrayOf(
            intArrayOf(android.R.attr.state_checked),
            intArrayOf(-android.R.attr.state_checked)
        )
        val thumbColors = intArrayOf(
            Color.parseColor("#0D3B66"), // Entrenador (checked - Dark Blue)
            Color.parseColor("#7A93AC")  // Cliente (unchecked - Light Slate Blue)
        )
        val trackColors = intArrayOf(
            Color.parseColor("#0D3B66"), // Entrenador (checked - Dark Blue)
            Color.parseColor("#4D7A93AC") // Cliente (unchecked - Semi-transparent Slate Blue)
        )
        switchRol.thumbTintList = ColorStateList(switchStates, thumbColors)
        switchRol.trackTintList = ColorStateList(switchStates, trackColors)

        // 3. Función para actualizar estilos y colores de las etiquetas de rol de forma dinámica
        val updateRoleLabels = { isEntrenador: Boolean ->
            if (isEntrenador) {
                // Entrenador activo -> #0D3B66, bold
                lblEntrenador.setTextColor(Color.parseColor("#0D3B66"))
                lblEntrenador.setTypeface(null, Typeface.BOLD)

                // Cliente inactivo -> #7A7A7A, normal
                lblCliente.setTextColor(Color.parseColor("#7A7A7A"))
                lblCliente.setTypeface(null, Typeface.NORMAL)
            } else {
                // Cliente activo -> #0D3B66, bold
                lblCliente.setTextColor(Color.parseColor("#0D3B66"))
                lblCliente.setTypeface(null, Typeface.BOLD)

                // Entrenador inactivo -> #7A7A7A, normal
                lblEntrenador.setTextColor(Color.parseColor("#7A7A7A"))
                lblEntrenador.setTypeface(null, Typeface.NORMAL)
            }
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

        // Botón de Aceptar -> Valida usuario en la base de datos Room
        btnAceptar.setOnClickListener {
            val correo = etCorreo.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (correo.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Por favor llena todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Usamos AppDatabase para verificar el usuario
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
