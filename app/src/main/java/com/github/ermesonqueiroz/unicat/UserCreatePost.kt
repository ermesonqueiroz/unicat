package com.github.ermesonqueiroz.unicat

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.location.Location
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.github.ermesonqueiroz.unicat.domain.Cat
import java.io.ByteArrayOutputStream
import java.util.UUID

class UserCreatePost : AppCompatActivity() {

    private lateinit var imgPreview: ImageView
    private lateinit var layoutPlaceholder: LinearLayout
    private lateinit var editCaption: TextInputEditText
    private lateinit var chipGroupCats: ChipGroup
    private lateinit var btnPublish: MaterialButton
    
    private var imageBitmap: Bitmap? = null
    private val firestore = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance().reference
    private val auth = FirebaseAuth.getInstance()
    private lateinit var fusedLocationClient: FusedLocationProviderClient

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
        editCaption = findViewById(R.id.editLegenda)
        chipGroupCats = findViewById(R.id.chipGroupGatos)
        btnPublish = findViewById(R.id.btnPublicar)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        toolbar.setNavigationOnClickListener { finish() }

        findViewById<MaterialCardView>(R.id.layoutFoto).setOnClickListener {
            val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            takePictureLauncher.launch(intent)
        }

        btnPublish.setOnClickListener { publishPost() }

        loadCats()
    }

    private fun loadCats() {
        firestore.collection("cats").get()
            .addOnSuccessListener { result ->
                chipGroupCats.removeAllViews()
                for (document in result) {
                    val cat = document.toObject(Cat::class.java)
                    cat.id = document.id
                    val chip = Chip(this)
                    chip.text = cat.name
                    chip.isCheckable = true
                    chip.tag = cat.id
                    chipGroupCats.addView(chip)
                }
            }
    }

    private fun publishPost() {
        val caption = editCaption.text.toString()
        val selectedChipId = chipGroupCats.checkedChipId
        
        if (imageBitmap == null) {
            Toast.makeText(this, "Adicione uma foto", Toast.LENGTH_SHORT).show()
            return
        }

        if (selectedChipId == View.NO_ID) {
            Toast.makeText(this, "Selecione um gato", Toast.LENGTH_SHORT).show()
            return
        }

        val selectedChip = findViewById<Chip>(selectedChipId)
        val catId = selectedChip.tag as String
        val userId = auth.currentUser?.uid ?: return

        btnPublish.isEnabled = false
        btnPublish.text = "Publicando..."

        // Ensure we try to get a fresh location if lastLocation is null
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            fusedLocationClient.lastLocation.addOnSuccessListener { location: Location? ->
                if (location != null) {
                    Log.d("CreatePost", "Found last location: ${location.latitude}, ${location.longitude}")
                    saveData(caption, catId, userId, location.latitude, location.longitude)
                } else {
                    Log.d("CreatePost", "Last location null, requesting fresh location")
                    requestFreshLocationAndSave(caption, catId, userId)
                }
            }.addOnFailureListener {
                Log.e("CreatePost", "Failed to get last location", it)
                requestFreshLocationAndSave(caption, catId, userId)
            }
        } else {
            Log.w("CreatePost", "Location permission not granted")
            Toast.makeText(this, "Permissão de localização necessária", Toast.LENGTH_SHORT).show()
            btnPublish.isEnabled = true
            btnPublish.text = "Publicar"
        }
    }

    private fun requestFreshLocationAndSave(caption: String, catId: String, userId: String) {
        val locationRequest = com.google.android.gms.location.LocationRequest.Builder(
            com.google.android.gms.location.Priority.PRIORITY_HIGH_ACCURACY, 1000
        ).setMaxUpdates(1).build()

        val locationCallback = object : com.google.android.gms.location.LocationCallback() {
            override fun onLocationResult(result: com.google.android.gms.location.LocationResult) {
                val location = result.lastLocation
                if (location != null) {
                    Log.d("CreatePost", "Fresh location obtained: ${location.latitude}, ${location.longitude}")
                    saveData(caption, catId, userId, location.latitude, location.longitude)
                } else {
                    Log.e("CreatePost", "Could not obtain fresh location")
                    saveData(caption, catId, userId, 0.0, 0.0) // Fallback to 0,0 but at least it saves
                }
            }
        }

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, android.os.Looper.getMainLooper())
        } else {
            saveData(caption, catId, userId, 0.0, 0.0)
        }
    }

    private fun saveData(caption: String, catId: String, userId: String, lat: Double, lng: Double) {
        val fileName = "posts/${UUID.randomUUID()}.jpg"
        val imageRef = storage.child(fileName)
        
        val baos = ByteArrayOutputStream()
        imageBitmap!!.compress(Bitmap.CompressFormat.JPEG, 70, baos)
        val data = baos.toByteArray()

        Log.d("CreatePost", "Starting image upload: $fileName")
        
        imageRef.putBytes(data)
            .addOnSuccessListener {
                Log.d("CreatePost", "Image uploaded successfully")
                
                val post = hashMapOf(
                    "cat_id" to catId,
                    "message" to caption,
                    "photo_path" to fileName,
                    "user_id" to userId,
                    "likes_count" to 0,
                    "timestamp" to com.google.firebase.Timestamp.now(),
                    "created_at" to com.google.firebase.Timestamp.now(),
                    "latitude" to lat,
                    "longitude" to lng
                )

                firestore.collection("posts")
                    .add(post)
                    .addOnSuccessListener {
                        Log.d("CreatePost", "Firestore document created")
                        updateCatLocation(catId, lat, lng)
                        Toast.makeText(this, "Publicado!", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                    .addOnFailureListener { e ->
                        Log.e("CreatePost", "Firestore error", e)
                        btnPublish.isEnabled = true
                        btnPublish.text = "Publicar"
                        Toast.makeText(this, "Erro ao salvar dados: ${e.message}", Toast.LENGTH_LONG).show()
                    }
            }
            .addOnFailureListener { e ->
                Log.e("CreatePost", "Storage error", e)
                btnPublish.isEnabled = true
                btnPublish.text = "Publicar"
                Toast.makeText(this, "Erro ao subir imagem: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }

    private fun updateCatLocation(catId: String, lat: Double, lng: Double) {
        val catUpdate = hashMapOf<String, Any>(
            "last_lat" to lat,
            "last_lng" to lng
        )
        firestore.collection("cats").document(catId).update(catUpdate)
    }
}