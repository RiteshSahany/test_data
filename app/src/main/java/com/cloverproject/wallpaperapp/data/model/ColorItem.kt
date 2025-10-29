package com.cloverproject.wallpaperapp.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class ColorItem(
    val id: String,
    val name: String,
    val hexColor: String,
    val colorValue: Int
) : Parcelable

data class ColorWithCount(
    val colorItem: ColorItem,
    val wallpaperCount: Int
)
