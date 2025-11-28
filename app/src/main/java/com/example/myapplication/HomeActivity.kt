package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.drawerlayout.widget.DrawerLayout
import com.example.myapplication.MainActivity
import com.example.myapplication.MainActivity2
import com.example.myapplication.R
import com.google.android.material.navigation.NavigationView

class HomeActivity : AppCompatActivity() {

    private lateinit var drawerLayout: DrawerLayout
    private val TAG = "HomeActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)
        Log.d(TAG, "onCreate: Activity started")

        // Inisialisasi komponen
        initializeComponents()
    }

    private fun initializeComponents() {
        try {
            drawerLayout = findViewById(R.id.drawer_layout)
            val navigationView: NavigationView = findViewById(R.id.navigation_view)
            val toolbar: androidx.appcompat.widget.Toolbar = findViewById(R.id.toolbar)
            val menuTambah: LinearLayout = findViewById(R.id.tambah_data)
            val menuLihat: LinearLayout = findViewById(R.id.lihat_data)

            Log.d(TAG, "initializeComponents: All components found")

            setupToolbar(toolbar)
            setupNavigationDrawer(navigationView, toolbar)
            setupClickListeners(menuTambah, menuLihat)

        } catch (e: Exception) {
            Log.e(TAG, "initializeComponents Error: ${e.message}")
            Toast.makeText(this, "Error initializing: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun setupToolbar(toolbar: androidx.appcompat.widget.Toolbar) {
        setSupportActionBar(toolbar)
        supportActionBar?.title = "Home"
        Log.d(TAG, "setupToolbar: Toolbar setup completed")
    }

    private fun setupNavigationDrawer(navigationView: NavigationView, toolbar: androidx.appcompat.widget.Toolbar) {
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
            Log.d(TAG, "Navigation item clicked: ${menuItem.itemId}")
            when (menuItem.itemId) {
                R.id.nav_home -> {
                    showToast("Anda sudah di Home")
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
        Log.d(TAG, "setupNavigationDrawer: Navigation drawer setup completed")
    }

    private fun setupClickListeners(menuTambah: LinearLayout, menuLihat: LinearLayout) {
        // Listener untuk Tambah Data
        menuTambah.setOnClickListener {
            Log.d(TAG, "Tambah Data button clicked")
            showToast("Membuka Tambah Data...")
            startNewActivity(MainActivity2::class.java, "MainActivity2")
        }

        // Listener untuk Lihat Data
        menuLihat.setOnClickListener {
            Log.d(TAG, "Lihat Data button clicked")
            showToast("Membuka Lihat Data...")
            startNewActivity(MainActivity3::class.java, "MainActivity3")
        }

        Log.d(TAG, "setupClickListeners: Click listeners setup completed")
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

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume: Activity resumed")
    }
}