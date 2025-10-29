package com.cloverproject.wallpaperapp.ui.activity

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.cloverproject.wallpaperapp.databinding.ActivityFavoritesBinding
import com.cloverproject.wallpaperapp.ui.adapter.WallpaperAdapter
import com.cloverproject.wallpaperapp.data.utils.FavoriteManager

class FavoritesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFavoritesBinding
    private lateinit var wallpaperAdapter: WallpaperAdapter
    private lateinit var favoriteManager: FavoriteManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFavoritesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        favoriteManager = FavoriteManager.getInstance(this)
        setupRecycler()
        loadFavorites()
    }

    override fun onResume() {
        super.onResume()
        // Refresh favorites when returning to this activity
        loadFavorites()
    }

    private fun setupRecycler() {
        wallpaperAdapter = WallpaperAdapter(
            wallpapers = mutableListOf(),
            itemClickListener = { wallpaper ->
                val intent = Intent(this, PreviewActivity::class.java)
                intent.putExtra("wallpaper", wallpaper)
                startActivity(intent)
            }
        )

        binding.recyclerFavorites.apply {
            layoutManager = GridLayoutManager(this@FavoritesActivity, 2)
            adapter = wallpaperAdapter
        }
    }

    private fun loadFavorites() {
        // Get all favorite wallpapers directly from FavoriteManager
        val favoriteWallpapers = favoriteManager.getAllFavoriteWallpapers()
        wallpaperAdapter.updateWallpapers(favoriteWallpapers)
    }

}
