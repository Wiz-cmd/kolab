package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DealDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(deal: CachedDeal)

    @Query("DELETE FROM cached_deal")
    suspend fun deleteAll()

    @Query("SELECT * FROM cached_deal WHERE dealId = :dealId")
    suspend fun getById(dealId: String): CachedDeal?

    @Query("SELECT * FROM cached_deal ORDER BY cached_at DESC")
    fun getAllCached(): Flow<List<CachedDeal>>
}
