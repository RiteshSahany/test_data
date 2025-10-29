package com.cloverproject.wallpaperapp.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.cloverproject.wallpaperapp.data.repository.WallpaperRepository // <-- Import repository

class ViewModelFactory private constructor(
    private val repository: WallpaperRepository, // <-- Add repository to constructor
    private val context: Context
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CategoryWallpaperViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CategoryWallpaperViewModel(context as WallpaperRepository as Context) as T
        }
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            // Pass the repository to the MainViewModel's constructor
            return MainViewModel(repository, context) as T // <-- Update this line
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }

    companion object {
        @Volatile
        private var INSTANCE: ViewModelFactory? = null

        // Update the create function to accept the repository
        fun create(repository: WallpaperRepository, context: Context): ViewModelFactory { // <-- Update this line
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: ViewModelFactory(repository, context).also { INSTANCE = it } // <-- Update this line
            }
        }
    }
}