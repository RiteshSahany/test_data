package com.cloverproject.wallpaperapp.ui.activity

import android.content.Intent
import android.util.Log
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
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
import com.cloverproject.wallpaperapp.data.utils.FavoriteManager
import androidx.lifecycle.ViewModelProvider
import com.cloverproject.wallpaperapp.data.repository.WallpaperRepositoryImpl
import com.cloverproject.wallpaperapp.ui.viewmodel.MainViewModel
import com.cloverproject.wallpaperapp.ui.viewmodel.ViewModelFactory
import com.cloverproject.wallpaperapp.data.remote.FirebaseWallpaperService

class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: MainViewModel
    private lateinit var binding: ActivityMainBinding
    private lateinit var wallpaperAdapter: WallpaperAdapter
    private lateinit var categoryAdapter: CategoryAdapter
    private lateinit var favoriteManager: FavoriteManager
    private var allWallpapers = mutableListOf<Wallpaper>()
    private var allCategories = mutableListOf<Category>()
    private var selectedCategoryId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        try {
            favoriteManager = FavoriteManager.getInstance(this)

            // Setup ViewModel with Repository
            val wallpaperRepository = WallpaperRepositoryImpl.create(applicationContext)
            val viewModelFactory = ViewModelFactory.create(wallpaperRepository, this)
            viewModel = ViewModelProvider(this, viewModelFactory)[MainViewModel::class.java]

            setupRecyclerViews()
            setupClickListeners()
            loadSampleCategories() // Keep categories as before

            // Observe Firebase wallpapers instead of sample data
            observeFirebaseWallpapers()

            Toast.makeText(this, "App loaded successfully! 🎉", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
            e.printStackTrace()
        }
    }

    // NEW: Observe Firebase wallpapers
    private fun observeFirebaseWallpapers() {
        viewModel.wallpapers.observe(this) { wallpapers ->
            Log.d("MainActivity", "Received ${wallpapers.size} wallpapers from Firebase")
            allWallpapers.clear()
            allWallpapers.addAll(wallpapers)
            refreshWallpapers()
        }

        viewModel.isLoading.observe(this) { isLoading ->
            // You can add a progressBar to your layout and show/hide it here
            // binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }
    }

    override fun onResume() {
        super.onResume()
    }

    private fun setupRecyclerViews() {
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

        // Updated: Category click now opens CategoryWallpapersActivity
        categoryAdapter = CategoryAdapter { category ->
            if (category.id == "all") {
                // Show all wallpapers
                selectedCategoryId = null
                refreshWallpapers()
            } else {
                // Open CategoryWallpapersActivity for Firebase filtering
                val intent = Intent(this, CategoryWallpapersActivity::class.java).apply {
                    putExtra(CategoryWallpapersActivity.EXTRA_CATEGORY_ID, category.id)
                    putExtra(CategoryWallpapersActivity.EXTRA_CATEGORY_NAME, category.name)
                }
                startActivity(intent)
            }
        }

        binding.categories.apply {
            layoutManager = LinearLayoutManager(this@MainActivity, LinearLayoutManager.HORIZONTAL, false)
            adapter = categoryAdapter
        }
    }

    private fun setupClickListeners() {
        binding.searchBar.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                searchWallpapers(s.toString())
            }
        })

        binding.btnfavorite.setOnClickListener {
            val intent = Intent(this, FavoritesActivity::class.java)
            startActivity(intent)
        }

        binding.btnMenu.setOnClickListener {
            showPopupMenu()
        }

        binding.btnTrending.setOnClickListener {
            filterTrendingWallpapers()
        }

        binding.btnLive.setOnClickListener {
            filterLiveWallpapers()
        }
    }

    private fun loadSampleCategories() {
        val sampleCategories = listOf(
            Category(
                id = "all",
                name = "All",
                thumbnailUri = "android.resource://com.cloverproject.wallpaperapp/drawable/ic_favorite"
            ),
            Category(
                id = "nature",
                name = "Nature",
                thumbnailUri = "android.resource://com.cloverproject.wallpaperapp/drawable/ic_favorite"
            ),
            Category(
                id = "abstract",
                name = "Abstract",
                thumbnailUri = "android.resource://com.cloverproject.wallpaperapp/drawable/ic_favorite"
            ),
            Category(
                id = "animals",
                name = "Animals",
                thumbnailUri = "android.resource://com.cloverproject.wallpaperapp/drawable/ic_favorite"
            ),
            Category(
                id = "space",
                name = "Space",
                thumbnailUri = "android.resource://com.cloverproject.wallpaperapp/drawable/ic_favorite"
            )
        )

        allCategories.clear()
        allCategories.addAll(sampleCategories)
        categoryAdapter.updateCategories(allCategories)
    }

    private fun refreshWallpapers() {
        // Update favorite status from FavoriteManager
        val favoriteIds = favoriteManager.getAllFavoriteIds()
        val updatedWallpapers = allWallpapers.map { wallpaper ->
            wallpaper.copy(isFavorite = favoriteIds.contains(wallpaper.id))
        }
        allWallpapers.clear()
        allWallpapers.addAll(updatedWallpapers)
        wallpaperAdapter.updateWallpapers(getFilteredWallpapers())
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

    private fun showPopupMenu() {
        val popupMenu = PopupMenu(this, binding.btnMenu)
        popupMenu.menuInflater.inflate(R.menu.main_menu, popupMenu.menu)

        popupMenu.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_settings -> {
                    startActivity(Intent(this, SettingsActivity::class.java))
                    true
                }
                R.id.action_categories -> {
                    startActivity(Intent(this, CategoryBrowseActivity::class.java))
                    true
                }
                R.id.action_colors -> {
                    startActivity(Intent(this, ColorBrowseActivity::class.java))
                    true
                }
                else -> false
            }
        }
        popupMenu.show()
    }
}
