@file:Suppress("unused")

package com.example.gymapp

import android.Manifest
import android.app.DatePickerDialog
import android.content.pm.PackageManager
import android.database.sqlite.SQLiteConstraintException
import android.graphics.Bitmap
import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.gymapp.data.AppDatabase
import com.example.gymapp.data.entity.User
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.Calendar
import java.util.Locale
import java.util.UUID

class Registro : AppCompatActivity() {

    private lateinit var imagenPerfil: ImageView
    private lateinit var botonRegistrar: Button
    private lateinit var solicitarPermisoCamara: ActivityResultLauncher<String>
    private lateinit var tomarFoto: ActivityResultLauncher<Void?>

    private var fotoPerfilPath: String = "NoAsignado"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_registro)

        imagenPerfil = findViewById(R.id.imgFotoPerfil)
        botonRegistrar = findViewById(R.id.btnRegistrar)

        val nombreUsuario = findViewById<EditText>(R.id.txtNombreUsuario)
        val nombre = findViewById<EditText>(R.id.txtNombre)
        val apellidos = findViewById<EditText>(R.id.txtApellidos)
        val fechaNacimiento = findViewById<EditText>(R.id.txtFechaNacimiento)
        val correo = findViewById<EditText>(R.id.txtCorreoRegistro)
        val contrasenia = findViewById<EditText>(R.id.txtContrasenaRegistro)
        val confirmarContrasenia =
            findViewById<EditText>(R.id.txtConfirmarContrasena)
        val botonAnadirFoto = findViewById<Button>(R.id.btnAnadirFoto)
        val inicioSesion = findViewById<TextView>(R.id.txtIniciarSesion)
        val volver = findViewById<Button>(R.id.btnVolver)

        tomarFoto = registerForActivityResult(
            ActivityResultContracts.TakePicturePreview()
        ) { bitmap ->
            if (bitmap == null) {
                Toast.makeText(this, "No se tomó ninguna foto", Toast.LENGTH_SHORT).show()
            } else {
                lifecycleScope.launch {
                    val ruta = withContext(Dispatchers.IO) {
                        guardarFoto(bitmap)
                    }

                    if (ruta != null) {
                        fotoPerfilPath = ruta
                        imagenPerfil.setImageBitmap(bitmap)
                        Toast.makeText(this@Registro, "Foto guardada", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(
                            this@Registro,
                            "No se pudo guardar la foto",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
        }

        solicitarPermisoCamara = registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { permisoConcedido ->
            if (permisoConcedido) {
                tomarFoto.launch(null)
            } else {
                Toast.makeText(
                    this,
                    "Sin permiso de cámara puedes continuar sin foto",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        botonAnadirFoto.setOnClickListener {
            abrirCamara()
        }

        fechaNacimiento.setOnClickListener {
            mostrarCalendario(fechaNacimiento)
        }

        botonRegistrar.setOnClickListener {
            val username = nombreUsuario.text.toString().trim()
            val nombreTexto = nombre.text.toString().trim()
            val apellidosTexto = apellidos.text.toString().trim()
            val fechaTexto = fechaNacimiento.text.toString().trim()
            val email = correo.text.toString().trim().lowercase(Locale.ROOT)

            // No se recorta la contraseña para conservar exactamente lo escrito.
            val password = contrasenia.text.toString()
            val confirmarPassword = confirmarContrasenia.text.toString()

            if (
                username.isBlank() ||
                nombreTexto.isBlank() ||
                apellidosTexto.isBlank() ||
                fechaTexto.isBlank() ||
                email.isBlank() ||
                password.isBlank() ||
                confirmarPassword.isBlank()
            ) {
                Toast.makeText(
                    this,
                    "Rellena todos los campos",
                    Toast.LENGTH_SHORT
                ).show()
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

            registrarUsuario(
                username = username,
                password = password,
                email = email,
                nombre = nombreTexto,
                apellidos = apellidosTexto,
                fechaNacimiento = fechaTexto,
                tipoUsuario = "cliente",
                correo = correo
            )
        }

        volver.setOnClickListener {
            finish()
        }

        inicioSesion.setOnClickListener {
            finish()
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { vista, insets ->
            val barrasSistema =
                insets.getInsets(WindowInsetsCompat.Type.systemBars())
            vista.setPadding(
                barrasSistema.left,
                barrasSistema.top,
                barrasSistema.right,
                barrasSistema.bottom
            )
            insets
        }
    }

    private fun abrirCamara() {
        val permisoConcedido = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED

        if (permisoConcedido) {
            tomarFoto.launch(null)
        } else {
            solicitarPermisoCamara.launch(Manifest.permission.CAMERA)
        }
    }

    private fun guardarFoto(bitmap: Bitmap): String? {
        return try {
            val carpetaFotos = File(filesDir, "fotos_perfil")

            if (!carpetaFotos.exists() && !carpetaFotos.mkdirs()) {
                return null
            }

            val archivo = File(
                carpetaFotos,
                "perfil_${UUID.randomUUID()}.jpg"
            )

            FileOutputStream(archivo).use { salida ->
                val guardada = bitmap.compress(
                    Bitmap.CompressFormat.JPEG,
                    90,
                    salida
                )
                if (!guardada) return null
            }

            archivo.absolutePath
        } catch (_: Exception) {
            null
        }
    }


    private fun registrarUsuario(
        username: String,
        password: String,
        email: String,
        nombre: String,
        apellidos: String,
        fechaNacimiento: String,
        tipoUsuario: String,
        correo: EditText
    ) {
        val userDao = AppDatabase.getDatabase(this).userDao()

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
                    nombre = nombre,
                    apellidos = apellidos,
                    fechaNacimiento = fechaNacimiento,
                    tipoUsuario = tipoUsuario,
                    nivel = "NoAsignado",
                    fotoUser = fotoPerfilPath
                )

                userDao.insertUser(nuevoUsuario)

                Toast.makeText(
                    this@Registro,
                    "Registro completado. Ya puedes iniciar sesión",
                    Toast.LENGTH_LONG
                ).show()

                finish()

                Toast.makeText(
                    this@Registro,
                    "Registro completado. Ya puedes iniciar sesión",
                    Toast.LENGTH_LONG
                ).show()

                finish()
            } catch (_: SQLiteConstraintException) {
                correo.error = "Ese correo ya está registrado"
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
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

    private fun mostrarCalendario(editText: EditText) {
        val calendario = Calendar.getInstance()
        val anio = calendario.get(Calendar.YEAR)
        val mes = calendario.get(Calendar.MONTH)
        val dia = calendario.get(Calendar.DAY_OF_MONTH)

        val dialogo = DatePickerDialog(
            this,
            { _, year, month, day ->
                val fechaFormateada = String.format(
                    Locale.getDefault(),
                    "%02d/%02d/%04d",
                    day,
                    month + 1,
                    year
                )
                editText.setText(fechaFormateada)
            },
            anio,
            mes,
            dia
        )

        dialogo.datePicker.maxDate = calendario.timeInMillis
        dialogo.show()
    }
}