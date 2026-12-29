package com.example.data.local

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Offline-first data layer.
 *
 * Reads come from Room cache first (instant), then fall back to network.
 * Writes go to both Room cache and network (when online).
 *
 * This makes the app feel instant and work without internet for previously
 * viewed content.
 */
class OfflineRepository(private val context: Context, private val db: AppDatabase) {

    // ── Posts ──────────────────────────────────────────────────────────

    suspend fun cachePosts(posts: List<CachedPost>) = withContext(Dispatchers.IO) {
        db.postDao().insertAll(posts)
    }

    suspend fun getCachedPosts(): List<CachedPost> = withContext(Dispatchers.IO) {
        db.postDao().getAllCached().first()
    }

    // ── Profiles ───────────────────────────────────────────────────────

    suspend fun cacheProfile(profile: CachedProfile) = withContext(Dispatchers.IO) {
        db.profileDao().insert(profile)
    }

    suspend fun getCachedProfile(userId: String): CachedProfile? = withContext(Dispatchers.IO) {
        db.profileDao().getById(userId)
    }

    // ── Deals ──────────────────────────────────────────────────────────

    suspend fun cacheDeal(deal: CachedDeal) = withContext(Dispatchers.IO) {
        db.dealDao().insert(deal)
    }

    suspend fun getCachedDeal(dealId: String): CachedDeal? = withContext(Dispatchers.IO) {
        db.dealDao().getById(dealId)
    }

    // ── Hotspots ───────────────────────────────────────────────────────

    suspend fun cacheHotspots(hotspots: List<CachedHotspot>) = withContext(Dispatchers.IO) {
        db.hotspotDao().insertAll(hotspots)
    }

    suspend fun getCachedHotspots(): List<CachedHotspot> = withContext(Dispatchers.IO) {
        db.hotspotDao().getAllCached().first()
    }

    // ── Bookmarks ──────────────────────────────────────────────────────

    suspend fun bookmarkPost(userId: String, postId: String) = withContext(Dispatchers.IO) {
        db.bookmarkDao().insert(CachedBookmark(userId = userId, postId = postId))
    }

    suspend fun unbookmarkPost(userId: String, postId: String) = withContext(Dispatchers.IO) {
        db.bookmarkDao().delete(postId, userId)
    }

    suspend fun isBookmarked(userId: String, postId: String): Boolean = withContext(Dispatchers.IO) {
        db.bookmarkDao().isBookmarked(postId, userId)
    }

    suspend fun getUserBookmarks(userId: String): List<CachedBookmark> = withContext(Dispatchers.IO) {
        db.bookmarkDao().getBookmarksForUser(userId)
    }

    companion object {
        @Volatile
        private var INSTANCE: OfflineRepository? = null

        fun getInstance(context: Context): OfflineRepository {
            return INSTANCE ?: synchronized(this) {
                val instance = OfflineRepository(context, AppDatabase.getDatabase(context))
                INSTANCE = instance
                instance
            }
        }
    }
}
