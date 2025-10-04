package com.cloverproject.wallpaperapp.data.model

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize

@Entity(tableName = "category")
@Parcelize
data class Category(
    @PrimaryKey
    val id: String,
    val name: String,
    val thumbnailUri: String
) : Parcelable
