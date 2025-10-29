package com.cloverproject.wallpaperapp.ui.activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import com.cloverproject.wallpaperapp.databinding.ActivityColorWallpapersBinding
import com.cloverproject.wallpaperapp.ui.adapter.WallpaperAdapter
import com.cloverproject.wallpaperapp.ui.viewmodel.ColorWallpaperViewModel

class ColorWallpapersActivity : AppCompatActivity() {

    private lateinit var binding: ActivityColorWallpapersBinding
    private lateinit var viewModel: ColorWallpaperViewModel
    private lateinit var wallpaperAdapter: WallpaperAdapter

    companion object {
        const val EXTRA_COLOR_ID = "color_id"
        const val EXTRA_COLOR_NAME = "color_name"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityColorWallpapersBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val colorId = intent.getStringExtra(EXTRA_COLOR_ID) ?: ""
        val colorName = intent.getStringExtra(EXTRA_COLOR_NAME) ?: ""

        setupToolbar(colorName)
        setupRecyclerView()
        setupViewModel(colorId, colorName)
        observeViewModel()
    }

    private fun setupToolbar(colorName: String) {
        binding.toolbarTitle.text = "$colorName Wallpapers"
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
            layoutManager = GridLayoutManager(this@ColorWallpapersActivity, 2)
            adapter = wallpaperAdapter
        }
    }

    private fun setupViewModel(colorId: String, colorName: String) {
        viewModel = ViewModelProvider(this)[ColorWallpaperViewModel::class.java]
        viewModel.loadWallpapersByColor(colorId, colorName)
    }

    private fun observeViewModel() {
        viewModel.wallpapers.observe(this) { wallpapers ->
            wallpaperAdapter.updateWallpapers(wallpapers)
        }

        viewModel.isLoading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }
    }
}
