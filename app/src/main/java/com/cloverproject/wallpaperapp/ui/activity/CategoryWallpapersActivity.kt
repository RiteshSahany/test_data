package com.cloverproject.wallpaperapp.ui.activity

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import com.cloverproject.wallpaperapp.data.model.Wallpaper
import com.cloverproject.wallpaperapp.databinding.ActivityCategoryWallpapersBinding
import com.cloverproject.wallpaperapp.ui.adapter.WallpaperAdapter
import com.cloverproject.wallpaperapp.ui.viewmodel.CategoryWallpaperViewModel
import com.cloverproject.wallpaperapp.ui.viewmodel.ViewModelFactory

class CategoryWallpapersActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCategoryWallpapersBinding
    private lateinit var viewModel: CategoryWallpaperViewModel
    private lateinit var wallpaperAdapter: WallpaperAdapter

    companion object {
        const val EXTRA_CATEGORY_ID = "category_id"
        const val EXTRA_CATEGORY_NAME = "category_name"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCategoryWallpapersBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val categoryId = intent.getStringExtra(EXTRA_CATEGORY_ID) ?: ""
        val categoryName = intent.getStringExtra(EXTRA_CATEGORY_NAME) ?: ""

        setupToolbar(categoryName)
        setupRecyclerView()
        setupViewModel(categoryId)
        observeViewModel()
    }

    private fun setupToolbar(categoryName: String) {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            title = categoryName
        }
    }

    private fun setupRecyclerView() {
        wallpaperAdapter = WallpaperAdapter(
            wallpapers = mutableListOf(),
            itemClickListener = { wallpaper ->
                val intent = Intent(this, PreviewActivity::class.java).apply {
                    putExtra("wallpaper", wallpaper as android.os.Parcelable)
                }
                startActivity(intent)
            }
        )

        binding.recyclerViewWallpapers.apply {
            layoutManager = GridLayoutManager(this@CategoryWallpapersActivity, 2)
            adapter = wallpaperAdapter
        }
    }

    private fun setupViewModel(categoryId: String) {
        val factory = ViewModelFactory.create(this)
        viewModel = ViewModelProvider(this, factory)[CategoryWallpaperViewModel::class.java]
        viewModel.loadWallpapersByCategory(categoryId)
    }

    private fun observeViewModel() {
        viewModel.wallpapers.observe(this) { wallpapers ->
            wallpaperAdapter.updateWallpapers(wallpapers)
        }

        viewModel.isLoading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading)
                android.view.View.VISIBLE else android.view.View.GONE
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
