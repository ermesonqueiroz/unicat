package com.github.ermesonqueiroz.unicat

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.github.ermesonqueiroz.unicat.adapters.AdminCatAdapter
import com.github.ermesonqueiroz.unicat.domain.Cat
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

import androidx.appcompat.widget.SearchView

class AdminCatListFragment : Fragment() {
    private lateinit var firestore: FirebaseFirestore
    private lateinit var rvCats: RecyclerView
    private lateinit var searchView: SearchView
    private lateinit var adminCatAdapter: AdminCatAdapter
    private val catList = mutableListOf<Cat>()
    private var filteredList = mutableListOf<Cat>()
    private var catsListener: ListenerRegistration? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        firestore = FirebaseFirestore.getInstance()
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_admin_cat_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        rvCats = view.findViewById(R.id.rvCats)
        searchView = view.findViewById(R.id.searchView)
        
        adminCatAdapter = AdminCatAdapter(
            filteredList,
            onEditClick = { cat -> editCat(cat) },
            onDeleteClick = { cat -> showDeleteConfirmation(cat) }
        )
        
        rvCats.adapter = adminCatAdapter

        setupSearch()
        fetchCats()
    }

    private fun setupSearch() {
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                filter(newText ?: "")
                return true
            }
        })
    }

    private fun filter(query: String) {
        val lowercaseQuery = query.lowercase()
        filteredList.clear()
        
        if (lowercaseQuery.isEmpty()) {
            filteredList.addAll(catList)
        } else {
            for (cat in catList) {
                if (cat.name.lowercase().contains(lowercaseQuery)) {
                    filteredList.add(cat)
                }
            }
        }
        adminCatAdapter.notifyDataSetChanged()
    }

    private fun fetchCats() {
        catsListener = firestore.collection("cats")
            .addSnapshotListener { snapshots, e ->
                if (e != null) {
                    return@addSnapshotListener
                }

                if (snapshots != null) {
                    catList.clear()
                    for (doc in snapshots) {
                        val cat = doc.toObject(Cat::class.java)
                        cat.id = doc.id
                        catList.add(cat)
                    }
                    filter(searchView.query.toString())
                }
            }
    }

    private fun editCat(cat: Cat) {
        val intent = Intent(requireContext(), AdminCatRegistrationActivity::class.java)
        intent.putExtra("cat", cat)
        startActivity(intent)
    }

    private fun showDeleteConfirmation(cat: Cat) {
        AlertDialog.Builder(requireContext())
            .setTitle("Excluir Gato")
            .setMessage("Tem certeza que deseja excluir ${cat.name}?")
            .setPositiveButton("Excluir") { _, _ ->
                deleteCat(cat)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun deleteCat(cat: Cat) {
        firestore.collection("cats").document(cat.id)
            .delete()
            .addOnSuccessListener {
                Toast.makeText(requireContext(), "Gato excluído com sucesso!", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(requireContext(), "Erro ao excluir gato: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        catsListener?.remove()
    }
}