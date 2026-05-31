package com.github.ermesonqueiroz.unicat

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.RecyclerView
import com.github.ermesonqueiroz.unicat.adapters.AdminUserAdapter
import com.github.ermesonqueiroz.unicat.domain.User
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.firestore.FirebaseFirestore

class AdminUserListFragment : Fragment() {

    private val firestore = FirebaseFirestore.getInstance()
    private val allUsers = mutableListOf<User>()
    private lateinit var adapter: AdminUserAdapter
    private lateinit var rvUsers: RecyclerView
    private lateinit var searchField: TextInputEditText

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_admin_user_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        rvUsers = view.findViewById(R.id.rvUsers)
        searchField = view.findViewById(R.id.searchField)

        adapter = AdminUserAdapter(mutableListOf()) { user, position ->
            confirmDelete(user, position)
        }
        rvUsers.adapter = adapter

        loadUsersFromFirestore()

        searchField.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterUsers(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun loadUsersFromFirestore() {
        firestore.collection("users")
            .get()
            .addOnSuccessListener { documents ->
                allUsers.clear()
                for (document in documents) {
                    val user = User(
                        id = document.id,
                        name = document.getString("full_name") ?: "",
                        email = document.getString("email") ?: "",
                        role = document.getString("role") ?: ""
                    )
                    allUsers.add(user)
                }
                adapter = AdminUserAdapter(allUsers) { user, position ->
                    confirmDelete(user, position)
                }
                rvUsers.adapter = adapter
            }
            .addOnFailureListener { e ->
                Toast.makeText(requireContext(), "Error loading users: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun filterUsers(query: String) {
        val filtered = if (query.isEmpty()) {
            allUsers
        } else {
            allUsers.filter { user ->
                user.name.lowercase().contains(query.lowercase())
            }
        }
        adapter = AdminUserAdapter(filtered.toMutableList()) { user, position ->
            confirmDelete(user, position)
        }
        rvUsers.adapter = adapter
    }

    private fun confirmDelete(user: User, position: Int) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete user")
            .setMessage("Are you sure you want to delete ${user.name}?")
            .setPositiveButton("Delete") { _, _ ->
                deleteUser(user, position)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun deleteUser(user: User, position: Int) {
        firestore.collection("users")
            .document(user.id)
            .delete()
            .addOnSuccessListener {
                adapter.removeAt(position)
                Toast.makeText(requireContext(), "${user.name} deleted successfully", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(requireContext(), "Error deleting user: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}
