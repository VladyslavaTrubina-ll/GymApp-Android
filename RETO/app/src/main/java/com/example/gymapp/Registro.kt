package com.example.gymapp

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import android.text.Html
import android.widget.Button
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

    // 1. Guardamos la vista de la imagen (ImageView)
    private lateinit var imgFotoPerfil: ImageView

    // 2. Preparamos el lanzador de la cámara para recibir la foto
    private val tomarFotoLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        // Si la foto se ha hecho correctamente
        if (bitmap != null) {
            // Mostramos la foto en el ImageView
            imgFotoPerfil.setImageBitmap(bitmap)
            Toast.makeText(this, "¡Foto tomada con éxito!", Toast.LENGTH_SHORT).show()
        } else {
            // Si el usuario cancela o hay un error
            Toast.makeText(this, "No se pudo tomar la foto", Toast.LENGTH_SHORT).show()
        }
    }

    // 3. Lanzador para solicitar el permiso de la cámara en tiempo de ejecución (Runtime Permission)
    private val requestCameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            // Si el usuario acepta el permiso, abrimos la cámara
            tomarFotoLauncher.launch(null)
        } else {
            Toast.makeText(this, "Se requiere permiso de cámara para tomar la foto", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_registro)

        // 1. Buscamos el ImageView en el diseño por su ID
        imgFotoPerfil = findViewById(R.id.imgFotoPerfil)

        // 2. Buscamos el botón en el diseño por su ID
        val btnAnadirFoto = findViewById<Button>(R.id.btnAnadirFoto)

        // 3. Al pulsar el botón, verificamos permisos antes de abrir la cámara
        btnAnadirFoto.setOnClickListener {
            when {
                ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED -> {
                    // El permiso ya fue concedido, abrimos la cámara
                    tomarFotoLauncher.launch(null)
                }
                else -> {
                    // Pedimos el permiso al usuario mediante ventana emergente
                    requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                }
            }
        }

        val etNombreUsuario = findViewById<EditText>(R.id.txtNombreUsuario)
        val etNombre = findViewById<EditText>(R.id.txtNombre)
        val etApellidos = findViewById<EditText>(R.id.txtApellidos)
        val etFechaNacimiento = findViewById<EditText>(R.id.txtFechaNacimiento)
        val etCorreo = findViewById<EditText>(R.id.txtCorreoRegistro)
        val etPassword = findViewById<EditText>(R.id.txtContrasenaRegistro)
        val etConfirmPassword = findViewById<EditText>(R.id.txtConfirmarContrasena)
        val btnRegistrar = findViewById<Button>(R.id.btnRegistrar)
        val txtIniciarSesion = findViewById<TextView>(R.id.txtIniciarSesion)

        // Estilizar el texto inferior "¿Ya tienes una cuenta? Inicia sesión"
        val loginText = "¿Ya tienes una cuenta? <b><font color='#0D3B66'>Inicia sesión</font></b>"
        txtIniciarSesion.text = Html.fromHtml(loginText, Html.FROM_HTML_MODE_LEGACY)

        // Formateador automático para la fecha de nacimiento (formato DD/MM/YYYY mientras se escribe)
        etFechaNacimiento.addTextChangedListener(object : android.text.TextWatcher {
            private var isFormatting = false

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: android.text.Editable?) {
                if (isFormatting) return
                isFormatting = true

                val cleanString = s.toString().replace("/", "")
                val formatted = StringBuilder()

                for (i in cleanString.indices) {
                    formatted.append(cleanString[i])
                    // Inserta una barra diagonal (/) automáticamente después del 2do y 4to dígito
                    if ((i == 1 || i == 3) && i < cleanString.length - 1) {
                        formatted.append("/")
                    }
                }

                s?.replace(0, s.length, formatted.toString())
                isFormatting = false
            }
        })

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

                // Document/User object creation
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
