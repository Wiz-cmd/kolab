package com.example.ui.editing.models

/**
 * A music track available for video overlay.
 *
 * `previewUrl` is a short (30s) MP3 hosted on your CDN for browsing.
 * `fullUrl` is the licensed full track (requires user purchase/subscription
 * or Kolab Pro).
 */
data class AudioTrack(
    val id: String,
    val title: String,
    val artist: String,
    val durationMs: Long,
    val previewUrl: String,
    val fullUrl: String? = null,
    val thumbnailColor: Int = 0xFF6366F1.toInt(),
    val isTrending: Boolean = false,
    val genre: String = "Pop"
)

/**
 * Trending track library focused on South African and global genres that
 * creators actually use (Amapiano, Afrobeat, Gqom, Kwaito, Deep House,
 * Lo-Fi, etc.).
 */
val TRENDING_TRACKS = listOf(
    AudioTrack(
        id = "amapiano_01",
        title = "Amapiano Sunset",
        artist = "Kabza De Small Type",
        durationMs = 218000,
        previewUrl = "https://preview.kolab.co.za/amapiano1.mp3",
        thumbnailColor = 0xFFF59E0B.toInt(),
        isTrending = true,
        genre = "Amapiano"
    ),
    AudioTrack(
        id = "afrobeat_02",
        title = "Lagos Nights",
        artist = "Burna Boy Type",
        durationMs = 194000,
        previewUrl = "https://preview.kolab.co.za/afrobeat2.mp3",
        thumbnailColor = 0xFFEF4444.toInt(),
        isTrending = true,
        genre = "Afrobeat"
    ),
    AudioTrack(
        id = "gqom_03",
        title = "Durban Gqom",
        artist = "DJ Tira Type",
        durationMs = 176000,
        previewUrl = "https://preview.kolab.co.za/gqom3.mp3",
        thumbnailColor = 0xFF10B981.toInt(),
        isTrending = false,
        genre = "Gqom"
    ),
    AudioTrack(
        id = "house_04",
        title = "Cape Town Deep",
        artist = "Black Coffee Deep",
        durationMs = 245000,
        previewUrl = "https://preview.kolab.co.za/house4.mp3",
        thumbnailColor = 0xFF6366F1.toInt(),
        isTrending = true,
        genre = "Deep House"
    ),
    AudioTrack(
        id = "lofi_05",
        title = "Study Beat",
        artist = "Chill Hop SA",
        durationMs = 150000,
        previewUrl = "https://preview.kolab.co.za/lofi5.mp3",
        thumbnailColor = 0xFF94A3B8.toInt(),
        isTrending = false,
        genre = "Lo-Fi"
    ),
    AudioTrack(
        id = "kwaito_06",
        title = "90s Kwaito",
        artist = "Arthur Mafokate Throwback",
        durationMs = 280000,
        previewUrl = "https://preview.kolab.co.za/kwaito6.mp3",
        thumbnailColor = 0xFFEC4899.toInt(),
        isTrending = false,
        genre = "Kwaito"
    ),
    AudioTrack(
        id = "log_drum_07",
        title = "Log Drum Bounce",
        artist = "Producer Type Beat",
        durationMs = 165000,
        previewUrl = "https://preview.kolab.co.za/logdrum7.mp3",
        thumbnailColor = 0xFFF97316.toInt(),
        isTrending = true,
        genre = "Amapiano"
    ),
    AudioTrack(
        id = "soulful_08",
        title = "Soulful House",
        artist = "Cape Soul",
        durationMs = 320000,
        previewUrl = "https://preview.kolab.co.za/soulful8.mp3",
        thumbnailColor = 0xFFC084FC.toInt(),
        isTrending = false,
        genre = "House"
    )
)

/**
 * Get a track by ID, or null if not found.
 */
fun findTrackById(id: String): AudioTrack? =
    TRENDING_TRACKS.firstOrNull { it.id == id }
