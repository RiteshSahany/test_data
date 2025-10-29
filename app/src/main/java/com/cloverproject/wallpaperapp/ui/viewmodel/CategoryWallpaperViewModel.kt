package com.cloverproject.wallpaperapp.ui.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cloverproject.wallpaperapp.data.model.Wallpaper
import com.cloverproject.wallpaperapp.data.remote.FirebaseWallpaperService
import kotlinx.coroutines.launch

class CategoryWallpaperViewModel(
    private val context: Context
) : ViewModel() {

    private val firebaseService = FirebaseWallpaperService.getInstance()

    private val _wallpapers = MutableLiveData<List<Wallpaper>>()
    val wallpapers: LiveData<List<Wallpaper>> = _wallpapers

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    fun loadWallpapersByCategory(categoryId: String) {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                Log.d("CategoryWallpaperVM", "Loading wallpapers for category: $categoryId")
                val wallpapersList = firebaseService.getWallpapersByCategory(categoryId)
                Log.d("CategoryWallpaperVM", "Loaded ${wallpapersList.size} wallpapers")
                _wallpapers.value = wallpapersList
                _isLoading.value = false
            } catch (e: Exception) {
                Log.e("CategoryWallpaperVM", "Error loading wallpapers: ${e.message}", e)
                _wallpapers.value = emptyList()
                _isLoading.value = false
            }
        }
    }
}
