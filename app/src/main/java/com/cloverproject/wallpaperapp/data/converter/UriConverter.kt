package com.cloverproject.wallpaperapp.data.converter

import android.net.Uri
import androidx.room.TypeConverter

// Should look like this:
class UriConverter {
    @TypeConverter
    fun fromUri(uri: Uri?): String? {
        return uri?.toString()
    }

    @TypeConverter
    fun toUri(uriString: String?): Uri? {
        return if (uriString.isNullOrEmpty()) null else Uri.parse(uriString)
    }
}

