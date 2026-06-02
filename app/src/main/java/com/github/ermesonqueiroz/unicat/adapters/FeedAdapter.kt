package com.github.ermesonqueiroz.unicat.adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.github.ermesonqueiroz.unicat.R
import com.github.ermesonqueiroz.unicat.domain.Post
import com.google.firebase.storage.FirebaseStorage

class FeedAdapter(
    private var posts: List<Post>,
    private val isAdmin: Boolean = false,
    private val onDeleteClick: ((Post) -> Unit)? = null
) : RecyclerView.Adapter<FeedAdapter.PostViewHolder>() {

    private val storage = FirebaseStorage.getInstance().reference

    fun updateList(newList: List<Post>) {
        posts = newList
        notifyDataSetChanged()
    }

    class PostViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgAvatar: View = view.findViewById(R.id.imgAvatar)
        val tvUsername: TextView = view.findViewById(R.id.tvUsername)
        val tvCaption: TextView = view.findViewById(R.id.tvCaption)
        val imgPost: ImageView = view.findViewById(R.id.imgPost)
        val tvLikesCount: TextView = view.findViewById(R.id.tvLikesCount)
        val btnLike: View = view.findViewById(R.id.btnLike)
        val btnDelete: View? = view.findViewById(R.id.btnDeletePost)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val layout = if (isAdmin) R.layout.item_post_admin else R.layout.item_post
        val view = LayoutInflater.from(parent.context).inflate(layout, parent, false)
        return PostViewHolder(view)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        val post = posts[position]
        val context = holder.itemView.context
        val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()
        val auth = com.google.firebase.auth.FirebaseAuth.getInstance()

        // Fallback initial name
        holder.tvUsername.text = post.username.ifEmpty { "Usuário" }
        
        // Fetch real name from users collection for accuracy
        if (post.user_id.isNotEmpty()) {
            db.collection("users").document(post.user_id).get()
                .addOnSuccessListener { document ->
                    val fullName = document.getString("full_name")
                    if (!fullName.isNullOrEmpty()) {
                        holder.tvUsername.text = fullName
                    }
                }
        }

        holder.tvCaption.text = post.message
        holder.tvLikesCount.text = "${post.likes_count} curtidas"

        holder.btnLike.setOnClickListener {
            val newLikes = post.likes_count + 1
            db.collection("posts").document(post.id)
                .update("likes_count", newLikes)
                .addOnSuccessListener {
                    post.likes_count = newLikes
                    notifyItemChanged(position)
                    
                    // Notify author
                    if (post.user_id.isNotEmpty() && post.user_id != auth.currentUser?.uid) {
                        val currentUserName = auth.currentUser?.displayName ?: "Alguém"
                        val notification = hashMapOf(
                            "userId" to post.user_id,
                            "title" to "Nova curtida!",
                            "message" to "$currentUserName curtiu seu post.",
                            "type" to "like",
                            "timestamp" to com.google.firebase.Timestamp.now(),
                            "read" to false,
                            "icon" to "❤️"
                        )
                        db.collection("notifications").add(notification)
                    }
                }
        }

        try {
            holder.imgAvatar.setBackgroundColor(Color.parseColor(post.avatar_bg_color))
        } catch (e: Exception) {
            holder.imgAvatar.setBackgroundColor(Color.LTGRAY)
        }

        if (post.photo_path.isNotEmpty()) {
            storage.child(post.photo_path).downloadUrl.addOnSuccessListener { uri ->
                Glide.with(holder.itemView.context)
                    .load(uri)
                    .placeholder(R.drawable.kitty)
                    .error(R.drawable.kitty)
                    .into(holder.imgPost)
            }
        } else {
            holder.imgPost.setImageResource(R.drawable.kitty)
        }

        if (isAdmin) {
            holder.btnDelete?.setOnClickListener {
                onDeleteClick?.invoke(post)
            }
        }
    }

    override fun getItemCount(): Int = posts.size
}