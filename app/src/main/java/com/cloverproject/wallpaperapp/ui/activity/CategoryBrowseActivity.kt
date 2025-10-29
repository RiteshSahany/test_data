package com.cloverproject.wallpaperapp.ui.activity

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.cloverproject.wallpaperapp.databinding.ActivityCategoryBrowseBinding
import com.cloverproject.wallpaperapp.ui.adapter.CategoryCardAdapter
import com.cloverproject.wallpaperapp.ui.adapter.CategoryWithCount
import com.cloverproject.wallpaperapp.data.model.Category

class CategoryBrowseActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCategoryBrowseBinding
    private lateinit var categoryAdapter: CategoryCardAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCategoryBrowseBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        loadCategories()
    }
    

    private fun setupRecyclerView() {
        categoryAdapter = CategoryCardAdapter { category ->
            // Navigate to category wallpapers
            val intent = Intent(this, CategoryWallpapersActivity::class.java).apply {
                putExtra(CategoryWallpapersActivity.EXTRA_CATEGORY_ID, category.id)
                putExtra(CategoryWallpapersActivity.EXTRA_CATEGORY_NAME, category.name)
            }
            startActivity(intent)
        }

        binding.recyclerCategories.apply {
            layoutManager = GridLayoutManager(this@CategoryBrowseActivity, 2)
            adapter = categoryAdapter
        }
    }

    private fun loadCategories() {
        // Updated categories with correct Firebase IDs
        val categories = listOf(
            CategoryWithCount(
                Category(
                    "nature",  // ✅ Changed from "1" to "nature"
                    "Nature",
                    "https://i.pinimg.com/736x/f9/24/cd/f924cd317aac6be58e6c200904d93310.jpg"
                ),
                5
            ),
            CategoryWithCount(
                Category(
                    "abstract",  // ✅ Changed from "2" to "abstract"
                    "Abstract",
                    "https://i.pinimg.com/1200x/6f/c5/47/6fc54773afd40c39a294de8429e44c04.jpg"
                ),
                3
            ),
            CategoryWithCount(
                Category(
                    "animals",  // ✅ Changed from "3" to "animals"
                    "Animals",
                    "https://i.pinimg.com/736x/5e/ec/69/5eec694272229a205e05ab78d1e9e681.jpg"
                ),
                4
            ),
            CategoryWithCount(
                Category(
                    "space",  // ✅ Changed from "4" to "space"
                    "Space",
                    "https://i.pinimg.com/736x/a4/c9/d0/a4c9d0204fd22444e92f48993aa85384.jpg"
                ),
                2
            ),
            CategoryWithCount(
                Category(
                    "city",  // ✅ Changed from "5" to "city"
                    "City",
                    "https://i.pinimg.com/1200x/f5/6d/33/f56d33d69405f670591b18ef8f28ff6b.jpg"
                ),
                6
            ),
            CategoryWithCount(
                Category(
                    "minimal",  // ✅ Changed from "6" to "minimal"
                    "Minimal",
                    "https://i.pinimg.com/736x/f1/d2/43/f1d243cbc0f4f98f19fb383631d9fb57.jpg"
                ),
                8
            )
        )

        categoryAdapter.updateCategories(categories)
    }
}
