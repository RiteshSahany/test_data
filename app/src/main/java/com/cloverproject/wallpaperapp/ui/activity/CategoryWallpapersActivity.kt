package com.cloverproject.wallpaperapp.ui.activity

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.cloverproject.wallpaperapp.data.model.Wallpaper
import com.cloverproject.wallpaperapp.databinding.ActivityCategoryWallpapersBinding
import com.cloverproject.wallpaperapp.ui.adapter.WallpaperAdapter
import com.cloverproject.wallpaperapp.data.remote.FirebaseWallpaperService
import kotlinx.coroutines.launch

class CategoryWallpapersActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCategoryWallpapersBinding
    private lateinit var wallpaperAdapter: WallpaperAdapter
    private val firebaseService = FirebaseWallpaperService.getInstance()

    companion object {
        const val EXTRA_CATEGORY_ID = "category_id"
        const val EXTRA_CATEGORY_NAME = "category_name"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCategoryWallpapersBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val categoryId = intent.getStringExtra(EXTRA_CATEGORY_ID) ?: ""
        val categoryName = intent.getStringExtra(EXTRA_CATEGORY_NAME) ?: "Category"

        Log.d("CategoryWallpapers", "Loading category: $categoryName (ID: $categoryId)")

        setupToolbar(categoryName)
        setupRecyclerView()
        loadCategoryWallpapers(categoryId)
    }

    private fun setupToolbar(categoryName: String) {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            setDisplayShowTitleEnabled(false) // ✅ Hide default title
        }
        binding.toolbarTitle.text = "$categoryName Wallpapers" // ✅ Set custom centered title
    }


    private fun setupRecyclerView() {
        wallpaperAdapter = WallpaperAdapter(
            wallpapers = mutableListOf(),
            itemClickListener = { wallpaper ->
                val intent = Intent(this, PreviewActivity::class.java).apply {
                    putExtra("wallpaper", wallpaper)
                }
                startActivity(intent)
            }
        )

        binding.recyclerViewWallpapers.apply {
            layoutManager = GridLayoutManager(this@CategoryWallpapersActivity, 2)
            adapter = wallpaperAdapter
        }
    }

    private fun loadCategoryWallpapers(categoryId: String) {
        showLoading(true)

        lifecycleScope.launch {
            try {
                Log.d("CategoryWallpapers", "Fetching wallpapers from Firebase for category: $categoryId")
                val wallpapers = firebaseService.getWallpapersByCategory(categoryId)

                Log.d("CategoryWallpapers", "Received ${wallpapers.size} wallpapers")

                if (wallpapers.isEmpty()) {
                    showNoWallpapersMessage()
                } else {
                    wallpaperAdapter.updateWallpapers(wallpapers)
                }

                showLoading(false)
            } catch (e: Exception) {
                Log.e("CategoryWallpapers", "Error loading wallpapers: ${e.message}", e)
                Toast.makeText(this@CategoryWallpapersActivity, "Error loading wallpapers: ${e.message}", Toast.LENGTH_LONG).show()
                showLoading(false)
                showNoWallpapersMessage()
            }
        }
    }

    private fun showLoading(isLoading: Boolean) {
        binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        binding.recyclerViewWallpapers.visibility = if (isLoading) View.GONE else View.VISIBLE
    }

    private fun showNoWallpapersMessage() {
        binding.textViewNoWallpapers.visibility = View.VISIBLE
        binding.recyclerViewWallpapers.visibility = View.GONE
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
