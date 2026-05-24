package com.example.myapplication

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class AdminCadastroGatoActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_cadastro_gato)

        val btnVoltar = findViewById<TextView>(R.id.btnVoltar)
        val areaFoto = findViewById<LinearLayout>(R.id.areaFoto)
        val etNome = findViewById<EditText>(R.id.etNome)
        val etLocalizacao = findViewById<EditText>(R.id.etLocalizacao)
        val etDescricao = findViewById<EditText>(R.id.etDescricao)
        val etCor = findViewById<EditText>(R.id.etCor)
        val switchCastrado = findViewById<Switch>(R.id.switchCastrado)
        val switchVacinado = findViewById<Switch>(R.id.switchVacinado)
        val btnSalvar = findViewById<Button>(R.id.btnSalvar)


        btnVoltar.setOnClickListener {
            finish()
        }


        areaFoto.setOnClickListener {
            Toast.makeText(this, "Upload de foto em breve!", Toast.LENGTH_SHORT).show()
        }


        btnSalvar.setOnClickListener {
            val nome = etNome.text.toString().trim()
            val localizacao = etLocalizacao.text.toString().trim()

            if (nome.isEmpty()) {
                etNome.error = "Informe o nome do gato"
                return@setOnClickListener
            }

            if (localizacao.isEmpty()) {
                etLocalizacao.error = "Informe a localização"
                return@setOnClickListener
            }

            val castrado = if (switchCastrado.isChecked) "Castrado" else "Não castrado"
            val vacinado = if (switchVacinado.isChecked) "Vacinado" else "Não vacinado"

            Toast.makeText(
                this,
                "$nome cadastrado! $castrado · $vacinado",
                Toast.LENGTH_LONG
            ).show()

            finish()
        }
    }
}