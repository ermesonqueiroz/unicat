package com.github.ermesonqueiroz.unicat

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.github.ermesonqueiroz.unicat.adapters.FeedAdapter
import com.github.ermesonqueiroz.unicat.domain.Post
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage

class AdminFeedFragment : Fragment() {

    private lateinit var rvFeed: RecyclerView
    private lateinit var adapter: FeedAdapter
    private val db = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance().reference

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_admin_feed, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        rvFeed = view.findViewById(R.id.rvAdminFeed)
        rvFeed.layoutManager = LinearLayoutManager(requireContext())
        
        adapter = FeedAdapter(
            posts = mutableListOf(),
            isAdmin = true,
            onDeleteClick = { post -> showDeleteConfirmation(post) }
        )
        rvFeed.adapter = adapter

        loadPosts()
    }

    private fun loadPosts() {
        db.collection("posts")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { result ->
                val postList = mutableListOf<Post>()
                for (document in result) {
                    val post = document.toObject(Post::class.java)
                    post.id = document.id
                    postList.add(post)
                }
                adapter.updateList(postList)
            }
            .addOnFailureListener {
                Toast.makeText(context, "Erro ao carregar feed", Toast.LENGTH_SHORT).show()
            }
    }

    private fun showDeleteConfirmation(post: Post) {
        AlertDialog.Builder(requireContext())
            .setTitle("Excluir Publicação")
            .setMessage("Tem certeza que deseja remover esta publicação permanentemente?")
            .setPositiveButton("Sim") { _, _ ->
                deletePost(post)
            }
            .setNegativeButton("Não", null)
            .show()
    }

    private fun deletePost(post: Post) {
        db.collection("posts").document(post.id)
            .delete()
            .addOnSuccessListener {
                if (post.photo_path.isNotEmpty()) {
                    storage.child(post.photo_path).delete()
                }
                Toast.makeText(context, "Publicação removida", Toast.LENGTH_SHORT).show()
                loadPosts()
            }
            .addOnFailureListener {
                Toast.makeText(context, "Erro ao remover publicação", Toast.LENGTH_SHORT).show()
            }
    }
}