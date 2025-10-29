package com.cloverproject.wallpaperapp.data.remote

import android.net.Uri
import android.util.Log
import com.cloverproject.wallpaperapp.data.model.Wallpaper
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class FirebaseWallpaperService {

    private val firestore = FirebaseFirestore.getInstance()
    private val TAG = "FirebaseWallpaperService"

    companion object {
        @Volatile
        private var instance: FirebaseWallpaperService? = null

        fun getInstance(): FirebaseWallpaperService {
            return instance ?: synchronized(this) {
                instance ?: FirebaseWallpaperService().also { instance = it }
            }
        }
    }

    // Get wallpapers by category
    suspend fun getWallpapersByCategory(categoryId: String): List<Wallpaper> {
        return try {
            Log.d(TAG, "Fetching wallpapers for category: $categoryId")

            val snapshot = firestore.collection("wallpapers")
                .whereEqualTo("categoryId", categoryId)
                .get()
                .await()

            val wallpapers = snapshot.documents.mapNotNull { doc ->
                try {
                    val imageUrlString: String? = doc.getString("imageUrl")

                    if (!imageUrlString.isNullOrEmpty()) {
                        Wallpaper(
                            id = doc.id,
                            imageUri = imageUrlString,
                            categoryId = doc.getString("categoryId") ?: "",
                            colors = (doc.get("colors") as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                            isTrending = doc.getBoolean("isTrending") ?: false,
                            isLive = doc.getBoolean("isLive") ?: false,
                            title = doc.getString("title") ?: "",
                            description = doc.getString("description") ?: "",
                            isFavorite = doc.getBoolean("isFavorite") ?: false
                        )
                    } else {
                        Log.w(TAG, "Document ${doc.id} missing imageUrl")
                        null
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error parsing wallpaper ${doc.id}: ${e.message}")
                    null
                }
            }

            Log.d(TAG, "Found ${wallpapers.size} wallpapers for category $categoryId")
            wallpapers

        } catch (e: Exception) {
            Log.e(TAG, "Error fetching category wallpapers: ${e.message}", e)
            emptyList()
        }
    }

    // Get wallpapers by color
    suspend fun getWallpapersByColor(colorName: String): List<Wallpaper> {
        return try {
            Log.d(TAG, "Fetching wallpapers for color: $colorName")

            val snapshot = firestore.collection("wallpapers")
                .whereArrayContains("colors", colorName.lowercase())
                .get()
                .await()

            val wallpapers = snapshot.documents.mapNotNull { doc ->
                try {
                    val imageUrlString: String? = doc.getString("imageUrl")

                    if (!imageUrlString.isNullOrEmpty()) {
                        Wallpaper(
                            id = doc.id,
                            imageUri = imageUrlString,
                            categoryId = doc.getString("categoryId") ?: "",
                            colors = (doc.get("colors") as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                            isTrending = doc.getBoolean("isTrending") ?: false,
                            isLive = doc.getBoolean("isLive") ?: false,
                            title = doc.getString("title") ?: "",
                            description = doc.getString("description") ?: "",
                            isFavorite = doc.getBoolean("isFavorite") ?: false
                        )
                    } else {
                        Log.w(TAG, "Document ${doc.id} missing imageUrl")
                        null
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error parsing wallpaper ${doc.id}: ${e.message}")
                    null
                }
            }

            Log.d(TAG, "Found ${wallpapers.size} wallpapers for color $colorName")
            wallpapers

        } catch (e: Exception) {
            Log.e(TAG, "Error fetching color wallpapers: ${e.message}", e)
            emptyList()
        }
    }

    // Get all wallpapers
    suspend fun getAllWallpapers(): List<Wallpaper> {
        return try {
            val snapshot = firestore.collection("wallpapers").get().await()
            snapshot.documents.mapNotNull { doc ->
                try {
                    val imageUrlString: String? = doc.getString("imageUrl")

                    if (!imageUrlString.isNullOrEmpty()) {
                        Wallpaper(
                            id = doc.id,
                            imageUri = imageUrlString,
                            categoryId = doc.getString("categoryId") ?: "",
                            colors = (doc.get("colors") as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                            isTrending = doc.getBoolean("isTrending") ?: false,
                            isLive = doc.getBoolean("isLive") ?: false,
                            title = doc.getString("title") ?: "",
                            description = doc.getString("description") ?: "",
                            isFavorite = doc.getBoolean("isFavorite") ?: false
                        )
                    } else {
                        null
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error parsing wallpaper: ${e.message}")
                    null
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching all wallpapers: ${e.message}", e)
            emptyList()
        }
    }

    // Get trending wallpapers
    suspend fun getTrendingWallpapers(): List<Wallpaper> {
        return try {
            val snapshot = firestore.collection("wallpapers")
                .whereEqualTo("isTrending", true)
                .get()
                .await()

            snapshot.documents.mapNotNull { doc ->
                try {
                    val imageUrlString: String? = doc.getString("imageUrl")

                    if (!imageUrlString.isNullOrEmpty()) {
                        Wallpaper(
                            id = doc.id,
                            imageUri = imageUrlString,
                            categoryId = doc.getString("categoryId") ?: "",
                            colors = (doc.get("colors") as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                            isTrending = doc.getBoolean("isTrending") ?: false,
                            isLive = doc.getBoolean("isLive") ?: false,
                            title = doc.getString("title") ?: "",
                            description = doc.getString("description") ?: "",
                            isFavorite = doc.getBoolean("isFavorite") ?: false
                        )
                    } else {
                        null
                    }
                } catch (e: Exception) {
                    null
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching trending wallpapers: ${e.message}", e)
            emptyList()
        }
    }
}
