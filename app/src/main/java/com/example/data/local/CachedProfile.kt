package com.example.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_profile")
data class CachedProfile(
    @PrimaryKey
    val userId: String,
    @ColumnInfo(name = "name")
    val name: String,
    @ColumnInfo(name = "role")
    val role: String,
    @ColumnInfo(name = "location")
    val location: String?,
    @ColumnInfo(name = "avatar_url")
    val avatarUrl: String?,
    @ColumnInfo(name = "cover_url")
    val coverUrl: String?,
    @ColumnInfo(name = "bio")
    val bio: String?,
    @ColumnInfo(name = "rate")
    val rate: String?,
    @ColumnInfo(name = "is_verified")
    val isVerified: Boolean,
    @ColumnInfo(name = "followers_count")
    val followersCount: Int,
    @ColumnInfo(name = "collabs_count")
    val collabsCount: Int,
    @ColumnInfo(name = "available_for_collab")
    val availableForCollab: Boolean,
    @ColumnInfo(name = "cached_at")
    val cachedAt: Long = System.currentTimeMillis()
)
