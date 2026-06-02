package com.github.ermesonqueiroz.unicat

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.location.Location
import android.os.Bundle
import android.os.Looper
import android.provider.MediaStore
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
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

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        ) {
        } else {
            Toast.makeText(this, "Permissão de localização negada", Toast.LENGTH_SHORT).show()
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

        toolbar.setNavigationOnClickListener {
            finish()
        }

        findViewById<MaterialCardView>(R.id.layoutFoto).setOnClickListener {
            val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            takePictureLauncher.launch(intent)
        }

        btnPublish.setOnClickListener {
            publishPost()
        }

        loadCats()
        requestLocationPermissions()
    }

    private fun requestLocationPermissions() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
            ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    private fun loadCats() {
        firestore.collection("cats")
            .get()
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
            .addOnFailureListener { e ->
                Toast.makeText(this, "Erro ao carregar gatos: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun publishPost() {
        val caption = editCaption.text.toString()
        val selectedChipId = chipGroupCats.checkedChipId
        
        if (imageBitmap == null) {
            Toast.makeText(this, "Por favor, adicione uma foto", Toast.LENGTH_SHORT).show()
            return
        }

        if (selectedChipId == View.NO_ID) {
            Toast.makeText(this, "Por favor, selecione um gato", Toast.LENGTH_SHORT).show()
            return
        }

        val selectedChip = findViewById<Chip>(selectedChipId)
        val catId = selectedChip.tag as String
        val userId = auth.currentUser?.uid ?: "anonymous_user"

        btnPublish.isEnabled = false
        btnPublish.text = "Publicando..."

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        ) {
            fusedLocationClient.lastLocation.addOnSuccessListener { location: Location? ->
                if (location != null) {
                    savePostWithLocation(caption, catId, userId, location.latitude, location.longitude)
                } else {
                    requestCurrentLocation(caption, catId, userId)
                }
            }
        } else {
            Toast.makeText(this, "Permissão de localização necessária para publicar", Toast.LENGTH_SHORT).show()
            btnPublish.isEnabled = true
            btnPublish.text = "Publicar"
            requestLocationPermissions()
        }
    }

    private fun requestCurrentLocation(caption: String, catId: String, userId: String) {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
            ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val locationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 1000)
            .setWaitForAccurateLocation(false)
            .setMinUpdateIntervalMillis(500)
            .setMaxUpdates(1)
            .build()

        val locationCallback = object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult) {
                val location = locationResult.lastLocation
                if (location != null) {
                    savePostWithLocation(caption, catId, userId, location.latitude, location.longitude)
                } else {
                    Toast.makeText(this@UserCreatePost, "Não foi possível obter sua localização. Verifique o GPS.", Toast.LENGTH_LONG).show()
                    btnPublish.isEnabled = true
                    btnPublish.text = "Publicar"
                }
            }
        }

        fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, Looper.getMainLooper())
    }

    private fun savePostWithLocation(caption: String, catId: String, userId: String, lat: Double, lng: Double) {
        val fileName = "posts/${UUID.randomUUID()}.jpg"
        val imageRef = storage.child(fileName)
        
        val baos = ByteArrayOutputStream()
        imageBitmap!!.compress(Bitmap.CompressFormat.JPEG, 90, baos)
        val data = baos.toByteArray()

        imageRef.putBytes(data)
            .addOnSuccessListener {
                val post = hashMapOf(
                    "cat_id" to catId,
                    "message" to caption,
                    "photo_path" to fileName,
                    "user_id" to userId,
                    "username" to (auth.currentUser?.displayName ?: "User"),
                    "likes_count" to 0,
                    "avatar_bg_color" to "#E8F0FB",
                    "timestamp" to com.google.firebase.Timestamp.now(),
                    "latitude" to lat,
                    "longitude" to lng
                )

                firestore.collection("posts")
                    .add(post)
                    .addOnSuccessListener {
                        updateCatLocation(catId, lat, lng)
                        handleSponsorshipNotifications(catId, userId)
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(this, "Erro ao salvar post: ${e.message}", Toast.LENGTH_SHORT).show()
                        btnPublish.isEnabled = true
                        btnPublish.text = "Publicar"
                    }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Erro ao subir imagem: ${e.message}", Toast.LENGTH_SHORT).show()
                btnPublish.isEnabled = true
                btnPublish.text = "Publicar"
            }
    }

    private fun handleSponsorshipNotifications(catId: String, currentUserId: String) {
        firestore.collection("cats").document(catId).get().addOnSuccessListener { catDoc ->
            val catName = catDoc.getString("name") ?: "Gato"

            // Check if user is becoming a sponsor (first post for this cat)
            firestore.collection("posts")
                .whereEqualTo("cat_id", catId)
                .whereEqualTo("user_id", currentUserId)
                .get()
                .addOnSuccessListener { result ->
                    if (result.size() <= 1) { // This is the post we just added, or the first one
                        sendNotification(
                            currentUserId,
                            "Novo afilhado!",
                            "Você se tornou padrinho de $catName. Obrigado por cuidar!",
                            "sponsorship",
                            "🎉"
                        )
                    }
                }

            // Notify other sponsors
            firestore.collection("posts")
                .whereEqualTo("cat_id", catId)
                .get()
                .addOnSuccessListener { result ->
                    val otherSponsors = result.mapNotNull { it.getString("user_id") }
                        .filter { it != currentUserId }
                        .distinct()

                    val userName = auth.currentUser?.displayName ?: "Alguém"
                    for (sponsorId in otherSponsors) {
                        sendNotification(
                            sponsorId,
                            "Novidades do seu afilhado!",
                            "$userName fez um post com $catName, seu afilhado.",
                            "sponsorship_update",
                            "🐱"
                        )
                    }
                }
        }
    }

    private fun sendNotification(userId: String, title: String, message: String, type: String, icon: String) {
        val notification = hashMapOf(
            "userId" to userId,
            "title" to title,
            "message" to message,
            "type" to type,
            "timestamp" to com.google.firebase.Timestamp.now(),
            "read" to false,
            "icon" to icon
        )
        firestore.collection("notifications").add(notification)
    }

    private fun updateCatLocation(catId: String, lat: Double, lng: Double) {
        val catUpdate = hashMapOf<String, Any>(
            "last_lat" to lat,
            "last_lng" to lng
        )

        firestore.collection("cats").document(catId)
            .update(catUpdate)
            .addOnSuccessListener {
                Toast.makeText(this, "Post publicado com sucesso!", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Post criado, mas erro ao atualizar localização do gato: ${e.message}", Toast.LENGTH_SHORT).show()
                finish()
            }
    }
}
