package com.cloverproject.wallpaperapp.ui.viewmodel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cloverproject.wallpaperapp.data.model.Wallpaper
import com.cloverproject.wallpaperapp.data.remote.FirebaseWallpaperService
import kotlinx.coroutines.launch

class ColorWallpaperViewModel : ViewModel() {

    private val firebaseService = FirebaseWallpaperService.getInstance()

    private val _wallpapers = MutableLiveData<List<Wallpaper>>()
    val wallpapers: LiveData<List<Wallpaper>> = _wallpapers

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    fun loadWallpapersByColor(colorId: String, colorName: String) {
        _isLoading.value = true

        viewModelScope.launch {
            try {
                Log.d("ColorWallpaperVM", "Loading wallpapers for color: $colorName")

                val wallpapers = firebaseService.getWallpapersByColor(colorName.lowercase())

                Log.d("ColorWallpaperVM", "Loaded ${wallpapers.size} wallpapers")

                _wallpapers.value = wallpapers
                _isLoading.value = false

            } catch (e: Exception) {
                Log.e("ColorWallpaperVM", "Error: ${e.message}", e)
                _wallpapers.value = emptyList()
                _isLoading.value = false
            }
        }
    }
}
