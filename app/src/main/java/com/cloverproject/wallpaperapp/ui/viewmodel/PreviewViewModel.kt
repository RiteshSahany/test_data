package com.cloverproject.wallpaperapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cloverproject.wallpaperapp.data.model.UiState
import com.cloverproject.wallpaperapp.data.model.Wallpaper
import com.cloverproject.wallpaperapp.data.repository.WallpaperRepository
import com.cloverproject.wallpaperapp.utils.FileManager
import kotlinx.coroutines.launch

class PreviewViewModel(
    private val repository: WallpaperRepository,
    private val fileManager: FileManager
) : ViewModel() {

    private val _uiState = MutableLiveData<UiState>()
    val uiState: LiveData<UiState> = _uiState

    private var currentWallpaper: Wallpaper? = null

    fun loadWallpaper(wallpaperId: String) {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            try {
                val wallpaper = repository.getWallpaperById(wallpaperId)
                if (wallpaper != null) {
                    currentWallpaper = wallpaper
                    _uiState.value = UiState.Success(listOf(wallpaper)) // Now wallpaper is non-null
                } else {
                    _uiState.value = UiState.Error(Exception("Wallpaper not found"))
                }
            } catch (e: Exception) {
                _uiState.value = UiState.Error(e)
            }
        }
    }

    fun downloadWallpaper() {
        viewModelScope.launch {
            currentWallpaper?.let { wallpaper ->
                try {
                    fileManager.downloadWallpaper(wallpaper)
                    // Optionally update UI to show download success
                } catch (e: Exception) {
                    _uiState.value = UiState.Error(e)
                }
            }
        }
    }

    fun toggleFavorite() {
        viewModelScope.launch {
            currentWallpaper?.let { wallpaper ->
                try {
                    val updatedWallpaper = wallpaper.copy(isFavorite = !wallpaper.isFavorite)
                    repository.updateWallpaper(updatedWallpaper)
                    currentWallpaper = updatedWallpaper
                    _uiState.value = UiState.Success(listOf(updatedWallpaper))
                } catch (e: Exception) {
                    _uiState.value = UiState.Error(e)
                }
            }
        }
    }
}
