package com.github.ermesonqueiroz.unicat

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.github.ermesonqueiroz.unicat.adapters.NotificationAdapter
import com.github.ermesonqueiroz.unicat.domain.Notification
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.tabs.TabLayout
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class NotificacoesActivity : AppCompatActivity() {

    private lateinit var rvNotifications: RecyclerView
    private lateinit var adapter: NotificationAdapter
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private var allNotifications = mutableListOf<Notification>()
    private var showOnlyUnread = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notificacoes)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        rvNotifications = findViewById(R.id.rvNotifications)
        rvNotifications.layoutManager = LinearLayoutManager(this)
        
        adapter = NotificationAdapter(mutableListOf()) { notification ->
            markAsRead(notification)
        }
        rvNotifications.adapter = adapter

        val tabLayout = findViewById<TabLayout>(R.id.tabLayout)
        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                showOnlyUnread = tab?.position == 1
                filterNotifications()
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })

        loadNotifications()
    }

    private fun loadNotifications() {
        val userId = auth.currentUser?.uid ?: return

        db.collection("notifications")
            .whereEqualTo("userId", userId)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshots, e ->
                if (e != null) {
                    Log.e("NotificacoesActivity", "Listen failed.", e)
                    return@addSnapshotListener
                }

                if (snapshots != null) {
                    allNotifications.clear()
                    for (doc in snapshots) {
                        val notification = doc.toObject(Notification::class.java)
                        notification.id = doc.id
                        allNotifications.add(notification)
                    }
                    filterNotifications()
                }
            }
    }

    private fun filterNotifications() {
        val filteredList = if (showOnlyUnread) {
            allNotifications.filter { !it.read }
        } else {
            allNotifications
        }
        adapter.updateList(filteredList)
    }

    private fun markAsRead(notification: Notification) {
        if (!notification.read) {
            db.collection("notifications").document(notification.id)
                .update("read", true)
        }
    }
}