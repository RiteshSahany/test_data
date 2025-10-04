package com.cloverproject.wallpaperapp.ui.activity

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.cloverproject.wallpaperapp.data.model.CollectionViewModel
import com.cloverproject.wallpaperapp.databinding.ActivityCollectionsBinding
import com.cloverproject.wallpaperapp.ui.adapter.CategoryAdapter


class CollectionsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCollectionsBinding
    private lateinit var viewModel: CollectionViewModel
    private lateinit var categoryAdapter: CategoryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCollectionsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupRecyclerView()
        setupViewModel()
        observeViewModel()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            title = "Collections"
        }
    }

    private fun setupRecyclerView() {
        categoryAdapter = CategoryAdapter { collection ->
            val intent = Intent(this, CategoryWallpapersActivity::class.java).apply {
                putExtra(CategoryWallpapersActivity.EXTRA_CATEGORY_ID, collection.id)
                putExtra(CategoryWallpapersActivity.EXTRA_CATEGORY_NAME, collection.name)
            }
            startActivity(intent)
        }

        binding.recyclerViewCollections.apply {
            layoutManager = LinearLayoutManager(this@CollectionsActivity)
            adapter = categoryAdapter
        }
    }

    private fun setupViewModel() {
        viewModel = ViewModelProvider(this)[CollectionViewModel::class.java]
    }

    private fun observeViewModel() {
        viewModel.collections.observe(this) { collections ->
            val categories = collections.map { collection ->
                // Convert Collection to Category for adapter
                com.cloverproject.wallpaperapp.data.model.Category(
                    id = collection.id,
                    name = collection.name,
                    thumbnailUri = collection.thumbnailUri
                )
            }
            // FIX: Convert List<Category> to MutableList<Category>
            val mutableCategories = categories.toMutableList()
            categoryAdapter.updateCategories(mutableCategories)
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
