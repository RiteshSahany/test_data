package com.cloverproject.wallpaperapp.ui.activity

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.cloverproject.wallpaperapp.databinding.ActivityCategoryMenuBinding
import com.cloverproject.wallpaperapp.ui.adapter.CategoryAdapter
import com.cloverproject.wallpaperapp.data.model.Category

class CategoryMenuActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCategoryMenuBinding
    private lateinit var categoryAdapter: CategoryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCategoryMenuBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupCategoryRecycler()
    }

    private fun setupCategoryRecycler() {
        val categories = listOf(
            Category("1", "Nature", "android.resource://com.cloverproject.wallpaperapp/drawable/ic_favorite"),
            Category("2", "Abstract", "android.resource://com.cloverproject.wallpaperapp/drawable/ic_favorite"),
            Category("3", "Animals", "android.resource://com.cloverproject.wallpaperapp/drawable/ic_favorite"),
            Category("4", "Space", "android.resource://com.cloverproject.wallpaperapp/drawable/ic_favorite"),
            Category("5", "City", "android.resource://com.cloverproject.wallpaperapp/drawable/ic_favorite"),
            Category("6", "Ocean", "android.resource://com.cloverproject.wallpaperapp/drawable/ic_favorite")
        )

        categoryAdapter = CategoryAdapter { category ->
            // Category selected - close activity
            finish()
        }

        binding.recyclerCategories.apply {
            layoutManager = GridLayoutManager(this@CategoryMenuActivity, 2)
            adapter = categoryAdapter
        }

        categoryAdapter.updateCategories(categories)
    }
}
