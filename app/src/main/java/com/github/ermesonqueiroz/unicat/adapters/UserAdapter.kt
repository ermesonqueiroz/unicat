package com.github.ermesonqueiroz.unicat.adapters

import android.app.AlertDialog
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.github.ermesonqueiroz.unicat.R
import com.github.ermesonqueiroz.unicat.domain.User
import com.google.firebase.firestore.FirebaseFirestore

class UserAdapter(
    private var users: MutableList<User>
) : RecyclerView.Adapter<UserAdapter.UserViewHolder>() {

    private val db = FirebaseFirestore.getInstance()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_user, parent, false)
        return UserViewHolder(view)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        val user = users[position]
        val context = holder.itemView.context

        holder.tvName.text = user.full_name

        if (user.is_active) {
            holder.tvStatus.text = "Status: Ativo"
            holder.btnToggleStatus.text = "Desativar"
        } else {
            holder.tvStatus.text = "Status: Inativo"
            holder.btnToggleStatus.text = "Ativar"
        }

        holder.btnToggleStatus.setOnClickListener {
            val newState = !user.is_active
            db.collection("users").document(user.id)
                .update("is_active", newState)
                .addOnSuccessListener {
                    user.is_active = newState
                    notifyItemChanged(position)
                    val msg = if (newState) "Usuário ativado" else "Usuário desativado"
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener {
                    Toast.makeText(context, "Erro ao atualizar status", Toast.LENGTH_SHORT).show()
                }
        }

        holder.btnDelete.setOnClickListener {
            AlertDialog.Builder(context)
                .setTitle("Confirmar exclusão")
                .setMessage("Deseja realmente excluir este usuário? Esta ação não pode ser desfeita.")
                .setPositiveButton("Sim") { _, _ ->
                    db.collection("users").document(user.id)
                        .delete()
                        .addOnSuccessListener {
                            users.removeAt(position)
                            notifyItemRemoved(position)
                            notifyItemRangeChanged(position, users.size)
                            Toast.makeText(context, "Usuário excluído", Toast.LENGTH_SHORT).show()
                        }
                        .addOnFailureListener {
                            Toast.makeText(context, "Erro ao excluir usuário", Toast.LENGTH_SHORT).show()
                        }
                }
                .setNegativeButton("Não", null)
                .show()
        }
    }

    override fun getItemCount(): Int = users.size

    fun updateList(newList: List<User>) {
        users = newList.toMutableList()
        notifyDataSetChanged()
    }

    class UserViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvName)
        val tvStatus: TextView = view.findViewById(R.id.tvStatus)
        val btnToggleStatus: Button = view.findViewById(R.id.btnToggleStatus)
        val btnDelete: ImageButton = view.findViewById(R.id.btnDelete)
    }
}