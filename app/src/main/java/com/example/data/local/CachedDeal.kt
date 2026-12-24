package com.example.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_deal")
data class CachedDeal(
    @PrimaryKey
    val dealId: String,
    @ColumnInfo(name = "brand_id")
    val brandId: String,
    @ColumnInfo(name = "creator_id")
    val creatorId: String,
    @ColumnInfo(name = "title")
    val title: String?,
    @ColumnInfo(name = "description")
    val description: String?,
    @ColumnInfo(name = "amount")
    val amount: Double,
    @ColumnInfo(name = "status")
    val status: String?,
    @ColumnInfo(name = "payment_status")
    val paymentStatus: String?,
    @ColumnInfo(name = "created_at")
    val createdAt: String?,
    @ColumnInfo(name = "cached_at")
    val cachedAt: Long = System.currentTimeMillis()
)
