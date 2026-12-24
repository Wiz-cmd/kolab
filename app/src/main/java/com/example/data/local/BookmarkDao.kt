package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface BookmarkDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(bookmark: CachedBookmark)

    @Query("DELETE FROM cached_bookmark WHERE postId = :postId AND userId = :userId")
    suspend fun delete(postId: String, userId: String)

    @Query("SELECT * FROM cached_bookmark WHERE userId = :userId ORDER BY created_at DESC")
    suspend fun getBookmarksForUser(userId: String): List<CachedBookmark>

    @Query("SELECT COUNT(*) FROM cached_bookmark WHERE postId = :postId")
    suspend fun countBookmarks(postId: String): Int

    @Query("SELECT COUNT(*) > 0 FROM cached_bookmark WHERE postId = :postId AND userId = :userId")
    suspend fun isBookmarked(postId: String, userId: String): Boolean
}
