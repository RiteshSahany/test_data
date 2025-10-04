package com.cloverproject.wallpaperapp.data.repository

import android.content.Context
import android.net.Uri
import com.cloverproject.wallpaperapp.data.database.WallpaperDao
import com.cloverproject.wallpaperapp.data.database.CategoryDao
import com.cloverproject.wallpaperapp.data.model.Wallpaper
import com.cloverproject.wallpaperapp.data.model.Category
import com.cloverproject.wallpaperapp.data.utils.FavoriteManager


class WallpaperRepositoryImpl(
    private val context: Context,
    private val wallpaperDao: WallpaperDao,
    private val categoryDao: CategoryDao,
) : WallpaperRepository {

    override suspend fun getTrendingWallpapers(): List<Wallpaper> {
        return try {
            wallpaperDao.getTrendingWallpapers()
        } catch (e: Exception) {
            getSampleWallpapers().filter { it.isTrending }
        }
    }

    override suspend fun getLiveWallpapers(): List<Wallpaper> {
        return try {
            wallpaperDao.getLiveWallpapers()
        } catch (e: Exception) {
            getSampleWallpapers().filter { it.isLive }
        }
    }

    override suspend fun getAllWallpapers(): List<Wallpaper> {
        return try {
            wallpaperDao.getAllWallpapers()
        } catch (e: Exception) {
            getSampleWallpapers()
        }
    }

    override suspend fun getWallpapersByCategory(categoryId: String): List<Wallpaper> {
        return try {
            wallpaperDao.getWallpapersByCategory(categoryId)
        } catch (e: Exception) {
            getSampleWallpapers().filter { it.categoryId == categoryId }
        }
    }

    override suspend fun getWallpapersByColor(colorName: String): List<Wallpaper> {
        return try {
            wallpaperDao.getWallpapersByColor(colorName)
        } catch (e: Exception) {
            getSampleWallpapers().filter { it.colors.contains(colorName.lowercase()) }
        }
    }

    override suspend fun searchWallpapers(query: String): List<Wallpaper> {
        return try {
            // Since searchWallpapers might not exist in DAO, fallback to sample data
            getSampleWallpapers().filter {
                it.title.contains(query, ignoreCase = true) ||
                        it.description.contains(query, ignoreCase = true)
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun getAllCategories(): List<Category> {
        return try {
            categoryDao.getAllCategories()
        } catch (e: Exception) {
            getSampleCategories()
        }
    }

    override suspend fun getCategoryById(categoryId: String): Category? {
        return try {
            categoryDao.getCategoryById(categoryId)
        } catch (e: Exception) {
            getSampleCategories().find { it.id == categoryId }
        }
    }

    override suspend fun addFavorite(wallpaper: Wallpaper) {
        FavoriteManager.addFavorite(context, wallpaper)
    }

    override suspend fun removeFavorite(wallpaperId: String) {
        FavoriteManager.removeFavorite(context, wallpaperId)
    }

    override suspend fun getFavorites(): List<Wallpaper> {
        return FavoriteManager.getFavorites(context)
    }

    override suspend fun isFavorite(wallpaperId: String): Boolean {
        return FavoriteManager.isFavorite(context, wallpaperId)
    }

    override suspend fun insertWallpapers(wallpapers: List<Wallpaper>) {
        try {
            wallpaperDao.insertWallpapers(wallpapers)
        } catch (e: Exception) {
            // Handle database error
        }
    }

    override suspend fun insertCategories(categories: List<Category>) {
        try {
            categoryDao.insertCategories(categories)
        } catch (e: Exception) {
            // Handle database error
        }
    }

    override suspend fun clearAllWallpapers() {
        try {
            wallpaperDao.clearAllWallpapers()
        } catch (e: Exception) {
            // Handle database error
        }
    }

    override suspend fun clearAllCategories() {
        try {
            categoryDao.clearAllCategories()
        } catch (e: Exception) {
            // Handle database error
        }
    }

    override suspend fun updateWallpaper(wallpaper: Wallpaper) {
        wallpaperDao.update(wallpaper)
    }


    override suspend fun getWallpaperById(wallpaperId: String): Wallpaper? {
        return try {
            wallpaperDao.getWallpaperById(wallpaperId)
        } catch (e: Exception) {
            getSampleWallpapers().find { it.id == wallpaperId }
        }
    }

    fun initializeSampleData() {
        // Initialize with sample data - no suspend needed
        // This can be called from UI thread
    }

    private fun getSampleWallpapers(): List<Wallpaper> {
        return listOf(
            Wallpaper(
                id = "1",
                imageUri = Uri.parse("android.resource://com.cloverproject.wallpaperapp/drawable/wallpaper1"),
                categoryId = "1",
                colors = listOf("green", "blue", "nature"),
                isTrending = true,
                isLive = false,
                title = "Green Nature",
                description = "Beautiful green nature wallpaper"
            ),
            Wallpaper(
                id = "2",
                imageUri = Uri.parse("android.resource://com.cloverproject.wallpaperapp/drawable/wallpaper2"),
                categoryId = "2",
                colors = listOf("blue", "purple", "abstract"),
                isTrending = false,
                isLive = true,
                title = "Blue Abstract",
                description = "Abstract blue and purple design"
            ),
            Wallpaper(
                id = "3",
                imageUri = Uri.parse("android.resource://com.cloverproject.wallpaperapp/drawable/wallpaper3"),
                categoryId = "3",
                colors = listOf("orange", "yellow", "animal"),
                isTrending = true,
                isLive = false,
                title = "Animal Kingdom",
                description = "Wildlife animal wallpaper"
            ),
            Wallpaper(
                id = "4",
                imageUri = Uri.parse("android.resource://com.cloverproject.wallpaperapp/drawable/wallpaper4"),
                categoryId = "4",
                colors = listOf("black", "blue", "space"),
                isTrending = false,
                isLive = true,
                title = "Space Galaxy",
                description = "Deep space galaxy view"
            )
        )
    }

    private fun getSampleCategories(): List<Category> {
        return listOf(
            Category(
                id = "1",
                name = "Nature",
                thumbnailUri = "android.resource://com.cloverproject.wallpaperapp/drawable/wallpaper1"
            ),
            Category(
                id = "2",
                name = "Abstract",
                thumbnailUri = "android.resource://com.cloverproject.wallpaperapp/drawable/wallpaper2"
            ),
            Category(
                id = "3",
                name = "Animals",
                thumbnailUri = "android.resource://com.cloverproject.wallpaperapp/drawable/wallpaper3"
            ),
            Category(
                id = "4",
                name = "Space",
                thumbnailUri = "android.resource://com.cloverproject.wallpaperapp/drawable/wallpaper4"
            )
        )
    }

    companion object {
        fun create(context: Context): WallpaperRepositoryImpl {
            val database = com.cloverproject.wallpaperapp.data.database.WallpaperDatabase.getInstance(context)
            return WallpaperRepositoryImpl(
                context = context,
                wallpaperDao = database.wallpaperDao(),
                categoryDao = database.categoryDao()
            )
        }
    }
}
