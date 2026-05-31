package com.github.ermesonqueiroz.unicat.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.github.ermesonqueiroz.unicat.R
import com.github.ermesonqueiroz.unicat.domain.User

class AdminUserAdapter(
    private val users: MutableList<User>,
    private val onDeleteClick: (User, Int) -> Unit
) : RecyclerView.Adapter<AdminUserAdapter.UserViewHolder>() {

    class UserViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvUserName: TextView = view.findViewById(R.id.tvUserName)
        val tvUserEmail: TextView = view.findViewById(R.id.tvUserEmail)
        val btnDelete: MaterialButton = view.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_admin_user, parent, false)
        return UserViewHolder(view)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        val user = users[position]
        holder.tvUserName.text = user.name
        holder.tvUserEmail.text = user.email
        holder.btnDelete.setOnClickListener {
            onDeleteClick(user, position)
        }
    }

    override fun getItemCount(): Int = users.size

    fun removeAt(position: Int) {
        users.removeAt(position)
        notifyItemRemoved(position)
    }
}
