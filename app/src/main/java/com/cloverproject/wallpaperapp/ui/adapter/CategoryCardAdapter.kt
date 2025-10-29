package com.cloverproject.wallpaperapp.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.cloverproject.wallpaperapp.R
import com.cloverproject.wallpaperapp.databinding.ItemCategoryCardBinding
import com.cloverproject.wallpaperapp.data.model.Category

data class CategoryWithCount(
    val category: Category,
    val wallpaperCount: Int
)

class CategoryCardAdapter(
    private val itemClickListener: (Category) -> Unit
) : RecyclerView.Adapter<CategoryCardAdapter.CategoryCardViewHolder>() {

    private val categories = mutableListOf<CategoryWithCount>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryCardViewHolder {
        val binding = ItemCategoryCardBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return CategoryCardViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CategoryCardViewHolder, position: Int) {
        holder.bind(categories[position])
    }

    override fun getItemCount(): Int = categories.size

    inner class CategoryCardViewHolder(
        private val binding: ItemCategoryCardBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(categoryWithCount: CategoryWithCount) {
            val (category, count) = categoryWithCount

            binding.apply {
                textCategoryTitle.text = category.name
                textCategoryCount.text = "$count wallpapers"

                // Load background image with rounded corners
                Glide.with(imgCategoryBackground.context)
                    .load(category.thumbnailUri)
                    .transform(CenterCrop(), RoundedCorners(32)) // 16dp corner radius
                    .placeholder(R.drawable.ic_favorite) // Placeholder while loading
                    .error(R.drawable.ic_error) // Error image if load fails
                    .into(imgCategoryBackground)

                root.setOnClickListener {
                    itemClickListener(category)
                }
            }
        }
    }

    fun updateCategories(newCategories: List<CategoryWithCount>) {
        categories.clear()
        categories.addAll(newCategories)
        notifyDataSetChanged()
    }
}
