package com.cloverproject.wallpaperapp.ui.activity


import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.cloverproject.wallpaperapp.databinding.ActivityColorBrowseBinding
import com.cloverproject.wallpaperapp.ui.adapter.ColorCardAdapter
import com.cloverproject.wallpaperapp.data.model.ColorItem
import com.cloverproject.wallpaperapp.data.model.ColorWithCount

class ColorBrowseActivity : AppCompatActivity() {

    private lateinit var binding: ActivityColorBrowseBinding
    private lateinit var colorAdapter: ColorCardAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityColorBrowseBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        loadColors()
    }


    private fun setupRecyclerView() {
        colorAdapter = ColorCardAdapter { colorItem ->
            // Navigate to color wallpapers
            val intent = Intent(this, ColorWallpapersActivity::class.java).apply {
                putExtra(ColorWallpapersActivity.EXTRA_COLOR_ID, colorItem.id)
                putExtra(ColorWallpapersActivity.EXTRA_COLOR_NAME, colorItem.name)
            }
            startActivity(intent)
        }

        binding.recyclerColors.apply {
            layoutManager = GridLayoutManager(this@ColorBrowseActivity, 2)
            adapter = colorAdapter
        }
    }

    private fun loadColors() {
        // Popular colors with wallpaper counts
        val colors = listOf(
            ColorWithCount(
                ColorItem("red", "Red", "#F44336", Color.parseColor("#F44336")),
                12
            ),
            ColorWithCount(
                ColorItem("blue", "Blue", "#2196F3", Color.parseColor("#2196F3")),
                18
            ),
            ColorWithCount(
                ColorItem("green", "Green", "#4CAF50", Color.parseColor("#4CAF50")),
                15
            ),
            ColorWithCount(
                ColorItem("purple", "Purple", "#9C27B0", Color.parseColor("#9C27B0")),
                9
            ),
            ColorWithCount(
                ColorItem("orange", "Orange", "#FF9800", Color.parseColor("#FF9800")),
                8
            ),
            ColorWithCount(
                ColorItem("pink", "Pink", "#E91E63", Color.parseColor("#E91E63")),
                6
            ),
            ColorWithCount(
                ColorItem("teal", "Teal", "#009688", Color.parseColor("#009688")),
                11
            ),
            ColorWithCount(
                ColorItem("indigo", "Indigo", "#3F51B5", Color.parseColor("#3F51B5")),
                7
            ),
            ColorWithCount(
                ColorItem("yellow", "Yellow", "#FFEB3B", Color.parseColor("#FFEB3B")),
                5
            ),
            ColorWithCount(
                ColorItem("black", "Black", "#212121", Color.parseColor("#212121")),
                20
            )
        )

        colorAdapter.updateColors(colors)
    }
}
