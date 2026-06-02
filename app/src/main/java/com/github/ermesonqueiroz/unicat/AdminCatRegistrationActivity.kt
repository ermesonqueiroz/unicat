package com.github.ermesonqueiroz.unicat

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.switchmaterial.SwitchMaterial
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.appbar.MaterialToolbar
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.bumptech.glide.Glide
import com.github.ermesonqueiroz.unicat.domain.Cat
import java.io.ByteArrayOutputStream
import java.util.UUID

class AdminCatRegistrationActivity : AppCompatActivity() {

    private lateinit var imgPreview: ImageView
    private lateinit var layoutPlaceholder: LinearLayout
    private lateinit var editName: TextInputEditText
    private lateinit var editDescription: TextInputEditText
    private lateinit var switchNeutered: SwitchMaterial
    private lateinit var switchVaccinated: SwitchMaterial
    private lateinit var btnSave: MaterialButton

    private var imageBitmap: Bitmap? = null
    private var catToEdit: Cat? = null
    private val firestore = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance().reference

    private val takePictureLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val image = result.data?.extras?.get("data") as? Bitmap
            if (image != null) {
                imageBitmap = image
                imgPreview.setImageBitmap(image)
                imgPreview.visibility = View.VISIBLE
                layoutPlaceholder.visibility = View.GONE
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_cat_registration)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        imgPreview = findViewById(R.id.imgPreview)
        layoutPlaceholder = findViewById(R.id.layoutPlaceholder)
        editName = findViewById(R.id.editName)
        editDescription = findViewById(R.id.editDescription)
        switchNeutered = findViewById(R.id.switchNeutered)
        switchVaccinated = findViewById(R.id.switchVaccinated)
        btnSave = findViewById(R.id.btnSave)

        catToEdit = intent.getSerializableExtra("cat") as? Cat

        if (catToEdit != null) {
            toolbar.title = "Editar Gato"
            editName.setText(catToEdit!!.name)
            editDescription.setText(catToEdit!!.description)
            switchNeutered.isChecked = catToEdit!!.neutered
            switchVaccinated.isChecked = catToEdit!!.vaccinated
            btnSave.text = "Atualizar"

            if (catToEdit!!.photo_path.isNotEmpty()) {
                storage.child(catToEdit!!.photo_path).downloadUrl.addOnSuccessListener { uri ->
                    Glide.with(this)
                        .load(uri)
                        .placeholder(R.drawable.kitty)
                        .into(imgPreview)
                    imgPreview.visibility = View.VISIBLE
                    layoutPlaceholder.visibility = View.GONE
                }
            }
        }

        toolbar.setNavigationOnClickListener { finish() }

        findViewById<MaterialCardView>(R.id.layoutPhoto).setOnClickListener {
            val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            takePictureLauncher.launch(intent)
        }

        btnSave.setOnClickListener { saveCat() }
    }

    private fun saveCat() {
        val name = editName.text.toString().trim()
        val description = editDescription.text.toString().trim()

        if (name.isEmpty()) {
            editName.error = "Digite o nome do gato"
            return
        }

        if (imageBitmap == null && catToEdit == null) {
            Toast.makeText(this, "Por favor, adicione uma foto", Toast.LENGTH_SHORT).show()
            return
        }

        btnSave.isEnabled = false
        btnSave.text = if (catToEdit != null) "Atualizando..." else "Salvando..."

        if (imageBitmap != null) {
            uploadImage(name, description)
        } else {
            // Updating without changing image
            saveToFirestore(name, description, catToEdit!!.photo_path)
        }
    }

    private fun uploadImage(name: String, description: String) {
        val fileName = "cats/${UUID.randomUUID()}.jpg"
        val imageRef = storage.child(fileName)

        val baos = ByteArrayOutputStream()
        imageBitmap!!.compress(Bitmap.CompressFormat.JPEG, 90, baos)
        val data = baos.toByteArray()

        imageRef.putBytes(data)
            .addOnSuccessListener {
                saveToFirestore(name, description, fileName)
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Erro ao enviar imagem: ${e.message}", Toast.LENGTH_SHORT).show()
                btnSave.isEnabled = true
                btnSave.text = if (catToEdit != null) "Atualizar" else "Salvar"
            }
    }

    private fun saveToFirestore(name: String, description: String, photoPath: String) {
        val catMap = hashMapOf<String, Any>(
            "name" to name,
            "description" to description,
            "neutered" to switchNeutered.isChecked,
            "vaccinated" to switchVaccinated.isChecked,
            "photo_path" to photoPath
        )

        if (catToEdit != null) {
            firestore.collection("cats").document(catToEdit!!.id)
                .set(catMap)
                .addOnSuccessListener {
                    if (catToEdit != null) {
                        notifySponsorsOfStatusUpdate(catToEdit!!, name)
                    }
                    Toast.makeText(this, "Gato atualizado com sucesso!", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, "Erro ao atualizar gato: ${e.message}", Toast.LENGTH_SHORT).show()
                    btnSave.isEnabled = true
                    btnSave.text = "Atualizar"
                }
        } else {
            catMap["created_at"] = com.google.firebase.Timestamp.now()
            firestore.collection("cats")
                .add(catMap)
                .addOnSuccessListener {
                    notifyAllOfNewCat(name)
                    Toast.makeText(this, "Gato cadastrado com sucesso!", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, "Erro ao salvar gato: ${e.message}", Toast.LENGTH_SHORT).show()
                    btnSave.isEnabled = true
                    btnSave.text = "Salvar"
                }
        }
    }

    private fun notifyAllOfNewCat(catName: String) {
        firestore.collection("users").get().addOnSuccessListener { result ->
            for (doc in result) {
                val userId = doc.id
                val notification = hashMapOf(
                    "userId" to userId,
                    "title" to "Novo gato!",
                    "message" to "Um novo amiguinho foi cadastrado: $catName.",
                    "type" to "new_cat",
                    "timestamp" to com.google.firebase.Timestamp.now(),
                    "read" to false,
                    "icon" to "🐱"
                )
                firestore.collection("notifications").add(notification)
            }
        }
    }

    private fun notifySponsorsOfStatusUpdate(oldCat: Cat, newName: String) {
        // Sponsors are users who posted about this cat
        firestore.collection("posts")
            .whereEqualTo("cat_id", oldCat.id)
            .get()
            .addOnSuccessListener { result ->
                val userIds = result.mapNotNull { it.getString("user_id") }.distinct()
                for (userId in userIds) {
                    val notification = hashMapOf(
                        "userId" to userId,
                        "title" to "Atualização de saúde",
                        "message" to "$newName recebeu uma atualização de saúde (castração/vacina).",
                        "type" to "status_update",
                        "timestamp" to com.google.firebase.Timestamp.now(),
                        "read" to false,
                        "icon" to "🐾"
                    )
                    firestore.collection("notifications").add(notification)
                }
            }
    }
}