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
import java.io.ByteArrayOutputStream
import java.util.UUID

class AdminCadastroGatoActivity : AppCompatActivity() {

    private lateinit var imgPreview: ImageView
    private lateinit var layoutPlaceholder: LinearLayout
    private lateinit var editName: TextInputEditText
    private lateinit var editDescription: TextInputEditText
    private lateinit var editColor: TextInputEditText
    private lateinit var switchNeutered: SwitchMaterial
    private lateinit var switchVaccinated: SwitchMaterial
    private lateinit var btnSave: MaterialButton

    private var imageBitmap: Bitmap? = null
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
        setContentView(R.layout.activity_admin_cadastro_gato)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        imgPreview = findViewById(R.id.imgPreview)
        layoutPlaceholder = findViewById(R.id.layoutPlaceholder)
        editName = findViewById(R.id.editName)
        editDescription = findViewById(R.id.editDescription)
        editColor = findViewById(R.id.editColor)
        switchNeutered = findViewById(R.id.switchNeutered)
        switchVaccinated = findViewById(R.id.switchVaccinated)
        btnSave = findViewById(R.id.btnSave)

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
        val color = editColor.text.toString().trim()

        if (name.isEmpty()) {
            editName.error = "Enter the cat's name"
            return
        }

        if (imageBitmap == null) {
            Toast.makeText(this, "Please add a photo", Toast.LENGTH_SHORT).show()
            return
        }

        btnSave.isEnabled = false
        btnSave.text = "Saving..."

        val fileName = "cats/${UUID.randomUUID()}.jpg"
        val imageRef = storage.child(fileName)

        val baos = ByteArrayOutputStream()
        imageBitmap!!.compress(Bitmap.CompressFormat.JPEG, 90, baos)
        val data = baos.toByteArray()

        imageRef.putBytes(data)
            .addOnSuccessListener {
                val cat = hashMapOf(
                    "name" to name,
                    "description" to description,
                    "color" to color,
                    "neutered" to switchNeutered.isChecked,
                    "vaccinated" to switchVaccinated.isChecked,
                    "photo_path" to fileName,
                    "emoji" to "🐱",
                    "avatarBgColor" to "#E8F0FB"
                )

                firestore.collection("cats")
                    .add(cat)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Cat registered successfully!", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(this, "Error saving cat: ${e.message}", Toast.LENGTH_SHORT).show()
                        btnSave.isEnabled = true
                        btnSave.text = "Save"
                    }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error uploading image: ${e.message}", Toast.LENGTH_SHORT).show()
                btnSave.isEnabled = true
                btnSave.text = "Save"
            }
    }
}