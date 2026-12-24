package com.example.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_hotspot")
data class CachedHotspot(
    @PrimaryKey
    val hotspotId: String,
    @ColumnInfo(name = "name")
    val name: String,
    @ColumnInfo(name = "description")
    val description: String?,
    @ColumnInfo(name = "category")
    val category: String?,
    @ColumnInfo(name = "province")
    val province: String?,
    @ColumnInfo(name = "city")
    val city: String?,
    @ColumnInfo(name = "address")
    val address: String?,
    @ColumnInfo(name = "image_url")
    val imageUrl: String?,
    @ColumnInfo(name = "rating")
    val rating: Double,
    @ColumnInfo(name = "check_ins_count")
    val checkInsCount: Int,
    @ColumnInfo(name = "cached_at")
    val cachedAt: Long = System.currentTimeMillis()
)
