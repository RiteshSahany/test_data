package com.cloverproject.wallpaperapp.data.model

import android.net.Uri
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.cloverproject.wallpaperapp.data.converter.UriConverter
import com.cloverproject.wallpaperapp.data.converter.StringListConverter
import android.os.Parcelable
import kotlinx.parcelize.Parcelize
// Wallpaper.kt
@Entity(tableName = "wallpapers")
@TypeConverters(UriConverter::class, StringListConverter::class)
@Parcelize
data class Wallpaper(
    @PrimaryKey val id: String,
    val imageUri: Uri,
    val categoryId: String,
    val colors: List<String>,
    val isTrending: Boolean = false,
    val isLive: Boolean = false,
    val title: String = "",
    val description: String = "",
    val isFavorite: Boolean = false
) : Parcelable

