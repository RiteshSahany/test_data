package com.cloverproject.wallpaperapp.ui.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.cloverproject.wallpaperapp.databinding.ItemColorCardBinding
import com.cloverproject.wallpaperapp.data.model.ColorItem
import com.cloverproject.wallpaperapp.data.model.ColorWithCount

class ColorCardAdapter(
    private val itemClickListener: (ColorItem) -> Unit
) : RecyclerView.Adapter<ColorCardAdapter.ColorCardViewHolder>() {

    private val colors = mutableListOf<ColorWithCount>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ColorCardViewHolder {
        val binding = ItemColorCardBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ColorCardViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ColorCardViewHolder, position: Int) {
        holder.bind(colors[position])
    }

    override fun getItemCount(): Int = colors.size

    inner class ColorCardViewHolder(
        private val binding: ItemColorCardBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(colorWithCount: ColorWithCount) {
            val (colorItem, count) = colorWithCount

            binding.apply {
                textColorName.text = colorItem.name
                textColorCount.text = "$count wallpapers"

                // Set the background color
                colorBackground.setBackgroundColor(colorItem.colorValue)

                root.setOnClickListener {
                    itemClickListener(colorItem)
                }
            }
        }
    }

    fun updateColors(newColors: List<ColorWithCount>) {
        colors.clear()
        colors.addAll(newColors)
        notifyDataSetChanged()
    }
}
