package com.github.ermesonqueiroz.unicat

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class CreateAccountActivity : AppCompatActivity() {

    private lateinit var etName: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var etConfirmPassword: EditText
    private lateinit var btnRegister: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var tvLogin: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_account)
        initViews()
    }

    private fun initViews() {
        etName = findViewById(R.id.etName)
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        etConfirmPassword = findViewById(R.id.etConfirmPassword)
        btnRegister = findViewById(R.id.btnRegister)
        progressBar = findViewById(R.id.progressBar)
        tvLogin = findViewById(R.id.tvLogin)

        btnRegister.setOnClickListener { validateAndRegister() }

        // Back to login
        tvLogin.setOnClickListener { finish() }
    }

    private fun validateAndRegister() {
        val name = etName.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()
        val confirmPassword = etConfirmPassword.text.toString().trim()

        if (name.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(this, getString(R.string.error_empty_fields), Toast.LENGTH_SHORT).show()
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.error = getString(R.string.error_invalid_email)
            etEmail.requestFocus()
            return
        }
        
        val passwordPattern = "^(?=.*[A-Z])(?=.*[0-9]).{8,}$".toRegex()
        if (!passwordPattern.matches(password)) {
            etPassword.error = getString(R.string.error_weak_password)
            etPassword.requestFocus()
            return
        }

        if (password != confirmPassword) {
            etConfirmPassword.error = getString(R.string.error_passwords_dont_match)
            etConfirmPassword.requestFocus()
            return
        }

        setLoading(true)
        // Simulation of registration (Actual registration logic should be implemented here)
        Toast.makeText(this, getString(R.string.success_registration, name), Toast.LENGTH_LONG).show()

        // After registration -> back to login
        startActivity(Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
        })
        finish()
    }

    private fun setLoading(loading: Boolean) {
        if (loading) {
            btnRegister.isEnabled = false
            btnRegister.text = ""
            progressBar.visibility = View.VISIBLE
        } else {
            btnRegister.isEnabled = true
            btnRegister.text = getString(R.string.register)
            progressBar.visibility = View.GONE
        }
    }
}
