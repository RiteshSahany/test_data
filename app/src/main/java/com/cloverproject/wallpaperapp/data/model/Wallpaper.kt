package com.cloverproject.wallpaperapp.data.model

import android.net.Uri
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.cloverproject.wallpaperapp.data.converter.UriConverter
import com.cloverproject.wallpaperapp.data.converter.StringListConverter
import android.os.Parcelable
import com.google.firebase.firestore.IgnoreExtraProperties
import kotlinx.parcelize.Parcelize

@Entity(tableName = "wallpapers")
@TypeConverters(UriConverter::class, StringListConverter::class)
@Parcelize
@IgnoreExtraProperties // This is a good practice to add
data class Wallpaper(
    @PrimaryKey val id: String = "",
    val imageUri: String,// Store as String, convert to Uri in app
    val categoryId: String = "",
    val colors: List<String> = emptyList(),
    val isTrending: Boolean = false,
    val isLive: Boolean = false,
    val title: String = "Untitled",
    val description: String = "",
    val isFavorite: Boolean = false
) : Parcelable {
    // Add a no-argument constructor, which is now automatically generated
    // because all properties have default values.
}