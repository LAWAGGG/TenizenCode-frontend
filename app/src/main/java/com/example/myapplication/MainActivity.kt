package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.material.navigation.NavigationView
import androidx.appcompat.app.ActionBarDrawerToggle

class MainActivity : AppCompatActivity() {

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var navigationView: NavigationView
    private val TAG = "MainActivity"


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Setup Toolbar
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        // Setup Drawer & Navigation
        drawerLayout = findViewById(R.id.drawer_layout)
        navigationView = findViewById(R.id.navigation_view)

        val toggle = ActionBarDrawerToggle(
            this,
            drawerLayout,
            toolbar,
            R.string.navigation_open_drawer,
            R.string.navigation_close_drawer
        )

        drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        navigationView.setNavigationItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.nav_home -> {
                    startNewActivity(HomeActivity::class.java, "HomeActivity")
                }
                R.id.nav_profile -> {
                    startNewActivity(MainActivity3::class.java, "MainActivity3")
                }
                R.id.nav_settings -> {
                    showToast("Pengaturan Dipilih")
                }
            }

            drawerLayout.closeDrawers()
            true
        }
    }

    private fun startNewActivity(activityClass: Class<*>, activityName: String) {
        try {
            Log.d(TAG, "Attempting to start $activityName")

            // Cek apakah class ada
            try {
                Class.forName(activityClass.name)
                Log.d(TAG, "Class $activityName found")
            } catch (e: ClassNotFoundException) {
                Log.e(TAG, "Class $activityName not found: ${e.message}")
                showToast("Error: Activity $activityName tidak ditemukan")
                return
            }

            val intent = Intent(this, activityClass)

            startActivity(intent)
            Log.d(TAG, "Successfully started $activityName")

        } catch (e: Exception) {
            Log.e(TAG, "Error starting $activityName: ${e.message}")
            showToast("Error: ${e.localizedMessage}")
        }
    }

    private fun showToast(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }
}

