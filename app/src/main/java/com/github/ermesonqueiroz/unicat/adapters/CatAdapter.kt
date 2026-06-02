package com.github.ermesonqueiroz.unicat.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.github.ermesonqueiroz.unicat.R
import com.github.ermesonqueiroz.unicat.domain.Cat
import com.google.firebase.storage.FirebaseStorage

class CatAdapter(
    private var cats: List<Cat>,
    private val onItemClick: (Cat) -> Unit
) : RecyclerView.Adapter<CatAdapter.CatViewHolder>() {

    private val storage = FirebaseStorage.getInstance().reference

    fun updateList(newList: List<Cat>) {
        cats = newList
        notifyDataSetChanged()
    }

    class CatViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgCat: ImageView = view.findViewById(R.id.imgCatAvatar)
        val tvCatName: TextView = view.findViewById(R.id.tvCatName)
        val tvCatDescription: TextView = view.findViewById(R.id.tvCatDescription)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CatViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_cat, parent, false)
        return CatViewHolder(view)
    }

    override fun onBindViewHolder(holder: CatViewHolder, position: Int) {
        val cat = cats[position]

        holder.tvCatName.text = cat.name
        holder.tvCatDescription.text = cat.description

        if (cat.photo_path.isNotEmpty()) {
            storage.child(cat.photo_path).downloadUrl.addOnSuccessListener { uri ->
                Glide.with(holder.itemView.context)
                    .load(uri)
                    .placeholder(R.drawable.kitty)
                    .error(R.drawable.kitty)
                    .into(holder.imgCat)
            }.addOnFailureListener {
                holder.imgCat.setImageResource(R.drawable.kitty)
            }
        } else {
            holder.imgCat.setImageResource(R.drawable.kitty)
        }

        holder.itemView.setOnClickListener { onItemClick(cat) }
    }

    override fun getItemCount(): Int = cats.size
}
