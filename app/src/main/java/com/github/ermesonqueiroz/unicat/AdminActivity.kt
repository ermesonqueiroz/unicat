package com.github.ermesonqueiroz.unicat

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class AdminActivity : AppCompatActivity() {
    private lateinit var nav: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin)

        if (savedInstanceState == null) {
            replaceFragment(AdminHomeFragment())
        }

        nav = findViewById(R.id.bottomNavigationView)
        nav.setOnItemSelectedListener {
            when (it.itemId) {
                R.id.adminNavMap -> replaceFragment(AdminHomeFragment())
                R.id.adminNavSearch -> replaceFragment(AdminCatListFragment())
                R.id.adminNavFeed -> replaceFragment(AdminUserModerationFragment())
                R.id.adminNavProfile -> replaceFragment(AdminFeedFragment())
            }

            true
        }
    }

    override fun onStart() {
        super.onStart()
    }

    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainerView, fragment)
            .commit()
    }
}