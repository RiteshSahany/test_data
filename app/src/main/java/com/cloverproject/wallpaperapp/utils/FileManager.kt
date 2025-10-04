package com.cloverproject.wallpaperapp.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Environment
import com.cloverproject.wallpaperapp.data.model.Wallpaper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.URL

class FileManager(private val context: Context) {

    suspend fun downloadWallpaper(wallpaper: Wallpaper): File = withContext(Dispatchers.IO) {
        // FIX: Use imageUri instead of imageUrl
        val url = URL(wallpaper.imageUri.toString())
        val bitmap = BitmapFactory.decodeStream(url.openConnection().getInputStream())

        // FIX: Use id as title if title is null
        val wallpaperTitle = wallpaper.title ?: "Wallpaper_${wallpaper.id}"
        val fileName = "${wallpaperTitle.replace(" ", "_")}_${wallpaper.id}.jpg"
        val directory = File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), "Wallpapers")

        if (!directory.exists()) {
            directory.mkdirs()
        }

        val file = File(directory, fileName)
        val outputStream = FileOutputStream(file)

        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, outputStream)
        outputStream.flush()
        outputStream.close()

        file
    }

    suspend fun saveToGallery(bitmap: Bitmap, fileName: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val directory = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "Wallpapers")
            if (!directory.exists()) {
                directory.mkdirs()
            }

            val file = File(directory, fileName)
            val outputStream = FileOutputStream(file)
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, outputStream)
            outputStream.close()

            true
        } catch (e: Exception) {
            false
        }
    }
}
