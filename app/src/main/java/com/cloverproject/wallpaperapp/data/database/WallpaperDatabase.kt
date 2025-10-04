package com.cloverproject.wallpaperapp.data.database

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import android.content.Context
import androidx.room.TypeConverters
import com.cloverproject.wallpaperapp.data.converter.StringListConverter
import com.cloverproject.wallpaperapp.data.converter.UriConverter
import com.cloverproject.wallpaperapp.data.model.Wallpaper
import com.cloverproject.wallpaperapp.data.model.Category

@Database(entities = [Wallpaper::class, Category::class], version = 1, exportSchema = true)
@TypeConverters(UriConverter::class, StringListConverter::class)
abstract class WallpaperDatabase : RoomDatabase() {
    abstract fun wallpaperDao(): WallpaperDao
    abstract fun categoryDao(): CategoryDao

    companion object {
        @Volatile
        private var INSTANCE: WallpaperDatabase? = null

        fun getInstance(context: Context): WallpaperDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    WallpaperDatabase::class.java,
                    "wallpaper_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
