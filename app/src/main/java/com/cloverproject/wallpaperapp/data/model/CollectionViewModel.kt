package com.cloverproject.wallpaperapp.data.model

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class CollectionViewModel : ViewModel() {

    private val _collections = MutableLiveData<List<Collection>>()
    val collections: LiveData<List<Collection>> = _collections

    init {
        loadSampleCollections()
    }

    private fun loadSampleCollections() {
        val sampleCollections = listOf(
            Collection(
                id = "1",
                name = "Nature",
                thumbnailUri = "android.resource://com.cloverproject.wallpaperapp/drawable/wallpaper1",
                wallpaperCount = 25
            ),
            Collection(
                id = "2",
                name = "Abstract",
                thumbnailUri = "android.resource://com.cloverproject.wallpaperapp/drawable/wallpaper2",
                wallpaperCount = 18
            ),
            Collection(
                id = "3",
                name = "Animals",
                thumbnailUri = "android.resource://com.cloverproject.wallpaperapp/drawable/wallpaper3",
                wallpaperCount = 32
            ),
            Collection(
                id = "4",
                name = "Space",
                thumbnailUri = "android.resource://com.cloverproject.wallpaperapp/drawable/wallpaper4",
                wallpaperCount = 15
            )
        )
        _collections.value = sampleCollections
    }

    fun refreshCollections() {
        loadSampleCollections()
    }
}
