package com.example.fittrack

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val nav = findViewById<BottomNavigationView>(R.id.bottom_nav)
        nav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_log -> show(LogFragment())
                R.id.nav_history -> show(HistoryFragment())
                R.id.nav_charts -> show(ChartsFragment())
                R.id.nav_music -> show(MusicFragment())
            }
            true
        }
        if (savedInstanceState == null) {
            nav.selectedItemId = R.id.nav_log
        }
    }

    private fun show(f: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.container, f)
            .commit()
    }
}
