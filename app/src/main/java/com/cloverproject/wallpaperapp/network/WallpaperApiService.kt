package com.cloverproject.wallpaperapp.network

import com.cloverproject.wallpaperapp.data.model.Wallpaper
import android.net.Uri

object WallpaperApiService {

    // Mock function that returns sample wallpapers
    fun fetchWallpapers(): List<Wallpaper> {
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
}
