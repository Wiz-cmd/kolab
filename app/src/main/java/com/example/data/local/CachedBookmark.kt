package com.example.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(
    tableName = "cached_bookmark",
    primaryKeys = ["postId", "userId"]
)
data class CachedBookmark(
    @ColumnInfo(name = "postId")
    val postId: String,
    @ColumnInfo(name = "userId")
    val userId: String,
    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis()
)
