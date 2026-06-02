package com.github.ermesonqueiroz.unicat.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.github.ermesonqueiroz.unicat.R
import com.github.ermesonqueiroz.unicat.domain.Cat

class ProfileCatAdapter(
    private var cats: List<Cat>
) : RecyclerView.Adapter<ProfileCatAdapter.CatViewHolder>() {

    fun updateList(newList: List<Cat>) {
        cats = newList
        notifyDataSetChanged()
    }

    class CatViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvProfileCatName)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CatViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_profile_cat, parent, false)
        return CatViewHolder(view)
    }

    override fun onBindViewHolder(holder: CatViewHolder, position: Int) {
        holder.tvName.text = cats[position].name
    }

    override fun getItemCount(): Int = cats.size
}