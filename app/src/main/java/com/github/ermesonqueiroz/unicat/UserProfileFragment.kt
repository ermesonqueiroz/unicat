package com.github.ermesonqueiroz.unicat

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.github.ermesonqueiroz.unicat.adapters.ProfileCatAdapter
import com.github.ermesonqueiroz.unicat.domain.Cat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class UserProfileFragment : Fragment() {
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    private lateinit var tvInitials: TextView
    private lateinit var tvName: TextView
    private lateinit var tvEmail: TextView
    private lateinit var rvMyCats: RecyclerView
    private lateinit var catAdapter: ProfileCatAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_user_profile, container, false)
    }

    override fun onResume() {
        super.onResume()
        loadUserData()
        loadMyCats()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tvInitials = view.findViewById(R.id.tvInitials)
        tvName = view.findViewById(R.id.userName)
        tvEmail = view.findViewById(R.id.userEmail)
        rvMyCats = view.findViewById(R.id.rvMyCats)

        rvMyCats.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        catAdapter = ProfileCatAdapter(mutableListOf())
        rvMyCats.adapter = catAdapter

        loadUserData()
        loadMyCats()

        view.findViewById<android.view.View>(R.id.btnNotificacoes)?.setOnClickListener {
            startActivity(Intent(requireActivity(), NotificacoesActivity::class.java))
        }

        view.findViewById<android.view.View>(R.id.btnEditar)?.setOnClickListener {
            startActivity(Intent(requireActivity(), EditProfileActivity::class.java))
        }

        view.findViewById<android.view.View>(R.id.btnSair)?.setOnClickListener {
            auth.signOut()
            val intent = Intent(requireActivity(), MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            requireActivity().finish()
        }
    }

    private fun loadUserData() {
        val user = auth.currentUser
        if (user != null) {
            tvEmail.text = user.email

            db.collection("users").document(user.uid).get()
                .addOnSuccessListener { document ->
                    val name = document.getString("full_name") ?: "Usuário"
                    tvName.text = name
                    tvInitials.text = getInitials(name)
                }
                .addOnFailureListener {
                    tvName.text = "Erro ao carregar"
                }
        }
    }

    private fun loadMyCats() {
        val userId = auth.currentUser?.uid ?: return

        // 1. Get all posts by this user to find the cats they "sponsor"
        db.collection("posts")
            .whereEqualTo("user_id", userId)
            .get()
            .addOnSuccessListener { result ->
                val catIds = result.mapNotNull { it.getString("cat_id") }.distinct()
                
                if (catIds.isEmpty()) {
                    catAdapter.updateList(emptyList())
                    return@addOnSuccessListener
                }

                // 2. Fetch cat details for these IDs
                val sponsoredCats = mutableListOf<Cat>()
                var fetchedCount = 0

                for (id in catIds) {
                    db.collection("cats").document(id).get()
                        .addOnSuccessListener { catDoc ->
                            val cat = catDoc.toObject(Cat::class.java)
                            if (cat != null) {
                                cat.id = catDoc.id
                                sponsoredCats.add(cat)
                            }
                            
                            fetchedCount++
                            if (fetchedCount == catIds.size) {
                                catAdapter.updateList(sponsoredCats.sortedBy { it.name })
                            }
                        }
                        .addOnFailureListener {
                            fetchedCount++
                            if (fetchedCount == catIds.size) {
                                catAdapter.updateList(sponsoredCats.sortedBy { it.name })
                            }
                        }
                }
            }
    }

    private fun getInitials(name: String): String {
        val parts = name.trim().split(" ")
        return when {
            parts.isEmpty() -> "U"
            parts.size == 1 -> parts[0].take(2).uppercase()
            else -> (parts[0].take(1) + parts.last().take(1)).uppercase()
        }
    }
}