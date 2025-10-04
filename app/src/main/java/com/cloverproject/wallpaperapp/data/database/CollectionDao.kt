package com.cloverproject.wallpaperapp.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.cloverproject.wallpaperapp.data.model.Collection

@Dao
interface CollectionDao {

    @Query("SELECT * FROM collections")
    suspend fun getAllCollections(): List<Collection>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(collections: List<Collection>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCollection(collection: Collection)

    @Query("SELECT * FROM collections WHERE id = :collectionId")
    suspend fun getCollectionById(collectionId: String): Collection?

    @Query("DELETE FROM collections")
    suspend fun deleteAll()

    @Query("DELETE FROM collections WHERE id = :collectionId")
    suspend fun deleteCollectionById(collectionId: String)

    @Query("UPDATE collections SET wallpaperCount = :count WHERE id = :collectionId")
    suspend fun updateWallpaperCount(collectionId: String, count: Int)
}
