package com.example.ui.editing.models

/**
 * A text sticker overlay applied to a video at a specific time range.
 */
data class TextOverlay(
    val id: String,
    val text: String,
    val x: Float,           // 0.0 - 1.0 (left to right)
    val y: Float,           // 0.0 - 1.0 (top to bottom)
    val size: Int,          // SP
    val color: Int,         // ARGB
    val startMs: Long,      // when it appears
    val endMs: Long         // when it disappears
)
