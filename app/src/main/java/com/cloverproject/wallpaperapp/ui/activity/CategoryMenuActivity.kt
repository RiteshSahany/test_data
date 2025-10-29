package com.cloverproject.wallpaperapp.ui.activity

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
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
            Category("4", "Space", "android.resource://com.cloverproject.wallpaperapp/drawable/ic_favorite")
        )

        categoryAdapter = CategoryAdapter { category ->
            // Open CategoryWallpapersActivity with proper data
            val intent = Intent(this, CategoryWallpapersActivity::class.java).apply {
                putExtra(CategoryWallpapersActivity.EXTRA_CATEGORY_ID, category.id)
                putExtra(CategoryWallpapersActivity.EXTRA_CATEGORY_NAME, category.name)
            }
            startActivity(intent)
        }

        binding.recyclerCategories.apply {
            layoutManager = GridLayoutManager(this@CategoryMenuActivity, 2)
            adapter = categoryAdapter
        }

        categoryAdapter.updateCategories(categories)  // Add this line
    }

}
