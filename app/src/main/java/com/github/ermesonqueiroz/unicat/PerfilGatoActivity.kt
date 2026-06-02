package com.github.ermesonqueiroz.unicat

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.github.ermesonqueiroz.unicat.domain.Cat
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.chip.Chip
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import java.util.concurrent.TimeUnit

class PerfilGatoActivity : AppCompatActivity() {

    private lateinit var cat: Cat
    private val db = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance().reference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_perfil_gato)

        // Receive cat from intent
        val receivedCat = intent.getSerializableExtra("cat") as? Cat
        if (receivedCat == null) {
            Toast.makeText(this, "Erro ao carregar dados do gato", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        cat = receivedCat

        setupToolbar()
        bindCatData()
        loadSponsorCount()
    }

    private fun setupToolbar() {
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        toolbar.setNavigationOnClickListener { finish() }
        supportActionBar?.setDisplayShowTitleEnabled(false)
    }

    private fun bindCatData() {
        val imgHeader = findViewById<ImageView>(R.id.imgCatHeader)
        val tvName = findViewById<TextView>(R.id.tvCatName)
        val tvDescription = findViewById<TextView>(R.id.tvCatDescription)
        val tvTimeOnCampus = findViewById<TextView>(R.id.tvTimeOnCampus)
        val chipVaccinated = findViewById<Chip>(R.id.chipVaccinated)
        val chipNeutered = findViewById<Chip>(R.id.chipNeutered)

        tvName.text = cat.name
        tvDescription.text = cat.description

        // Image
        if (cat.photo_path.isNotEmpty()) {
            storage.child(cat.photo_path).downloadUrl.addOnSuccessListener { uri ->
                Glide.with(this)
                    .load(uri)
                    .placeholder(R.drawable.kitty)
                    .into(imgHeader)
            }
        }

        // Status Chips
        chipVaccinated.visibility = if (cat.vaccinated) View.VISIBLE else View.GONE
        chipNeutered.visibility = if (cat.neutered) View.VISIBLE else View.GONE

        // Time on campus logic
        db.collection("cats").document(cat.id).get().addOnSuccessListener { doc ->
            val createdAt = doc.getTimestamp("created_at")?.toDate()
            if (createdAt != null) {
                val diffInMillis = System.currentTimeMillis() - createdAt.time
                val days = TimeUnit.MILLISECONDS.toDays(diffInMillis)
                
                tvTimeOnCampus.text = when {
                    days < 30 -> "$days dias"
                    days < 365 -> "${days / 30} meses"
                    else -> "${days / 365} anos"
                }
            } else {
                tvTimeOnCampus.text = "Recém chegado"
            }
        }
    }

    private fun loadSponsorCount() {
        val tvSponsorCount = findViewById<TextView>(R.id.tvSponsorCount)
        
        db.collection("posts")
            .whereEqualTo("cat_id", cat.id)
            .get()
            .addOnSuccessListener { result ->
                val uniqueSponsors = result.mapNotNull { it.getString("user_id") }.distinct().size
                tvSponsorCount.text = uniqueSponsors.toString()
            }
    }
}