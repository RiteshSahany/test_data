package com.cloverproject.wallpaperapp.data.repository

import android.content.Context
import android.net.Uri
import android.util.Log
import com.cloverproject.wallpaperapp.data.database.CategoryDao
import com.cloverproject.wallpaperapp.data.database.WallpaperDao
import com.cloverproject.wallpaperapp.data.model.Category
import com.cloverproject.wallpaperapp.data.model.Wallpaper
import com.cloverproject.wallpaperapp.data.utils.FavoriteManager
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.tasks.await

class WallpaperRepositoryImpl(
    private val context: Context,
    private val wallpaperDao: WallpaperDao,
    private val categoryDao: CategoryDao,
) : WallpaperRepository {

    private val db = Firebase.firestore

    override suspend fun getAllWallpapers(): List<Wallpaper> {
        return try {
            Log.d("FirestoreDebug", "Attempting to fetch all wallpapers from 'nature' group...")
            val snapshot = db.collectionGroup("nature").get().await()
            val wallpapers = snapshot.toObjects(Wallpaper::class.java)
            Log.d("FirestoreDebug", "Successfully fetched ${wallpapers.size} wallpapers.")
            wallpapers
        } catch (e: Exception) {
            Log.e("FirestoreDebug", "Error fetching all wallpapers", e)
            emptyList()
        }
    }

    // THIS FUNCTION IS NOW CORRECTED
    override suspend fun getWallpapersByCategory(categoryId: String): List<Wallpaper> {
        return try {
            Log.d("FirestoreDebug", "Fetching wallpapers for category: $categoryId")
            val snapshot = db.collectionGroup("nature")
                .whereEqualTo("categoryId", categoryId)
                .get().await()
            val wallpapers = snapshot.toObjects(Wallpaper::class.java)
            Log.d("FirestoreDebug", "Found ${wallpapers.size} wallpapers for category $categoryId")
            wallpapers
        } catch (e: Exception) {
            Log.e("FirestoreDebug", "Error fetching wallpapers by category", e)
            emptyList()
        }
    }

    override suspend fun getWallpapersByColor(colorName: String): List<Wallpaper> {
        return try {
            Log.d("FirestoreDebug", "Fetching wallpapers by color: $colorName")
            val snapshot = db.collectionGroup("nature")
                .whereArrayContains("colors", colorName.lowercase())
                .get().await()
            val wallpapers = snapshot.toObjects(Wallpaper::class.java)
            Log.d("FirestoreDebug", "Found ${wallpapers.size} wallpapers with color $colorName")
            wallpapers
        } catch (e: Exception) {
            Log.e("FirestoreDebug", "Error fetching wallpapers by color", e)
            emptyList()
        }
    }

    // --- Other functions from your original file ---

    override suspend fun addWallpaper(wallpaper: Wallpaper) {
        // Implementation
    }

    override suspend fun getTrendingWallpapers(): List<Wallpaper> {
        // Implementation
        return emptyList()
    }

    override suspend fun getLiveWallpapers(): List<Wallpaper> {
        // Implementation
        return emptyList()
    }

    override suspend fun searchWallpapers(query: String): List<Wallpaper> {
        // Implementation
        return emptyList()
    }

    override suspend fun getAllCategories(): List<Category> {
        return getSampleCategories()
    }

    override suspend fun getCategoryById(categoryId: String): Category? {
        return getSampleCategories().find { it.id == categoryId }
    }

    override suspend fun addFavorite(wallpaper: Wallpaper) {
        FavoriteManager.getInstance(context).addFavoriteWallpaper(wallpaper)
    }

    override suspend fun removeFavorite(wallpaperId: String) {
        FavoriteManager.getInstance(context).removeFavoriteWallpaper(wallpaperId)
    }

    override suspend fun getFavorites(): List<Wallpaper> {
        return FavoriteManager.getInstance(context).getAllFavoriteWallpapers()
    }

    override suspend fun isFavorite(wallpaperId: String): Boolean {
        return FavoriteManager.getInstance(context).isFavorite(wallpaperId)
    }

    override suspend fun insertWallpapers(wallpapers: List<Wallpaper>) {
        // Implementation
    }

    override suspend fun insertCategories(categories: List<Category>) {
        // Implementation
    }

    override suspend fun clearAllWallpapers() {
        // Implementation
    }

    override suspend fun clearAllCategories() {
        // Implementation
    }

    override suspend fun updateWallpaper(wallpaper: Wallpaper) {
        // Implementation
    }

    override suspend fun getWallpaperById(wallpaperId: String): Wallpaper? {
        // Implementation
        return null
    }

    private fun getSampleCategories(): List<Category> {
        return listOf(
            Category("1", "Nature", ""),
            Category("2", "Abstract", ""),
            Category("3", "Animals", ""),
            Category("4", "Space", "")
        )
    }

    companion object {
        fun create(context: Context): WallpaperRepositoryImpl {
            val database = com.cloverproject.wallpaperapp.data.database.WallpaperDatabase.getInstance(context)
            return WallpaperRepositoryImpl(
                context.applicationContext,
                database.wallpaperDao(),
                database.categoryDao()
            )
        }
    }
}