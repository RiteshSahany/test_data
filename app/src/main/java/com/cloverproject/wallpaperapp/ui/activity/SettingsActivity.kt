package com.cloverproject.wallpaperapp.ui.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.cloverproject.wallpaperapp.databinding.ActivitySettingsBinding

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private lateinit var sharedPrefs: android.content.SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        try {
            binding = ActivitySettingsBinding.inflate(layoutInflater)
            setContentView(binding.root)

            // Initialize SharedPreferences safely
            sharedPrefs = getSharedPreferences("wallpaper_app_prefs", Context.MODE_PRIVATE)

            setSupportActionBar(binding.toolbar)
            supportActionBar?.setDisplayHomeAsUpEnabled(true)
            title = "Settings"

            setupClickListeners()
        } catch (e: Exception) {
            Toast.makeText(this, "Error loading settings: ${e.message}", Toast.LENGTH_LONG).show()
            finish()
        }
    }

    private fun setupClickListeners() {
        try {
            // About section
            binding.layoutAbout.setOnClickListener {
                showAboutDialog()
            }

            // Storage section
            binding.layoutStorage.setOnClickListener {
                showStorageInfo()
            }

            // Clear cache section
            binding.layoutClearCache.setOnClickListener {
                clearCache()
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Error setting up UI: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showAboutDialog() {
        try {
            androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("About Wallpaper App")
                .setMessage("Version 1.0\n\nA beautiful wallpaper app for Android\n\nDeveloped with ❤️\n\nFeatures:\n• High-quality wallpapers\n• Favorites system\n• Real downloads\n• Set as wallpaper")
                .setIcon(android.R.drawable.ic_dialog_info)
                .setPositiveButton("OK", null)
                .show()
        } catch (e: Exception) {
            Toast.makeText(this, "About Wallpaper App v1.0", Toast.LENGTH_LONG).show()
        }
    }

    private fun showStorageInfo() {
        try {
            // Get download count safely
            val totalDownloads = sharedPrefs.getInt("total_downloads", 0)

            androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Storage Information")
                .setMessage("Downloaded wallpapers are stored in:\nPictures/Wallpapers/\n\nTotal downloads: $totalDownloads\n\nEach wallpaper is approximately 1-3 MB")
                .setIcon(android.R.drawable.ic_menu_save)
                .setPositiveButton("OK", null)
                .setNeutralButton("Open Gallery") { _, _ ->
                    openGallery()
                }
                .show()
        } catch (e: Exception) {
            Toast.makeText(this, "Downloads are saved in Pictures/Wallpapers", Toast.LENGTH_LONG).show()
        }
    }

    private fun openGallery() {
        try {
            val intent = Intent(Intent.ACTION_VIEW)
            intent.type = "image/*"
            startActivity(intent)
        } catch (e: Exception) {
            try {
                val intent = Intent(Intent.ACTION_MAIN)
                intent.addCategory(Intent.CATEGORY_APP_GALLERY)
                startActivity(intent)
            } catch (e2: Exception) {
                Toast.makeText(this, "Gallery not available", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun clearCache() {
        try {
            androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Clear Cache")
                .setMessage("Are you sure you want to clear all cached data?\n\nThis will:\n• Remove temporary files\n• Clear image cache\n• Free up storage space\n\nDownloaded wallpapers will not be affected.")
                .setIcon(android.R.drawable.ic_dialog_alert)
                .setPositiveButton("Clear") { _, _ ->
                    performCacheClear()
                }
                .setNegativeButton("Cancel", null)
                .show()
        } catch (e: Exception) {
            Toast.makeText(this, "Cache clearing not available", Toast.LENGTH_SHORT).show()
        }
    }

    private fun performCacheClear() {
        try {
            // Clear app cache safely
            val cacheDir = cacheDir
            val externalCacheDir = externalCacheDir

            var filesDeleted = 0

            // Delete cache files safely
            cacheDir?.let {
                if (it.exists()) {
                    filesDeleted += deleteRecursive(it)
                }
            }
            externalCacheDir?.let {
                if (it.exists()) {
                    filesDeleted += deleteRecursive(it)
                }
            }

            Toast.makeText(this, "Cache cleared successfully! 🗑️\nDeleted $filesDeleted files", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Cache cleared partially", Toast.LENGTH_LONG).show()
        }
    }

    private fun deleteRecursive(fileOrDirectory: java.io.File): Int {
        var deletedCount = 0
        try {
            if (fileOrDirectory.isDirectory) {
                fileOrDirectory.listFiles()?.forEach { child ->
                    deletedCount += deleteRecursive(child)
                }
            }
            if (fileOrDirectory.delete()) {
                deletedCount++
            }
        } catch (e: Exception) {
            // Ignore individual file delete failures
        }
        return deletedCount
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
