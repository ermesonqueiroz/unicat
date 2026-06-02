package com.github.ermesonqueiroz.unicat

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.github.ermesonqueiroz.unicat.adapters.FeedAdapter
import com.github.ermesonqueiroz.unicat.domain.Post
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.firestore.FirebaseFirestore

class UserFeedFragment : Fragment() {
    private lateinit var firestore: FirebaseFirestore

    private lateinit var fabCreatePost: FloatingActionButton
    private lateinit var rvFeed: RecyclerView
    private lateinit var feedAdapter: FeedAdapter
    private val postsList = mutableListOf<Post>()
    private var postsListener: com.google.firebase.firestore.ListenerRegistration? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        firestore = FirebaseFirestore.getInstance()
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_user_feed, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        fabCreatePost = view.findViewById(R.id.fabCreatePost)
        rvFeed = view.findViewById(R.id.rvFeed)

        feedAdapter = FeedAdapter(postsList)
        rvFeed.adapter = feedAdapter

        fabCreatePost.setOnClickListener {
            startActivity(Intent(requireActivity(), UserCreatePost::class.java))
        }

        fetchPosts()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        postsListener?.remove()
    }

    private fun fetchPosts() {
        postsListener = firestore.collection("posts")
            .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .addSnapshotListener { snapshots, e ->
                if (e != null) {
                    Log.w("UserFeedFragment", "Listen failed.", e)
                    return@addSnapshotListener
                }

                if (snapshots != null) {
                    postsList.clear()
                    for (doc in snapshots) {
                        val post = doc.toObject(Post::class.java)
                        post.id = doc.id
                        postsList.add(post)
                    }
                    feedAdapter.updateList(postsList)
                }
            }
    }
}