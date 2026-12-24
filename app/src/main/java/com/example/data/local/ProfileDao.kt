package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfileDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(profile: CachedProfile)

    @Query("DELETE FROM cached_profile")
    suspend fun deleteAll()

    @Query("SELECT * FROM cached_profile WHERE userId = :userId")
    suspend fun getById(userId: String): CachedProfile?

    @Query("SELECT * FROM cached_profile ORDER BY cached_at DESC")
    fun getAllCached(): Flow<List<CachedProfile>>
}
