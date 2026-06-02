package com.github.ermesonqueiroz.unicat

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class EditProfileActivity : AppCompatActivity() {

    private lateinit var etName: TextInputEditText
    private lateinit var btnSave: MaterialButton
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_profile)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        etName = findViewById(R.id.etEditName)
        btnSave = findViewById(R.id.btnSaveProfile)

        loadCurrentName()

        btnSave.setOnClickListener {
            saveProfile()
        }
    }

    private fun loadCurrentName() {
        val userId = auth.currentUser?.uid ?: return
        db.collection("users").document(userId).get()
            .addOnSuccessListener { document ->
                val name = document.getString("full_name")
                etName.setText(name)
            }
    }

    private fun saveProfile() {
        val newName = etName.text.toString().trim()
        val userId = auth.currentUser?.uid ?: return

        if (newName.isEmpty()) {
            etName.error = "O nome não pode estar vazio"
            return
        }

        btnSave.isEnabled = false
        btnSave.text = "Salvando..."

        db.collection("users").document(userId)
            .update("full_name", newName)
            .addOnSuccessListener {
                Toast.makeText(this, "Perfil atualizado com sucesso!", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Erro ao atualizar perfil", Toast.LENGTH_SHORT).show()
                btnSave.isEnabled = true
                btnSave.text = "Salvar Alterações"
            }
    }
}