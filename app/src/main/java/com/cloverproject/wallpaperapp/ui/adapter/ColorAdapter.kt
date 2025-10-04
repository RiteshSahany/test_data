package com.cloverproject.wallpaperapp.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.cloverproject.wallpaperapp.databinding.ItemColorBinding

class ColorAdapter(
    private val colors: List<Pair<String, Int>>, // Pair<ColorName, ColorValue>
    private val itemClickListener: (String) -> Unit
) : RecyclerView.Adapter<ColorAdapter.ColorViewHolder>() {

    inner class ColorViewHolder(private val binding: ItemColorBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(colorPair: Pair<String, Int>) {
            binding.colorCard.setBackgroundColor(colorPair.second)
            binding.colorName.text = colorPair.first
            binding.root.setOnClickListener {
                itemClickListener(colorPair.first)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ColorViewHolder {
        val binding = ItemColorBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ColorViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ColorViewHolder, position: Int) {
        holder.bind(colors[position])
    }

    override fun getItemCount(): Int = colors.size
}
