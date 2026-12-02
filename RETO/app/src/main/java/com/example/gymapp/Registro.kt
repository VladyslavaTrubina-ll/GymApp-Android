package com.example.gymapp

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.util.Patterns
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
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale

class Registro : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_registro)

        //val imgRegistro = findViewById<ImageView>(R.id.imgFotoPerfil)
        //val AnadirFoto = findViewById<Button>(R.id.btnAnadirFoto)
        val nombreUsuario = findViewById<EditText>(R.id.txtNombreUsuario)
        val usuario = findViewById<EditText>(R.id.txtNombre)
        val apellidos = findViewById<EditText>(R.id.txtApellidos)
        val fechaNacimiento = findViewById<EditText>(R.id.txtFechaNacimiento)
        val correo = findViewById<EditText>(R.id.txtCorreoRegistro)
        val contrasenia = findViewById<EditText>(R.id.txtContrasenaRegistro)
        val confirmarContrasenia = findViewById<EditText>(R.id.txtConfirmarContrasena)
        val botonRegistrar = findViewById<Button>(R.id.btnRegistrar)
        val inicioSesion = findViewById<TextView>(R.id.txtIniciarSesion)
        val volver = findViewById<Button>(R.id.btnVolver)

        botonRegistrar.setOnClickListener {
            val userDao = AppDatabase.getDatabase(this).userDao()

            val username = nombreUsuario.text.toString().trim()
            val nombreTexto = usuario.text.toString().trim()
            val apellidosTexto = apellidos.text.toString().trim()
            val fechaTexto = fechaNacimiento.text.toString().trim()
            val email = correo.text.toString().trim().lowercase(Locale.ROOT)
            val password = contrasenia.text.toString().trim()
            val confirmarPassword = confirmarContrasenia.text.toString().trim()

            if (username.isEmpty() || nombreTexto.isEmpty() || apellidosTexto.isEmpty() || fechaTexto.isEmpty() || email.isEmpty() || password.isEmpty() || confirmarPassword.isEmpty()) {
                Toast.makeText(this, "Rellena todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                correo.error = "Introduce un correo válido"
                return@setOnClickListener
            }

            if (password != confirmarPassword) {
                confirmarContrasenia.error = "Las contraseñas no coinciden"
                return@setOnClickListener
            }

            botonRegistrar.isEnabled = false

            lifecycleScope.launch {
                try {
                    if (userDao.getUserByEmail(email) != null) {
                        correo.error = "Ese correo ya está registrado"
                        return@launch
                    }

                    val nuevoUsuario = User(
                        idUser = 0,
                        userName = username,
                        password = password,
                        email = email,
                        nombre = nombreTexto,
                        apellidos = apellidosTexto,
                        fechaNacimiento = fechaTexto,
                        tipoUsuario = "cliente",
                        nivel = "NoAsignado",
                        fotoUser = "NoAsignado"
                    )

                    userDao.insertUser(nuevoUsuario)

                    Toast.makeText(
                        this@Registro,
                        "Registro completado. Ya puedes iniciar sesión",
                        Toast.LENGTH_LONG
                    ).show()

                    finish()
                } catch (e: Exception) {
                    Toast.makeText(
                        this@Registro,
                        "No se pudo guardar el usuario en la base de datos",
                        Toast.LENGTH_LONG
                    ).show()
                } finally {
                    botonRegistrar.isEnabled = true
                }
            }
        }

        fechaNacimiento.setOnClickListener {
            mostrarCalendario(fechaNacimiento)
        }

        volver.setOnClickListener {
            val intent = Intent(this, Login::class.java)
            startActivity(intent)
        }

        inicioSesion.setOnClickListener {
            val intent = Intent(this, Login::class.java)
            startActivity(intent)
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
    private fun mostrarCalendario(editText: EditText) {
        val calendario = Calendar.getInstance()
        val anio = calendario.get(Calendar.YEAR)
        val mes = calendario.get(Calendar.MONTH)
        val dia = calendario.get(Calendar.DAY_OF_MONTH)

        DatePickerDialog(this, { _, y, m, d ->
            val fechaFormateada = String.format(Locale.getDefault(), "%02d/%02d/%04d", d, m + 1, y)
            editText.setText(fechaFormateada)
        }, anio, mes, dia).show()
    }
}
