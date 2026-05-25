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

class FeedAdapter(private var posts: List<Post>) : RecyclerView.Adapter<FeedAdapter.PostViewHolder>() {

    class PostViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgAvatar: View = view.findViewById(R.id.imgAvatar)
        val tvUsername: TextView = view.findViewById(R.id.tvUsername)
        val tvCaption: TextView = view.findViewById(R.id.tvCaption)
        val imgPost: ImageView = view.findViewById(R.id.imgPost)
        val tvLikesCount: TextView = view.findViewById(R.id.tvLikesCount)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_post, parent, false)
        return PostViewHolder(view)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        val post = posts[position]

        holder.tvUsername.text = post.username
        holder.tvCaption.text = post.caption
        holder.tvLikesCount.text = "${post.likesCount} curtidas"

        try {
            holder.imgAvatar.setBackgroundColor(Color.parseColor(post.avatarBgColor))
        } catch (e: Exception) {
            holder.imgAvatar.setBackgroundColor(Color.LTGRAY)
        }

        Glide.with(holder.itemView.context)
            .load(post.postUrl)
            .placeholder(R.drawable.kitty)
            .error(R.drawable.kitty)
            .into(holder.imgPost)
    }

    override fun getItemCount(): Int = posts.size
}