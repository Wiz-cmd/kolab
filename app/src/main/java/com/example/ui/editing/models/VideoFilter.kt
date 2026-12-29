package com.example.ui.editing.models

/**
 * A video filter definition.
 *
 * `renderEffectName` maps to a ShaderEffect or RenderEffect shader resource
 * applied in the preview. For production, bundle actual .glsl or .json
 * effect files in `src/main/res/raw/` and load them at runtime.
 */
data class VideoFilter(
    val id: String,
    val name: String,
    val thumbnailColor: Int,          // placeholder color for the chip
    val renderEffect: String? = null, // ShaderEffect name or null for none
    val intensity: Float = 1.0f,      // default strength 0.0 - 1.0
    val isPro: Boolean = false
)

/**
 * Default filter pack — inspired by CapCut's free filter categories.
 * Colors are Material-ish approximations; replace thumbnails with real
 * filter previews from your designer.
 */
val DEFAULT_FILTERS = listOf(
    VideoFilter(
        id = "clean",
        name = "Clean",
        thumbnailColor = 0xFF6366F1.toInt(), // indigo
        renderEffect = null,
        intensity = 1.0f
    ),
    VideoFilter(
        id = "golden",
        name = "Golden Hour",
        thumbnailColor = 0xFFF59E0B.toInt(), // amber
        renderEffect = "warm_glow",
        intensity = 0.8f
    ),
    VideoFilter(
        id = "cool",
        name = "Cool",
        thumbnailColor = 0xFF06B6D4.toInt(), // cyan
        renderEffect = "cool_teal",
        intensity = 0.7f
    ),
    VideoFilter(
        id = "vivid",
        name = "Vivid",
        thumbnailColor = 0xFFEF4444.toInt(), // red
        renderEffect = "saturation_boost",
        intensity = 0.9f
    ),
    VideoFilter(
        id = "mono",
        name = "Mono",
        thumbnailColor = 0xFF94A3B8.toInt(), // slate
        renderEffect = "desaturate",
        intensity = 1.0f
    ),
    VideoFilter(
        id = "retro",
        name = "Retro",
        thumbnailColor = 0xFFC084FC.toInt(), // purple
        renderEffect = "vintage_fade",
        intensity = 0.6f
    ),
    VideoFilter(
        id = "cinema",
        name = "Cinema",
        thumbnailColor = 0xFF10B981.toInt(), // emerald
        renderEffect = "anamorphic_look",
        intensity = 0.7f
    ),
    VideoFilter(
        id = "warm",
        name = "Warm",
        thumbnailColor = 0xFFF97316.toInt(), // orange
        renderEffect = "warmth",
        intensity = 0.6f
    ),
    VideoFilter(
        id = "night",
        name = "Night",
        thumbnailColor = 0xFF1E293B.toInt(), // dark slate
        renderEffect = "low_light",
        intensity = 0.5f,
        isPro = false
    ),
    VideoFilter(
        id = "dream",
        name = "Dream",
        thumbnailColor = 0xFFEC4899.toInt(), // pink
        renderEffect = "soft_bloom",
        intensity = 0.7f
    ),
    VideoFilter(
        id = "bw",
        name = "Black & White",
        thumbnailColor = 0xFF64748B.toInt(), // slate gray
        renderEffect = "black_white",
        intensity = 1.0f
    ),
    VideoFilter(
        id = "cross",
        name = "Cross Process",
        thumbnailColor = 0xFF8B5CF6.toInt(), // violet
        renderEffect = "cross_process",
        intensity = 0.5f,
        isPro = false
    )
)

/**
 * Get a filter by ID, or return Clean if not found.
 */
fun findFilterById(id: String): VideoFilter =
    DEFAULT_FILTERS.firstOrNull { it.id == id } ?: DEFAULT_FILTERS.first()
