package com.cloverproject.wallpaperapp.ui.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cloverproject.wallpaperapp.data.model.Wallpaper
import com.cloverproject.wallpaperapp.data.remote.FirebaseWallpaperService
import com.cloverproject.wallpaperapp.data.repository.WallpaperRepository
import kotlinx.coroutines.launch

class MainViewModel(repository: WallpaperRepository, private val context: Context) : ViewModel() {

    private val firebaseService = FirebaseWallpaperService.getInstance()

    private val _wallpapers = MutableLiveData<List<Wallpaper>>()
    val wallpapers: LiveData<List<Wallpaper>> = _wallpapers

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    init {
        loadWallpapers()
    }

    fun loadWallpapers() {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                Log.d("MainViewModel", "Loading wallpapers from Firebase...")
                val allWallpapers = firebaseService.getAllWallpapers()
                Log.d("MainViewModel", "Loaded ${allWallpapers.size} wallpapers")
                _wallpapers.value = allWallpapers
                _isLoading.value = false
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error loading wallpapers: ${e.message}", e)
                _wallpapers.value = emptyList()
                _isLoading.value = false
            }
        }
    }
}
