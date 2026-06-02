package com.github.ermesonqueiroz.unicat

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.github.ermesonqueiroz.unicat.adapters.UserAdapter
import com.github.ermesonqueiroz.unicat.domain.User
import com.google.firebase.firestore.FirebaseFirestore

class AdminUserModerationFragment : Fragment() {

    private lateinit var rvUsers: RecyclerView
    private lateinit var etSearch: EditText
    private lateinit var adapter: UserAdapter
    private var allUsers = mutableListOf<User>()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_admin_user_moderation, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        rvUsers = view.findViewById(R.id.rvUsers)
        etSearch = view.findViewById(R.id.etSearchUser)

        rvUsers.layoutManager = LinearLayoutManager(requireContext())
        adapter = UserAdapter(mutableListOf())
        rvUsers.adapter = adapter

        loadUsers()

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterUsers(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun loadUsers() {
        db.collection("users")
            .get()
            .addOnSuccessListener { result ->
                allUsers.clear()
                for (document in result) {
                    val user = document.toObject(User::class.java)
                    user.id = document.id
                    allUsers.add(user)
                }
                adapter.updateList(allUsers)
            }
            .addOnFailureListener {
                Toast.makeText(context, "Erro ao carregar usuários", Toast.LENGTH_SHORT).show()
            }
    }

    private fun filterUsers(query: String) {
        val filteredList = allUsers.filter {
            it.full_name.contains(query, ignoreCase = true)
        }
        adapter.updateList(filteredList)
    }
}