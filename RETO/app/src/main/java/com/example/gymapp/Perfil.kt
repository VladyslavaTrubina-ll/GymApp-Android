package com.example.gymapp

import android.app.DatePickerDialog
import android.Manifest
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.EditText
import java.util.Locale
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.example.gymapp.data.AppDatabase
import kotlinx.coroutines.launch
import androidx.core.os.LocaleListCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.io.File
import java.io.FileOutputStream
import java.util.Calendar

class Perfil : AppCompatActivity() {

    private var idUsuarioActivo: Int = -1
    private var rutaFotoActual: String = ""

    //Abre la cámara y pone la foto tomada en el círculo de perfil
    private val abrirCamara = registerForActivityResult(ActivityResultContracts.TakePicturePreview()) { foto ->
        if (foto != null) {
            findViewById<ImageView>(R.id.fotoPerfil).setImageBitmap(foto)
            val carpeta = File(filesDir, "fotos_usuarios").apply {
                mkdirs()

            }
            val archivo = File(carpeta, "perfil_$idUsuarioActivo.jpg")
            FileOutputStream(archivo).use {
                foto.compress(Bitmap.CompressFormat.JPEG, 90, it)
            }
            rutaFotoActual = archivo.absolutePath
        }
    }

    //nOS PIDE permiso de cámara y tenemos tres opciones: no aceptar, aceptar solo por esta vez o aceptar definitivo
    private val pedirPermiso = registerForActivityResult(ActivityResultContracts.RequestPermission()) { aceptado ->
        if (aceptado) {
            abrirCamara.launch(null)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_perfil)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        //guardamos todas las variables que necesitamos
        val fotoPerfil = findViewById<ImageView>(R.id.fotoPerfil)
        val tvNombreCompleto = findViewById<TextView>(R.id.nombreUsuario)
        val txtUsuario = findViewById<EditText>(R.id.txtUsuario)
        val txtNivel = findViewById<EditText>(R.id.txtNivel)
        val txtNombre = findViewById<EditText>(R.id.txtNombre)
        val txtApellidos = findViewById<EditText>(R.id.txtApellidos)
        val txtEmail = findViewById<EditText>(R.id.txtEmail)
        val txtFecNac = findViewById<EditText>(R.id.txtFecNac)
        val txtContrasena = findViewById<EditText>(R.id.txtContrasena)
        val txtConfirmarContrasena = findViewById<EditText>(R.id.txtConfirmarContrasena)

        // botón volver , cierra perfil y regresa a la pantalla anterior sin necesidad de id
        findViewById<TextView>(R.id.backArrow).setOnClickListener {
            finish()
        }

        //Hacemos foto con la cámara
        findViewById<FloatingActionButton>(R.id.btnAñadirFoto).setOnClickListener {
            pedirPermiso.launch(Manifest.permission.CAMERA)
        }

        // Ocultamos el icono de perfil en esta pantalla
        val header = findViewById<View>(R.id.header)
        header?.findViewById<ImageButton>(R.id.btnPerfilHeader)?.visibility = View.GONE

        //
        val idIntent = intent.getIntExtra("idUser", -1)
        val idPrefs = getSharedPreferences("SesionApp", MODE_PRIVATE).getInt("idUser", -1)
        val idUser: Int

        if (idIntent != -1) {
            idUser = idIntent
        } else {
            idUser = idPrefs
        }

        idUsuarioActivo = idUser
        val userDao = AppDatabase.getDatabase(this).userDao()

        // Carga de datos
        if (idUser != -1) {
            lifecycleScope.launch {
                userDao.getUserById(idUser)?.let { u ->
                    tvNombreCompleto.text = "${u.nombre} ${u.apellidos}"
                    txtUsuario.setText(u.userName)
                    txtNivel.setText(u.nivel)
                    txtNombre.setText(u.nombre)
                    txtApellidos.setText(u.apellidos)
                    txtEmail.setText(u.email)
                    txtFecNac.setText(u.fechaNacimiento)
                    txtContrasena.setText(u.password)
                    txtConfirmarContrasena.setText(u.password)
                    rutaFotoActual = u.fotoUser
                    if (rutaFotoActual.isNotEmpty() && File(rutaFotoActual).exists()) {
                        fotoPerfil.setImageBitmap(BitmapFactory.decodeFile(rutaFotoActual))
                    }
                }
            }
        }


        // fecNacimiento
        txtFecNac.setOnClickListener {
            mostrarCalendario(txtFecNac)
        }


        //GUARDAR CAMBIOSs
        findViewById<Button>(R.id.btnGuardarCambios).setOnClickListener {
            if (idUser == -1) {
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val otroUsuario = userDao.getUserByUsername(txtUsuario.text.toString().trim())
                if (otroUsuario != null && otroUsuario.idUser != idUser) {
                    txtUsuario.error = "El usuario ya existe"
                    return@launch
                }

                val otroCorreo = userDao.getUserByEmail(txtEmail.text.toString().trim())
                if (otroCorreo != null && otroCorreo.idUser != idUser) {
                    txtEmail.error = "El correo ya existe"
                    return@launch
                }

                if (txtContrasena.text.toString() != txtConfirmarContrasena.text.toString()) {
                    txtConfirmarContrasena.error = "Las contraseñas no coinciden"
                    return@launch
                }

                userDao.editUserPerfil(
                    idUser = idUser,
                    userName = txtUsuario.text.toString(),
                    nombre = txtNombre.text.toString(),
                    apellidos = txtApellidos.text.toString(),
                    fechaNacimiento = txtFecNac.text.toString(),
                    fotoUser = rutaFotoActual,
                    password = txtContrasena.text.toString(),

                )
                tvNombreCompleto.text = "${txtNombre.text} ${txtApellidos.text}"
                Toast.makeText(this@Perfil, "Guardado", Toast.LENGTH_SHORT).show()
                finish()
            }
        }

        //Botón cancelar
        findViewById<Button>(R.id.btnCancelar).setOnClickListener {
            recreate()
        }


        //Archivo interno que usaremos para las preferencias de tema e idioma
        val preferences = getSharedPreferences("AjustesApp", MODE_PRIVATE)

        //CAMBIADO DE TEMA
        val tvOpcionTema = findViewById<TextView>(R.id.tvOpcionTema)
        val opcionesTema = arrayOf("Claro", "Oscuro")

        val esOscuro = AppCompatDelegate.getDefaultNightMode() == AppCompatDelegate.MODE_NIGHT_YES
        tvOpcionTema.text = if (esOscuro) "Oscuro ❯" else "Claro ❯"

        tvOpcionTema.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Elige un tema")
                .setItems(opcionesTema) { _, i ->
                    val modo = if (i == 1) {
                        AppCompatDelegate.MODE_NIGHT_YES
                    } else {
                        AppCompatDelegate.MODE_NIGHT_NO
                    }

                    tvOpcionTema.text = "${opcionesTema[i]} ❯"
                    preferences.edit().putInt("tema", modo).apply()
                    AppCompatDelegate.setDefaultNightMode(modo)
                }
                .show()
        }

        //CAMBIADO DE IIDIOMA
        val tvOpcionIdioma = findViewById<TextView>(R.id.tvOpcionIdioma)
        val idiomas = arrayOf("Español", "English")
        val codigosIdioma = arrayOf("es", "en")

        val idiomaGuardado = preferences.getString("idioma", "es")
        tvOpcionIdioma.text = if (idiomaGuardado == "en") "English ❯" else "Español ❯"

        tvOpcionIdioma.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Elige un idioma")
                .setItems(idiomas) { _, i ->
                    val codigo = codigosIdioma[i]
                    tvOpcionIdioma.text = "${idiomas[i]} ❯"
                    preferences.edit().putString("idioma", codigo).apply()

                    //Aplica el nuevo idioma en toda la aplicación
                    val locales = LocaleListCompat.forLanguageTags(codigo)
                    AppCompatDelegate.setApplicationLocales(locales)
                }
                .show()
        }

        // FOOTER
        val footer = findViewById<View>(R.id.footer)
        val btnNavWorkout = footer.findViewById<android.widget.ImageButton>(R.id.btnNavWorkout)
        val btnNavProfile = footer.findViewById<android.widget.ImageButton>(R.id.btnNavProfile)

        btnNavWorkout.setOnClickListener {
            val intent = Intent(this, Workouts::class.java)
            startActivity(intent)
            finish()
        }

        btnNavProfile.setOnClickListener {
            Toast.makeText(this, "Ya estás en Perfil", Toast.LENGTH_SHORT).show()
        }
    }

    //Abre una ventana con el calendario para seleccionar una fecha y escribirla en el campo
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