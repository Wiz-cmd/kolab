package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface HotspotDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(hotspot: CachedHotspot)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(hotspots: List<CachedHotspot>)

    @Query("DELETE FROM cached_hotspot")
    suspend fun deleteAll()

    @Query("SELECT * FROM cached_hotspot ORDER BY cached_at DESC")
    fun getAllCached(): Flow<List<CachedHotspot>>
}
