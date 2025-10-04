package com.cloverproject.wallpaperapp.ui.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cloverproject.wallpaperapp.data.model.Wallpaper
import com.cloverproject.wallpaperapp.data.utils.FavoriteManager
import kotlinx.coroutines.launch

class MainViewModel(
    private val context: Context
) : ViewModel() {

    private val _wallpapers = MutableLiveData<List<Wallpaper>>()
    val wallpapers: LiveData<List<Wallpaper>> = _wallpapers

    private val _trendingWallpapers = MutableLiveData<List<Wallpaper>>()
    val trendingWallpapers: LiveData<List<Wallpaper>> = _trendingWallpapers

    private val _liveWallpapers = MutableLiveData<List<Wallpaper>>()
    val liveWallpapers: LiveData<List<Wallpaper>> = _liveWallpapers

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _searchResults = MutableLiveData<List<Wallpaper>>()
    val searchResults: LiveData<List<Wallpaper>> = _searchResults

    private var allWallpapers = mutableListOf<Wallpaper>()
    private var totalDownloads = 0

    private val favoriteManager = FavoriteManager.getInstance(context)

    init {
        loadWallpapers()
    }

    fun loadWallpapers() {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                // Sample wallpapers - replace with actual data loading
                allWallpapers = mutableListOf(
                    Wallpaper(
                        id = "1",
                        imageUri = Uri.parse("android.resource://com.cloverproject.wallpaperapp/drawable/wallpaper1"),
                        categoryId = "nature",
                        colors = listOf("green", "blue", "nature"),
                        isTrending = true,
                        isLive = false,
                        title = "Beautiful Nature",
                        description = "A stunning nature wallpaper with mountains and lakes"
                    ),
                    Wallpaper(
                        id = "2",
                        imageUri = Uri.parse("android.resource://com.cloverproject.wallpaperapp/drawable/wallpaper2"),
                        categoryId = "abstract",
                        colors = listOf("purple", "blue", "abstract"),
                        isTrending = false,
                        isLive = true,
                        title = "Abstract Art",
                        description = "Modern abstract design with flowing colors"
                    ),
                    Wallpaper(
                        id = "3",
                        imageUri = Uri.parse("android.resource://com.cloverproject.wallpaperapp/drawable/wallpaper3"),
                        categoryId = "animals",
                        colors = listOf("orange", "yellow", "animal"),
                        isTrending = true,
                        isLive = false,
                        title = "Wildlife Safari",
                        description = "Amazing wildlife photography from African safari"
                    ),
                    Wallpaper(
                        id = "4",
                        imageUri = Uri.parse("android.resource://com.cloverproject.wallpaperapp/drawable/wallpaper4"),
                        categoryId = "space",
                        colors = listOf("black", "blue", "space"),
                        isTrending = false,
                        isLive = true,
                        title = "Deep Space",
                        description = "Breathtaking view of distant galaxies and nebulae"
                    )
                )

                _wallpapers.value = allWallpapers.toList()
                _trendingWallpapers.value = allWallpapers.filter { it.isTrending }
                _liveWallpapers.value = allWallpapers.filter { it.isLive }

                _isLoading.value = false
            } catch (e: Exception) {
                _isLoading.value = false
                // Handle error
            }
        }
    }

    fun searchWallpapers(query: String) {
        viewModelScope.launch {
            if (query.isEmpty()) {
                _searchResults.value = emptyList()
                return@launch
            }

            val filtered = allWallpapers.filter { wallpaper ->
                wallpaper.title.contains(query, ignoreCase = true) ||
                        wallpaper.description.contains(query, ignoreCase = true) ||
                        wallpaper.colors.any { it.contains(query, ignoreCase = true) }
            }
            _searchResults.value = filtered
        }
    }

    fun toggleFavorite(wallpaper: Wallpaper) {
        viewModelScope.launch {
            favoriteManager.toggleFavorite(wallpaper.id)
            // Refresh current lists if needed
            refreshWallpapers()
        }
    }

    fun isWallpaperFavorite(wallpaperId: String): Boolean {
        return favoriteManager.isFavorite(wallpaperId)
    }

    fun refreshWallpapers() {
        loadWallpapers()
    }

    fun incrementDownloadCount(wallpaper: Wallpaper) {
        totalDownloads++
        // Update wallpaper download count if you have that property
    }

    fun getTotalDownloads(): Int = totalDownloads

    fun getWallpapersByCategory(categoryId: String): List<Wallpaper> {
        return allWallpapers.filter { it.categoryId == categoryId }
    }
}
