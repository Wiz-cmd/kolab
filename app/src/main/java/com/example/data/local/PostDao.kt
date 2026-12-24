package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PostDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(post: CachedPost)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(posts: List<CachedPost>)

    @Query("DELETE FROM cached_post")
    suspend fun deleteAll()

    @Query("SELECT * FROM cached_post ORDER BY cached_at DESC")
    fun getAllCached(): Flow<List<CachedPost>>

    @Query("SELECT * FROM cached_post WHERE postId = :postId")
    suspend fun getById(postId: String): CachedPost?
}
