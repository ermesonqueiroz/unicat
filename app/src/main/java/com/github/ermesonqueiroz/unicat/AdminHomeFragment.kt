package com.github.ermesonqueiroz.unicat

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Calendar

class AdminHomeFragment : Fragment() {

    private val db = FirebaseFirestore.getInstance()

    private lateinit var tvTotalCats: TextView
    private lateinit var tvNewCatsMonth: TextView
    private lateinit var tvTotalSponsors: TextView
    private lateinit var tvNewSponsorsMonth: TextView
    private lateinit var tvTotalUsers: TextView
    private lateinit var tvNewUsersMonth: TextView
    private lateinit var tvTotalPosts: TextView
    private lateinit var tvNewPostsMonth: TextView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_admin_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initViews(view)
        fetchStats()

        view.findViewById<Button>(R.id.btnCreateCat).setOnClickListener {
            startActivity(Intent(requireActivity(), AdminCatRegistrationActivity::class.java))
        }

        view.findViewById<Button>(R.id.btnVerUsuarios).setOnClickListener {
            val nav = requireActivity().findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottomNavigationView)
            nav.selectedItemId = R.id.adminNavFeed
        }

        view.findViewById<Button>(R.id.btnModerarFeed).setOnClickListener {
            val nav = requireActivity().findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottomNavigationView)
            nav.selectedItemId = R.id.adminNavProfile
        }
    }

    private fun initViews(view: View) {
        tvTotalCats = view.findViewById(R.id.tvTotalCats)
        tvNewCatsMonth = view.findViewById(R.id.tvNewCatsMonth)
        tvTotalSponsors = view.findViewById(R.id.tvTotalSponsors)
        tvNewSponsorsMonth = view.findViewById(R.id.tvNewSponsorsMonth)
        tvTotalUsers = view.findViewById(R.id.tvTotalUsers)
        tvNewUsersMonth = view.findViewById(R.id.tvNewUsersMonth)
        tvTotalPosts = view.findViewById(R.id.tvTotalPosts)
        tvNewPostsMonth = view.findViewById(R.id.tvNewPostsMonth)
    }

    private fun fetchStats() {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        val startOfMonth = calendar.time

        // Cats
        db.collection("cats").get().addOnSuccessListener { result ->
            tvTotalCats.text = result.size().toString()
            
            var countThisMonth = 0
            for (doc in result) {
                val timestamp = doc.getTimestamp("created_at")?.toDate()
                if (timestamp != null && timestamp.after(startOfMonth)) {
                    countThisMonth++
                }
            }
            tvNewCatsMonth.text = "+$countThisMonth este mês"
        }

        // Users
        db.collection("users").get().addOnSuccessListener { result ->
            tvTotalUsers.text = result.size().toString()
            
            var countThisMonth = 0
            for (doc in result) {
                val timestamp = doc.getTimestamp("created_at")?.toDate()
                if (timestamp != null && timestamp.after(startOfMonth)) {
                    countThisMonth++
                }
            }
            tvNewUsersMonth.text = "+$countThisMonth este mês"
        }

        // Posts
        db.collection("posts").get().addOnSuccessListener { result ->
            tvTotalPosts.text = result.size().toString()
            
            var countThisMonth = 0
            for (doc in result) {
                val timestamp = doc.getTimestamp("timestamp")?.toDate()
                if (timestamp != null && timestamp.after(startOfMonth)) {
                    countThisMonth++
                }
            }
            tvNewPostsMonth.text = "+$countThisMonth este mês"
        }

        // Sponsors - Not implemented yet
        tvTotalSponsors.text = "0"
        tvNewSponsorsMonth.text = "+0 este mês"
    }
}