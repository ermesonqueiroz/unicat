package com.github.ermesonqueiroz.unicat

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.github.ermesonqueiroz.unicat.adapters.CatAdapter
import com.github.ermesonqueiroz.unicat.domain.Cat
import com.google.firebase.firestore.FirebaseFirestore

class UserCatListFragment : Fragment() {

    private lateinit var rvCats: RecyclerView
    private lateinit var catAdapter: CatAdapter
    private val db = FirebaseFirestore.getInstance()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_user_cat_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        rvCats = view.findViewById(R.id.rvCats)
        rvCats.layoutManager = LinearLayoutManager(requireContext())
        
        catAdapter = CatAdapter(mutableListOf()) { cat ->
            val intent = Intent(requireContext(), PerfilGatoActivity::class.java)
            intent.putExtra("cat", cat)
            startActivity(intent)
        }
        rvCats.adapter = catAdapter

        loadCats()
    }

    private fun loadCats() {
        db.collection("cats")
            .get()
            .addOnSuccessListener { result ->
                val catList = mutableListOf<Cat>()
                for (document in result) {
                    val cat = document.toObject(Cat::class.java)
                    cat.id = document.id
                    catList.add(cat)
                }
                catAdapter.updateList(catList)
            }
            .addOnFailureListener { e ->
                Toast.makeText(context, "Erro ao carregar gatos: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}