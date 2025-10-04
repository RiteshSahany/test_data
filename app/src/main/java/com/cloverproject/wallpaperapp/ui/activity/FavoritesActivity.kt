package com.cloverproject.wallpaperapp.ui.activity

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.cloverproject.wallpaperapp.databinding.ActivityFavoritesBinding
import com.cloverproject.wallpaperapp.ui.adapter.WallpaperAdapter
import com.cloverproject.wallpaperapp.data.model.Wallpaper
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
        loadFavorites() // Refresh favorites when returning to this activity
    }

    private fun setupRecycler() {
        // FIX: Using correct constructor parameters from your WallpaperAdapter
        wallpaperAdapter = WallpaperAdapter(
            wallpapers = mutableListOf(), // Required MutableList<Wallpaper>
            itemClickListener = { wallpaper ->  // Required lambda parameter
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
        val favoriteIds = favoriteManager.getAllFavoriteIds()
        val favoriteWallpapers = getFavoriteWallpapers(favoriteIds)
        // FIX: Using updateWallpapers() method from your adapter
        wallpaperAdapter.updateWallpapers(favoriteWallpapers)
    }

    private fun getFavoriteWallpapers(favoriteIds: Set<String>): List<Wallpaper> {
        // Create sample wallpapers that match the favorite IDs
        val allWallpapers = getSampleWallpapers()
        return allWallpapers.filter { wallpaper ->
            favoriteIds.contains(wallpaper.id)
        }.map { wallpaper ->
            wallpaper.copy(isFavorite = true)
        }
    }

    private fun getSampleWallpapers(): List<Wallpaper> {
        return listOf(
            // FIX: Using correct Wallpaper constructor parameters from your data class
            Wallpaper(
                id = "1",
                imageUri = Uri.parse("android.resource://com.cloverproject.wallpaperapp/drawable/wallpaper1"),
                categoryId = "1",
                colors = listOf("green", "blue"), // Using 'colors' not 'tags'
                isTrending = true,
                isLive = false,
                title = "Nature Wallpaper",
                description = "Beautiful nature scene",
                isFavorite = false
            ),
            Wallpaper(
                id = "2",
                imageUri = Uri.parse("android.resource://com.cloverproject.wallpaperapp/drawable/wallpaper2"),
                categoryId = "2",
                colors = listOf("blue", "purple"),
                isTrending = false,
                isLive = true,
                title = "Abstract Wallpaper",
                description = "Beautiful abstract design",
                isFavorite = false
            ),
            Wallpaper(
                id = "3",
                imageUri = Uri.parse("android.resource://com.cloverproject.wallpaperapp/drawable/wallpaper3"),
                categoryId = "3",
                colors = listOf("blue", "yellow"),
                isTrending = false,
                isLive = false,
                title = "Animal Wallpaper",
                description = "Cute animal photo",
                isFavorite = false
            ),
            Wallpaper(
                id = "4",
                imageUri = Uri.parse("android.resource://com.cloverproject.wallpaperapp/drawable/wallpaper4"),
                categoryId = "4",
                colors = listOf("blue", "pink"),
                isTrending = false,
                isLive = false,
                title = "Space Wallpaper",
                description = "Amazing space scene",
                isFavorite = false
            )
        )
    }
}
