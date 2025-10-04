package com.cloverproject.wallpaperapp.data.utils

import android.content.Context
import android.content.SharedPreferences
import com.cloverproject.wallpaperapp.data.model.Wallpaper

class FavoriteManager private constructor(context: Context) {

    private val preferences: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREFS_NAME = "favorite_prefs"

        @Volatile
        private var INSTANCE: FavoriteManager? = null

        fun getInstance(context: Context): FavoriteManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: FavoriteManager(context.applicationContext).also { INSTANCE = it }
            }
        }

        // Static methods for repository compatibility
        fun addFavorite(context: Context, wallpaper: Wallpaper) {
            getInstance(context).addFavoriteWallpaper(wallpaper)
        }

        fun removeFavorite(context: Context, wallpaperId: String) {
            getInstance(context).removeFavoriteWallpaper(wallpaperId)
        }

        fun getFavorites(context: Context): List<Wallpaper> {
            return getInstance(context).getAllFavoriteWallpapers()
        }

        fun isFavorite(context: Context, wallpaperId: String): Boolean {
            return getInstance(context).isFavorite(wallpaperId)
        }
    }

    fun isFavorite(wallpaperId: String): Boolean {
        return preferences.getBoolean(wallpaperId, false)
    }

    fun toggleFavorite(wallpaperId: String): Boolean {
        val current = isFavorite(wallpaperId)
        preferences.edit().putBoolean(wallpaperId, !current).apply()
        return !current
    }

    fun getAllFavoriteIds(): Set<String> {
        val allPrefs = preferences.all
        return allPrefs.filter { (_, value) -> value == true }.keys.toSet()
    }

    // ADD: Missing methods for repository
    fun addFavoriteWallpaper(wallpaper: Wallpaper) {
        preferences.edit().putBoolean(wallpaper.id, true).apply()
    }

    fun removeFavoriteWallpaper(wallpaperId: String) {
        preferences.edit().putBoolean(wallpaperId, false).apply()
    }

    fun getAllFavoriteWallpapers(): List<Wallpaper> {
        val favoriteIds = getAllFavoriteIds()
        // Return sample wallpapers that match favorite IDs
        return getSampleWallpapers().filter { favoriteIds.contains(it.id) }
    }

    private fun getSampleWallpapers(): List<Wallpaper> {
        return listOf(
            Wallpaper(
                id = "1",
                imageUri = android.net.Uri.parse("android.resource://com.cloverproject.wallpaperapp/drawable/wallpaper1"),
                categoryId = "1",
                colors = listOf("green", "blue", "nature"),
                isTrending = true,
                isLive = false,
                title = "Green Nature",
                description = "Beautiful green nature wallpaper"
            ),
            Wallpaper(
                id = "2",
                imageUri = android.net.Uri.parse("android.resource://com.cloverproject.wallpaperapp/drawable/wallpaper2"),
                categoryId = "2",
                colors = listOf("blue", "purple", "abstract"),
                isTrending = false,
                isLive = true,
                title = "Blue Abstract",
                description = "Abstract blue and purple design"
            ),
            Wallpaper(
                id = "3",
                imageUri = android.net.Uri.parse("android.resource://com.cloverproject.wallpaperapp/drawable/wallpaper3"),
                categoryId = "3",
                colors = listOf("orange", "yellow", "animal"),
                isTrending = true,
                isLive = false,
                title = "Animal Kingdom",
                description = "Wildlife animal wallpaper"
            ),
            Wallpaper(
                id = "4",
                imageUri = android.net.Uri.parse("android.resource://com.cloverproject.wallpaperapp/drawable/wallpaper4"),
                categoryId = "4",
                colors = listOf("black", "blue", "space"),
                isTrending = false,
                isLive = true,
                title = "Space Galaxy",
                description = "Deep space galaxy view"
            )
        )
    }
}
