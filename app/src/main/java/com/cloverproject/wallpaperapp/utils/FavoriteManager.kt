package com.cloverproject.wallpaperapp.data.utils

import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import android.util.Log
import com.cloverproject.wallpaperapp.data.model.Wallpaper
import com.google.gson.*
import com.google.gson.reflect.TypeToken
import java.lang.reflect.Type

class FavoriteManager private constructor(context: Context) {

    private val preferences: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    // Custom Gson with Uri TypeAdapter
    private val gson = GsonBuilder()
        .registerTypeAdapter(Uri::class.java, UriTypeAdapter())
        .create()

    companion object {
        private const val PREFS_NAME = "favorite_prefs"
        private const val KEY_FAVORITES = "favorite_wallpapers"
        private const val TAG = "FavoriteManager"

        @Volatile
        private var INSTANCE: FavoriteManager? = null

        fun getInstance(context: Context): FavoriteManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: FavoriteManager(context.applicationContext).also { INSTANCE = it }
            }
        }
    }

    // Custom Uri TypeAdapter for Gson
    private class UriTypeAdapter : JsonSerializer<Uri>, JsonDeserializer<Uri> {
        override fun serialize(src: Uri?, typeOfSrc: Type?, context: JsonSerializationContext?): JsonElement {
            return JsonPrimitive(src?.toString() ?: "")
        }

        override fun deserialize(json: JsonElement?, typeOfT: Type?, context: JsonDeserializationContext?): Uri {
            val uriString = json?.asString ?: ""
            return if (uriString.isNotEmpty()) Uri.parse(uriString) else Uri.EMPTY
        }
    }

    fun addFavoriteWallpaper(wallpaper: Wallpaper) {
        try {
            Log.d(TAG, "🟢 Adding favorite wallpaper: ID=${wallpaper.id}, Title=${wallpaper.title}")

            val favorites = getAllFavoriteWallpapers().toMutableList()
            val alreadyExists = favorites.any { it.id == wallpaper.id }

            Log.d(TAG, "Current favorites count: ${favorites.size}, Already exists: $alreadyExists")

            if (!alreadyExists) {
                favorites.add(wallpaper.copy(isFavorite = true))
                saveFavorites(favorites)
                Log.d(TAG, "✅ Favorite added successfully! New count: ${favorites.size}")
            } else {
                Log.d(TAG, "⚠️ Wallpaper already in favorites")
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error adding favorite: ${e.message}", e)
        }
    }

    fun removeFavoriteWallpaper(wallpaperId: String) {
        try {
            Log.d(TAG, "🔴 Removing favorite wallpaper: ID=$wallpaperId")

            val favorites = getAllFavoriteWallpapers().toMutableList()
            val beforeCount = favorites.size

            favorites.removeAll { it.id == wallpaperId }
            val afterCount = favorites.size

            if (beforeCount > afterCount) {
                saveFavorites(favorites)
                Log.d(TAG, "✅ Favorite removed successfully! Count: $beforeCount → $afterCount")
            } else {
                Log.d(TAG, "⚠️ Wallpaper not found in favorites")
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error removing favorite: ${e.message}", e)
        }
    }

    fun getAllFavoriteWallpapers(): List<Wallpaper> {
        return try {
            val json = preferences.getString(KEY_FAVORITES, null)

            if (json != null) {
                Log.d(TAG, "📱 Loading favorites from JSON, length: ${json.length}")
                val type = object : TypeToken<List<Wallpaper>>() {}.type
                val favorites: List<Wallpaper> = gson.fromJson(json, type) ?: emptyList()
                Log.d(TAG, "✅ Loaded ${favorites.size} favorites")
                favorites
            } else {
                Log.d(TAG, "📱 No favorites stored, returning empty list")
                emptyList()
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error loading favorites: ${e.message}", e)
            // Clear corrupted data
            preferences.edit().remove(KEY_FAVORITES).apply()
            emptyList()
        }
    }

    fun getAllFavoriteIds(): Set<String> {
        val favorites = getAllFavoriteWallpapers()
        val ids = favorites.map { it.id }.toSet()
        Log.d(TAG, "📋 Getting favorite IDs: $ids")
        return ids
    }

    fun isFavorite(wallpaperId: String): Boolean {
        val favoriteIds = getAllFavoriteIds()
        val result = favoriteIds.contains(wallpaperId)
        Log.d(TAG, "❓ Is wallpaper $wallpaperId favorite? $result")
        return result
    }

    private fun saveFavorites(favorites: List<Wallpaper>) {
        try {
            val json = gson.toJson(favorites)
            val success = preferences.edit().putString(KEY_FAVORITES, json).commit()
            Log.d(TAG, "💾 Saving ${favorites.size} favorites, success: $success")

            if (success) {
                Log.d(TAG, "✅ Favorites saved successfully!")
            } else {
                Log.e(TAG, "❌ Failed to save favorites!")
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error saving favorites: ${e.message}", e)
        }
    }

    // DEBUG METHOD: Clear all favorites (for testing)
    fun clearAllFavorites() {
        try {
            preferences.edit().remove(KEY_FAVORITES).apply()
            Log.d(TAG, "🗑️ All favorites cleared!")
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error clearing favorites: ${e.message}", e)
        }
    }

    // DEBUG METHOD: Get preferences info
    fun getDebugInfo(): String {
        val json = preferences.getString(KEY_FAVORITES, "NULL")
        val count = getAllFavoriteWallpapers().size
        return "Favorites count: $count, JSON: ${json?.take(100)}..."
    }
}
