package com.cloverproject.wallpaperapp.ui.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.cloverproject.wallpaperapp.data.model.Wallpaper
import androidx.core.net.toUri

class CategoryWallpaperViewModel(
    private val context: Context
) : ViewModel() {

    private val _wallpapers = MutableLiveData<List<Wallpaper>>()
    val wallpapers: LiveData<List<Wallpaper>> = _wallpapers

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    fun loadWallpapersByCategory(categoryId: String) {
        _isLoading.value = true

        // TODO: Replace with repository fetching logic
        val sampleWallpapers = listOf(
            Wallpaper(
                id = "1",
                imageUri = "android.resource://com.cloverproject.wallpaperapp/drawable/wallpaper1".toUri(),  // Replace with actual Uri
                categoryId = categoryId,
                colors = listOf("blue", "green"),
                isTrending = true,
                isLive = false,
                title = "Sample Wallpaper 1",
                description = "Beautiful nature wallpaper"
            ),
            Wallpaper(
                id = "2",
                imageUri = "android.resource://com.cloverproject.wallpaperapp/drawable/wallpaper2".toUri(),  // Replace with actual Uri
                categoryId = categoryId,
                colors = listOf("purple", "black"),
                isTrending = false,
                isLive = true,
                title = "Sample Wallpaper 2",
                description = "Abstract art wallpaper"
            )
        )

        _wallpapers.value = sampleWallpapers
        _isLoading.value = false
    }
}
