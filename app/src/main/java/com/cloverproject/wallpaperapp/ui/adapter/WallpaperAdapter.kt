package com.cloverproject.wallpaperapp.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.cloverproject.wallpaperapp.R
import com.cloverproject.wallpaperapp.data.model.Wallpaper
import com.cloverproject.wallpaperapp.databinding.ItemWallpaperBinding

class WallpaperAdapter(
    private val wallpapers: MutableList<Wallpaper>,
    private val itemClickListener: (Wallpaper) -> Unit
) : RecyclerView.Adapter<WallpaperAdapter.WallpaperViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WallpaperViewHolder {
        val binding = ItemWallpaperBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return WallpaperViewHolder(binding)
    }

    override fun onBindViewHolder(holder: WallpaperViewHolder, position: Int) {
        holder.bind(wallpapers[position])
    }

    override fun getItemCount(): Int = wallpapers.size

    fun updateWallpapers(newWallpapers: List<Wallpaper>) {
        wallpapers.clear()
        wallpapers.addAll(newWallpapers)
        notifyDataSetChanged()
    }

    inner class WallpaperViewHolder(
        private val binding: ItemWallpaperBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(wallpaper: Wallpaper) {
            binding.apply {
              Glide.with(imageWallpaper.context)
                    .load(wallpaper.imageUri) // This will now be the download URL from Firebase Storage
                    .placeholder(R.drawable.ic_error)
                    .error(R.drawable.ic_error)
                    .centerCrop()
                    .into(imageWallpaper)

                root.setOnClickListener {
                    itemClickListener(wallpaper)
                }
            }
        }
    }
}
