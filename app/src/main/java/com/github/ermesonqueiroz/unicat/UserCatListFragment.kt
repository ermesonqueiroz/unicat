package com.github.ermesonqueiroz.unicat

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.RecyclerView
import com.github.ermesonqueiroz.unicat.adapters.CatAdapter
import com.github.ermesonqueiroz.unicat.domain.Cat
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.firestore.FirebaseFirestore

class UserCatListFragment : Fragment() {

    private val firestore = FirebaseFirestore.getInstance()
    private val allCats = mutableListOf<Cat>()
    private lateinit var catAdapter: CatAdapter
    private lateinit var rvCats: RecyclerView
    private lateinit var searchField: TextInputEditText

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_user_cat_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        rvCats = view.findViewById(R.id.rvCats)
        searchField = view.findViewById(R.id.searchField)

        catAdapter = CatAdapter(listOf()) { cat ->
            Toast.makeText(requireContext(), cat.name, Toast.LENGTH_SHORT).show()
        }
        rvCats.adapter = catAdapter

        loadCatsFromFirestore()

        searchField.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterCats(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun loadCatsFromFirestore() {
        firestore.collection("cats")
            .get()
            .addOnSuccessListener { documents ->
                allCats.clear()
                for (document in documents) {
                    val cat = Cat(
                        id = document.id,
                        name = document.getString("name") ?: "",
                        description = document.getString("description") ?: "",
                        neutered = document.getBoolean("neutered") ?: false,
                        vaccinated = document.getBoolean("vaccinated") ?: false,
                        photo_path = document.getString("photo_path") ?: ""
                    )
                    allCats.add(cat)
                }
                catAdapter = CatAdapter(allCats) { cat ->
                    Toast.makeText(requireContext(), cat.name, Toast.LENGTH_SHORT).show()
                }
                rvCats.adapter = catAdapter
            }
            .addOnFailureListener { e ->
                Toast.makeText(requireContext(), "Error loading cats: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun filterCats(query: String) {
        val filtered = if (query.isEmpty()) {
            allCats
        } else {
            allCats.filter { cat ->
                cat.name.lowercase().contains(query.lowercase())
            }
        }
        catAdapter = CatAdapter(filtered) { cat ->
            Toast.makeText(requireContext(), cat.name, Toast.LENGTH_SHORT).show()
        }
        rvCats.adapter = catAdapter
    }
}