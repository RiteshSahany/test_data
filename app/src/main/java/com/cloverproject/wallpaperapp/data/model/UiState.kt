package com.cloverproject.wallpaperapp.data.model

sealed class UiState {
    object Loading : UiState()
    data class Success(
        val wallpapers: List<Wallpaper> = emptyList(),
        val categories: List<Category> = emptyList()
    ) : UiState()
    data class Error(val throwable: Throwable) : UiState()
}
