package com.github.ermesonqueiroz.unicat

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class UserProfileFragment : Fragment() {
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    private lateinit var tvInitials: TextView
    private lateinit var tvName: TextView
    private lateinit var tvEmail: TextView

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
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tvInitials = view.findViewById(R.id.tvInitials)
        tvName = view.findViewById(R.id.userName)
        tvEmail = view.findViewById(R.id.userEmail)

        loadUserData()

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

    private fun getInitials(name: String): String {
        val parts = name.trim().split(" ")
        return when {
            parts.isEmpty() -> "U"
            parts.size == 1 -> parts[0].take(2).uppercase()
            else -> (parts[0].take(1) + parts.last().take(1)).uppercase()
        }
    }
}