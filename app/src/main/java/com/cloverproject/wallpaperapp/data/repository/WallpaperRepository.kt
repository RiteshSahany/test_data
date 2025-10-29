package com.cloverproject.wallpaperapp.data.repository

import com.cloverproject.wallpaperapp.data.model.Wallpaper
import com.cloverproject.wallpaperapp.data.model.Category

interface WallpaperRepository {

    // Get wallpapers by type
    suspend fun getTrendingWallpapers(): List<Wallpaper>
    suspend fun getLiveWallpapers(): List<Wallpaper>
    suspend fun getAllWallpapers(): List<Wallpaper>

    // Get wallpapers by category and color
    suspend fun getWallpapersByCategory(categoryId: String): List<Wallpaper>
    suspend fun getWallpapersByColor(colorName: String): List<Wallpaper>

    // Search wallpapers
    suspend fun searchWallpapers(query: String): List<Wallpaper>

    // Categories
    suspend fun getAllCategories(): List<Category>
    suspend fun getCategoryById(categoryId: String): Category?

    // Favorites management
    suspend fun addFavorite(wallpaper: Wallpaper)
    suspend fun removeFavorite(wallpaperId: String)
    suspend fun getFavorites(): List<Wallpaper>
    suspend fun isFavorite(wallpaperId: String): Boolean

    // Database operations
    suspend fun insertWallpapers(wallpapers: List<Wallpaper>)
    suspend fun insertCategories(categories: List<Category>)
    suspend fun clearAllWallpapers()
    suspend fun clearAllCategories()

    // Get wallpaper by ID
    suspend fun getWallpaperById(wallpaperId: String): Wallpaper?

    suspend fun updateWallpaper(wallpaper: Wallpaper)

    suspend fun addWallpaper(wallpaper: Wallpaper)


}
