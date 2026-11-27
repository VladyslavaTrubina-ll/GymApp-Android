package com.example.gymapp


import android.os.Bundle
import android.content.Intent
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat


class AcivityBase : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_acivity_base)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }


        //ESTO SE BORRARA PRONTO SOLO ES UNA PRUEBA PARA ACCESO AL PERFIL

        findViewById<Button>(R.id.btnPerfilMain).setOnClickListener {


            val intent = Intent(this, Perfil::class.java)
            intent.putExtra("idVentana", "Main")
            startActivity(intent)


        }




    }}
