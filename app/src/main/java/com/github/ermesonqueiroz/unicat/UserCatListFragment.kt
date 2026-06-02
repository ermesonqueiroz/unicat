package com.github.ermesonqueiroz.unicat

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.github.ermesonqueiroz.unicat.adapters.CatAdapter
import com.github.ermesonqueiroz.unicat.domain.Cat
import com.google.firebase.firestore.FirebaseFirestore

class UserCatListFragment : Fragment() {

    private var rvCats: RecyclerView? = null
    private var catAdapter: CatAdapter? = null
    private val db = FirebaseFirestore.getInstance()
    private var allCats = mutableListOf<Cat>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_user_cat_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        rvCats = view.findViewById(R.id.rvCats)
        val etSearch = view.findViewById<EditText>(R.id.etSearchCat)

        rvCats?.layoutManager = LinearLayoutManager(requireContext())
        
        catAdapter = CatAdapter(mutableListOf()) { cat ->
            val intent = Intent(requireContext(), PerfilGatoActivity::class.java)
            intent.putExtra("cat", cat)
            startActivity(intent)
        }
        rvCats?.adapter = catAdapter

        loadCats()

        etSearch?.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterCats(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun loadCats() {
        db.collection("cats")
            .get()
            .addOnSuccessListener { result ->
                if (!isAdded) return@addOnSuccessListener
                
                allCats.clear()
                for (document in result) {
                    try {
                        val cat = document.toObject(Cat::class.java)
                        cat.id = document.id
                        allCats.add(cat)
                    } catch (e: Exception) {
                        Log.e("UserCatListFragment", "Error parsing cat", e)
                    }
                }
                catAdapter?.updateList(allCats)
            }
            .addOnFailureListener { e ->
                if (isAdded) {
                    Toast.makeText(requireContext(), "Erro ao carregar gatos", Toast.LENGTH_SHORT).show()
                }
            }
    }

    private fun filterCats(query: String) {
        val filteredList = allCats.filter {
            it.name.contains(query, ignoreCase = true)
        }
        catAdapter?.updateList(filteredList)
    }
}