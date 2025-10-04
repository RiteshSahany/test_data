package com.cloverproject.wallpaperapp.ui.activity

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.PopupMenu
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.cloverproject.wallpaperapp.R
import com.cloverproject.wallpaperapp.databinding.ActivityMainBinding
import com.cloverproject.wallpaperapp.ui.adapter.WallpaperAdapter
import com.cloverproject.wallpaperapp.ui.adapter.CategoryAdapter
import com.cloverproject.wallpaperapp.data.model.Wallpaper
import com.cloverproject.wallpaperapp.data.model.Category

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var wallpaperAdapter: WallpaperAdapter
    private lateinit var categoryAdapter: CategoryAdapter
    private var allWallpapers = mutableListOf<Wallpaper>()
    private var allCategories = mutableListOf<Category>()
    private var selectedCategoryId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        try {
            setupRecyclerViews()
            setupClickListeners()
            loadSampleData()
            Toast.makeText(this, "App loaded successfully! 🎉", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
            e.printStackTrace()
        }
    }

    private fun setupRecyclerViews() {
        // Setup wallpapers RecyclerView
        wallpaperAdapter = WallpaperAdapter(
            wallpapers = mutableListOf(),
            itemClickListener = { wallpaper ->
                val intent = Intent(this, PreviewActivity::class.java)
                intent.putExtra("wallpaper", wallpaper)
                startActivity(intent)
            }
        )

        binding.recyclerViewWallpapers.apply {
            layoutManager = GridLayoutManager(this@MainActivity, 2)
            adapter = wallpaperAdapter
        }

        // Setup categories RecyclerView
        categoryAdapter = CategoryAdapter { category ->
            filterByCategory(category.id)
        }

        binding.categories.apply {
            layoutManager = LinearLayoutManager(this@MainActivity, LinearLayoutManager.HORIZONTAL, false)
            adapter = categoryAdapter
        }
    }

    private fun setupClickListeners() {
        // Search bar functionality
        binding.searchBar.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                searchWallpapers(s.toString())
            }
        })

        // FIXED: Favorite button opens FavoritesActivity only
        binding.btnFavorite.setOnClickListener {
            val intent = Intent(this, FavoritesActivity::class.java)
            startActivity(intent)
            Toast.makeText(this, "Opening favorites", Toast.LENGTH_SHORT).show()
        }

        // Menu button shows Settings and Categories only
        binding.btnMenu.setOnClickListener {
            showPopupMenu()
        }

        // Trending button
        binding.btnTrending.setOnClickListener {
            filterTrendingWallpapers()
        }

        // Live button
        binding.btnLive.setOnClickListener {
            filterLiveWallpapers()
        }
    }

    private fun loadSampleData() {
        loadSampleCategories()
        loadSampleWallpapers()
    }

    private fun loadSampleCategories() {
        val sampleCategories = listOf(
            Category(
                id = "all",
                name = "All",
                thumbnailUri = "android.resource://com.cloverproject.wallpaperapp/drawable/ic_favorite"
            ),
            Category(
                id = "1",
                name = "Nature",
                thumbnailUri = "android.resource://com.cloverproject.wallpaperapp/drawable/ic_favorite"
            ),
            Category(
                id = "2",
                name = "Abstract",
                thumbnailUri = "android.resource://com.cloverproject.wallpaperapp/drawable/ic_favorite"
            ),
            Category(
                id = "3",
                name = "Animals",
                thumbnailUri = "android.resource://com.cloverproject.wallpaperapp/drawable/ic_favorite"
            ),
            Category(
                id = "4",
                name = "Space",
                thumbnailUri = "android.resource://com.cloverproject.wallpaperapp/drawable/ic_favorite"
            )
        )

        allCategories.clear()
        allCategories.addAll(sampleCategories)
        categoryAdapter.updateCategories(allCategories)
    }

    private fun loadSampleWallpapers() {
        val sampleWallpapers = listOf(
            Wallpaper(
                id = "1",
                imageUri = Uri.parse("android.resource://com.cloverproject.wallpaperapp/raw/wallpaper1"),
                categoryId = "1",
                colors = listOf("green", "blue"),
                isTrending = true,
                isLive = false,
                title = "Nature Wallpaper",
                description = "Beautiful nature scene",
                isFavorite = false
            ),
            Wallpaper(
                id = "2",
                imageUri = Uri.parse("android.resource://com.cloverproject.wallpaperapp/raw/wallpaper2"),
                categoryId = "2",
                colors = listOf("blue", "purple"),
                isTrending = false,
                isLive = true,
                title = "Abstract Design",
                description = "Beautiful abstract art",
                isFavorite = false
            ),
            Wallpaper(
                id = "3",
                imageUri = Uri.parse("android.resource://com.cloverproject.wallpaperapp/raw/wallpaper3"),
                categoryId = "3",
                colors = listOf("orange", "yellow"),
                isTrending = true,
                isLive = false,
                title = "Animal World",
                description = "Amazing wildlife photo",
                isFavorite = false
            ),
            Wallpaper(
                id = "4",
                imageUri = Uri.parse("android.resource://com.cloverproject.wallpaperapp/raw/wallpaper4"),
                categoryId = "4",
                colors = listOf("black", "blue"),
                isTrending = false,
                isLive = true,
                title = "Space Galaxy",
                description = "Beautiful space view",
                isFavorite = false
            )
        )

        allWallpapers.clear()
        allWallpapers.addAll(sampleWallpapers)
        wallpaperAdapter.updateWallpapers(allWallpapers)
    }

    private fun searchWallpapers(query: String) {
        val filteredWallpapers = if (query.isEmpty()) {
            getFilteredWallpapers()
        } else {
            getFilteredWallpapers().filter { wallpaper ->
                wallpaper.title.contains(query, ignoreCase = true) ||
                        wallpaper.colors.any { it.contains(query, ignoreCase = true) }
            }
        }
        wallpaperAdapter.updateWallpapers(filteredWallpapers)
    }

    // FIXED: Category filtering works properly
    private fun filterByCategory(categoryId: String) {
        selectedCategoryId = if (categoryId == "all") null else categoryId
        val filteredWallpapers = getFilteredWallpapers()
        wallpaperAdapter.updateWallpapers(filteredWallpapers)

        val categoryName = allCategories.find { it.id == categoryId }?.name ?: "Unknown"
        Toast.makeText(this, "Showing $categoryName wallpapers", Toast.LENGTH_SHORT).show()
    }

    private fun filterTrendingWallpapers() {
        val trendingWallpapers = allWallpapers.filter { it.isTrending }
        wallpaperAdapter.updateWallpapers(trendingWallpapers)
        Toast.makeText(this, "Showing trending wallpapers", Toast.LENGTH_SHORT).show()
    }

    private fun filterLiveWallpapers() {
        val liveWallpapers = allWallpapers.filter { it.isLive }
        wallpaperAdapter.updateWallpapers(liveWallpapers)
        Toast.makeText(this, "Showing live wallpapers", Toast.LENGTH_SHORT).show()
    }

    private fun getFilteredWallpapers(): List<Wallpaper> {
        return if (selectedCategoryId == null) {
            allWallpapers
        } else {
            allWallpapers.filter { it.categoryId == selectedCategoryId }
        }
    }

    // FIXED: Clean menu with only Settings and Categories
    private fun showPopupMenu() {
        val popupMenu = PopupMenu(this, binding.btnMenu)
        popupMenu.menuInflater.inflate(R.menu.main_menu, popupMenu.menu)

        popupMenu.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_settings -> {
                    startActivity(Intent(this, SettingsActivity::class.java))
                    Toast.makeText(this, "Opening settings", Toast.LENGTH_SHORT).show()
                    true
                }
                R.id.action_categories -> {
                    // FIXED: Category menu works properly
                    val intent = Intent(this, CategoryMenuActivity::class.java)
                    startActivity(intent)
                    Toast.makeText(this, "Opening categories", Toast.LENGTH_SHORT).show()
                    true
                }
                else -> false
            }
        }
        popupMenu.show()
    }
}
