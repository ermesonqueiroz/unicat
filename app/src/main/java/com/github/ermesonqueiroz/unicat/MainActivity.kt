package com.github.ermesonqueiroz.unicat

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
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
    private lateinit var progressBar: ProgressBar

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
        progressBar = findViewById(R.id.progressBar)

        btnEntrar.setOnClickListener {
            handleLogin()
        }

        tvEsqueceuSenha.setOnClickListener {
            startActivity(Intent(this, RecuperacaoSenhaActivity::class.java))
        }

        tvCriarConta.setOnClickListener {
            startActivity(Intent(this, CreateAccountActivity::class.java))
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

        setLoading(true)
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener {
                if (it.isSuccessful) {
                    navigateAuthenticatedUser(it.result.user!!.uid)
                    return@addOnCompleteListener
                }

                setLoading(false)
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
        startActivity(Intent(this, AdminActivity::class.java))
        finish()
    }

    private fun navigateAuthenticatedUser(uid: String) {
        firestore.collection("users")
            .document(uid)
            .get()
            .addOnSuccessListener { document ->
                // If document doesn't exist, we don't block the user.
                // We default to CUSTOMER role so they can at least use the app.
                val roleString = document.getString("role")
                val userRole = if (roleString != null) {
                    UserRole.fromValue(roleString) ?: UserRole.CUSTOMER
                } else {
                    UserRole.CUSTOMER
                }
                
                val isAdmin = userRole == UserRole.ADMIN

                if (isAdmin) {
                    navigateToAdmin()
                } else {
                    navigateToUser()
                }
            }
            .addOnFailureListener { e ->
                // Even if Firestore fails (network/permissions), we still try to let the user in
                // as a standard CUSTOMER instead of crashing or blocking.
                Log.e("MainActivity", "Firestore error: ${e.message}")
                navigateToUser()
            }
    }

    private fun setLoading(loading: Boolean) {
        if (loading) {
            btnEntrar.isEnabled = false
            btnEntrar.text = ""
            progressBar.visibility = View.VISIBLE
        } else {
            btnEntrar.isEnabled = true
            btnEntrar.text = "Entrar"
            progressBar.visibility = View.GONE
        }
    }
}
