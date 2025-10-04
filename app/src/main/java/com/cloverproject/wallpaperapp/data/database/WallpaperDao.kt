package com.cloverproject.wallpaperapp.data.database

import androidx.room.*
import com.cloverproject.wallpaperapp.data.model.Wallpaper

@Dao
interface WallpaperDao {

    @Query("SELECT * FROM wallpapers WHERE isTrending = 1")
    fun getTrendingWallpapers(): List<Wallpaper>

    @Query("SELECT * FROM wallpapers WHERE isLive = 1")
    suspend fun getLiveWallpapers(): List<Wallpaper>

    @Query("SELECT * FROM wallpapers")
    suspend fun getAllWallpapers(): List<Wallpaper>

    @Query("SELECT * FROM wallpapers WHERE categoryId = :categoryId")
    suspend fun getWallpapersByCategory(categoryId: String): List<Wallpaper>

    @Query("SELECT * FROM wallpapers WHERE id = :wallpaperId")
    suspend fun getWallpaperById(wallpaperId: String): Wallpaper?

    @Query("SELECT * FROM wallpapers WHERE colors LIKE '%' || :colorName || '%'")
    suspend fun getWallpapersByColor(colorName: String): List<Wallpaper>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWallpapers(wallpapers: List<Wallpaper>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWallpaper(wallpaper: Wallpaper)

    @Delete
    suspend fun deleteWallpaper(wallpaper: Wallpaper)

    @Query("DELETE FROM wallpapers")
    suspend fun clearAllWallpapers()

    @Update
    suspend fun update(wallpaper: Wallpaper)

}
