package com.github.ermesonqueiroz.unicat

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class BuscaActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_busca)

        // Voltar
        findViewById<TextView>(R.id.btnVoltar).setOnClickListener { finish() }

        // Abas de filtro
        val tabTodos    = findViewById<TextView>(R.id.tabTodos)
        val tabGatos    = findViewById<TextView>(R.id.tabGatos)
        val tabUsuarios = findViewById<TextView>(R.id.tabUsuarios)

        tabTodos.setOnClickListener {
            tabTodos.setBackgroundColor(0xFF1A56A0.toInt()); tabTodos.setTextColor(0xFFFFFFFF.toInt())
            tabGatos.setBackgroundColor(0xFFFFFFFF.toInt()); tabGatos.setTextColor(0xFF6B7280.toInt())
            tabUsuarios.setBackgroundColor(0xFFFFFFFF.toInt()); tabUsuarios.setTextColor(0xFF6B7280.toInt())
        }
        tabGatos.setOnClickListener {
            tabGatos.setBackgroundColor(0xFF1A56A0.toInt()); tabGatos.setTextColor(0xFFFFFFFF.toInt())
            tabTodos.setBackgroundColor(0xFFFFFFFF.toInt()); tabTodos.setTextColor(0xFF6B7280.toInt())
            tabUsuarios.setBackgroundColor(0xFFFFFFFF.toInt()); tabUsuarios.setTextColor(0xFF6B7280.toInt())
        }
        tabUsuarios.setOnClickListener {
            tabUsuarios.setBackgroundColor(0xFF1A56A0.toInt()); tabUsuarios.setTextColor(0xFFFFFFFF.toInt())
            tabTodos.setBackgroundColor(0xFFFFFFFF.toInt()); tabTodos.setTextColor(0xFF6B7280.toInt())
            tabGatos.setBackgroundColor(0xFFFFFFFF.toInt()); tabGatos.setTextColor(0xFF6B7280.toInt())
        }


        val etBusca = findViewById<android.widget.EditText>(R.id.etBusca)
        val itemMingau = findViewById<android.view.View>(R.id.itemMingau)
        val itemPretinha = findViewById<android.view.View>(R.id.itemPretinha)
        val itemTigrao = findViewById<android.view.View>(R.id.itemTigrao)

        etBusca.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val busca = s.toString().lowercase()
                itemMingau.visibility = if ("mingau".contains(busca)) android.view.View.VISIBLE else android.view.View.GONE
                itemPretinha.visibility = if ("pretinha".contains(busca)) android.view.View.VISIBLE else android.view.View.GONE
                itemTigrao.visibility = if ("tigrão".contains(busca)) android.view.View.VISIBLE else android.view.View.GONE
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })

        // Resultados → PerfilGatoActivity
        val goToGato = Intent(this, PerfilGatoActivity::class.java)
        findViewById<android.view.View>(R.id.itemMingau).setOnClickListener   { startActivity(goToGato) }
        findViewById<android.view.View>(R.id.itemPretinha).setOnClickListener { startActivity(goToGato) }
        findViewById<android.view.View>(R.id.itemTigrao).setOnClickListener   { startActivity(goToGato) }

        // Bottom nav
        NavigationUtils.setupBottomNavigation(this)
    }
}
