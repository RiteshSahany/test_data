package com.cloverproject.wallpaperapp.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "collections")
data class Collection(
    @PrimaryKey val id: String,
    val name: String,
    val thumbnailUri: String, // or Uri with converter if you use Uri
    val wallpaperCount: Int
)
