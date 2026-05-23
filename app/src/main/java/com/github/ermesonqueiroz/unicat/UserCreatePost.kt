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
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import java.io.ByteArrayOutputStream
import java.util.UUID

class UserCreatePost : AppCompatActivity() {

    private lateinit var imgPreview: ImageView
    private lateinit var layoutPlaceholder: LinearLayout
    private lateinit var editLegenda: TextInputEditText
    private lateinit var chipGroupGatos: ChipGroup
    private lateinit var btnPublicar: MaterialButton
    
    private var imageBitmap: Bitmap? = null
    private val firestore = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance().reference
    private val auth = FirebaseAuth.getInstance()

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
        setContentView(R.layout.activity_user_create_post)

        val toolbar = findViewById<com.google.android.material.appbar.MaterialToolbar>(R.id.toolbar)
        imgPreview = findViewById(R.id.imgPreview)
        layoutPlaceholder = findViewById(R.id.layoutPlaceholder)
        editLegenda = findViewById(R.id.editLegenda)
        chipGroupGatos = findViewById(R.id.chipGroupGatos)
        btnPublicar = findViewById(R.id.btnPublicar)

        toolbar.setNavigationOnClickListener {
            finish()
        }

        findViewById<MaterialCardView>(R.id.layoutFoto).setOnClickListener {
            val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            takePictureLauncher.launch(intent)
        }

        btnPublicar.setOnClickListener {
            publicarPost()
        }
    }

    private fun publicarPost() {
        val legenda = editLegenda.text.toString()
        val selectedChipId = chipGroupGatos.checkedChipId
        
        if (imageBitmap == null) {
            Toast.makeText(this, "Por favor, adicione uma foto", Toast.LENGTH_SHORT).show()
            return
        }

        if (selectedChipId == View.NO_ID) {
            Toast.makeText(this, "Por favor, selecione um gato", Toast.LENGTH_SHORT).show()
            return
        }

        val selectedChip = findViewById<Chip>(selectedChipId)
        val catName = selectedChip.text.toString()
        val userId = auth.currentUser?.uid ?: "usuario_anonimo"

        btnPublicar.isEnabled = false
        btnPublicar.text = "Publicando..."

        val fileName = "posts/${UUID.randomUUID()}.jpg"
        val imageRef = storage.child(fileName)
        
        val baos = ByteArrayOutputStream()
        imageBitmap!!.compress(Bitmap.CompressFormat.JPEG, 90, baos)
        val data = baos.toByteArray()

        imageRef.putBytes(data)
            .addOnSuccessListener {
                val post = hashMapOf(
                    "cat_id" to catName,
                    "message" to legenda,
                    "photo_path" to fileName,
                    "user_id" to userId,
                    "username" to (auth.currentUser?.displayName ?: "Usuário"),
                    "likes_count" to 0,
                    "avatar_bg_color" to "#E8F0FB",
                    "timestamp" to com.google.firebase.Timestamp.now()
                )

                firestore.collection("posts")
                    .add(post)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Post publicado com sucesso!", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(this, "Erro ao salvar post: ${e.message}", Toast.LENGTH_SHORT).show()
                        btnPublicar.isEnabled = true
                        btnPublicar.text = "Publicar"
                    }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Erro ao subir imagem: ${e.message}", Toast.LENGTH_SHORT).show()
                btnPublicar.isEnabled = true
                btnPublicar.text = "Publicar"
            }
    }
}