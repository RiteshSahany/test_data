package com.cloverproject.wallpaperapp.ui.activity

import android.graphics.Color
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.cloverproject.wallpaperapp.databinding.ActivityColorMenuBinding
import com.cloverproject.wallpaperapp.ui.adapter.ColorAdapter

class ColorMenuActivity : AppCompatActivity() {

    private lateinit var binding: ActivityColorMenuBinding
    private lateinit var colorAdapter: ColorAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityColorMenuBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupColorRecycler()
    }

    private fun setupColorRecycler() {
        val colors = listOf(
            "Red" to Color.RED,
            "Blue" to Color.BLUE,
            "Green" to Color.GREEN,
            "Yellow" to Color.YELLOW,
            "Purple" to Color.parseColor("#9C27B0"),
            "Orange" to Color.parseColor("#FF5722"),
            "Cyan" to Color.CYAN,
            "Pink" to Color.parseColor("#E91E63")
        )

        colorAdapter = ColorAdapter(colors) { colorName ->
            // Filter wallpapers by selected color and finish activity
            // You can pass the selected color back to MainActivity or handle filtering here
            finish()
        }

        binding.recyclerColors.apply {
            layoutManager = LinearLayoutManager(this@ColorMenuActivity)
            adapter = colorAdapter
        }
    }
}
