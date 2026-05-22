package com.github.ermesonqueiroz.unicat

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.github.ermesonqueiroz.unicat.domain.UserRole
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : AppCompatActivity() {
    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore

    private lateinit var etEmail: EditText
    private lateinit var etSenha: EditText
    private lateinit var btnEntrar: Button
    private lateinit var tvEsqueceuSenha: TextView
    private lateinit var tvCriarConta: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        etEmail = findViewById(R.id.etEmail)
        etSenha = findViewById(R.id.etSenha)
        btnEntrar = findViewById(R.id.btnEntrar)
        tvEsqueceuSenha = findViewById(R.id.tvEsqueceuSenha)
        tvCriarConta = findViewById(R.id.tvCriarConta)

        btnEntrar.setOnClickListener {
            handleLogin()
        }

        tvEsqueceuSenha.setOnClickListener {
            startActivity(Intent(this, RecuperacaoSenhaActivity::class.java))
        }

        tvCriarConta.setOnClickListener {
            startActivity(Intent(this, CriarContaActivity::class.java))
        }
    }

    override fun onStart() {
        super.onStart()

        val currentUser = auth.currentUser

        if (currentUser != null) {
            navigateAuthenticatedUser(currentUser.uid)
        }
    }

    private fun handleLogin() {
        val email = etEmail.text.toString().trim()
        val password = etSenha.text.toString().trim()

        if (email.isEmpty()) {
            etEmail.error = "Informe seu e-mail"
            etEmail.requestFocus()
            return
        }

        if (password.isEmpty()) {
            etSenha.error = "Informe sua senha"
            etSenha.requestFocus()
            return
        }

        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener {
                if (it.isSuccessful) {
                    navigateAuthenticatedUser(it.result.user!!.uid)
                    return@addOnCompleteListener
                }

                Toast.makeText(
                    this,
                    it.exception?.message ?: "Erro no login",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    private fun navigateToUser() {
        startActivity(Intent(this, UserActivity::class.java))
        finish()
    }

    private fun navigateToAdmin() {
        startActivity(Intent(this, AdminHomeActivity::class.java))
        finish()
    }

    private fun navigateAuthenticatedUser(uid: String) {
        firestore.collection("users")
            .document(uid)
            .get()
            .addOnSuccessListener {
                val userRole = UserRole.fromValue(it.getString("role")!!)!!
                val isAdmin = userRole == UserRole.ADMIN

                if (isAdmin) {
                    navigateToAdmin()
                    finish()
                    return@addOnSuccessListener
                }

                navigateToUser()
                finish()
            }
    }
}
