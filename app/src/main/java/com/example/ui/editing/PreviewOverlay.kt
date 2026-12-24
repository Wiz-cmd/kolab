package com.example.ui.editing

import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.Timeline
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.example.ui.editing.models.VideoFilter

/**
 * A video preview surface using ExoPlayer.
 *
 * Applies a tint overlay to simulate the selected filter in preview.
 * For production, replace the tint with a real GPUImage/RenderEffect shader
 * loaded from `res/raw/` that matches the export filter exactly.
 */
@Composable
fun VideoPreview(
    uri: Uri?,
    isPlaying: Boolean,
    onPlayPause: () -> Unit,
    filter: com.example.ui.editing.models.VideoFilter?,
    intensity: Float
) {
    val context = LocalContext.current
    val view = LocalView.current

    // ExoPlayer is created once and remembered via the view
    var player by remember {
        mutableStateOf(
            ExoPlayer.Builder(context).build().also { p ->
                p.addListener(object : Player.Listener {
                    override fun onTimelineChanged(
                        timeline: Timeline,
                        @Player.TimelineChangeReason reason: Int
                    ) {
                        // no-op
                    }
                    override fun onPositionChanged(positionUs: Long, bufferedPositionUs: Long, reason: Int) {
                        // no-op
                    }
                    override fun onPlaybackStateChanged(@Player.State playbackState: Int) {
                        // no-op
                    }
                    override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
                        // no-op
                    }
                })
            }
        )
    }

    // Set media item when uri changes
    androidx.compose.runtime.LaunchedEffect(uri) {
        uri?.let {
            player.setMediaItem(MediaItem.fromUri(it))
            player.prepare()
            if (isPlaying) player.play() else player.pause()
        }
    }

    // Apply play/pause state
    androidx.compose.runtime.LaunchedEffect(isPlaying) {
        if (isPlaying) player.play() else player.pause()
    }

    // Calculate filter tint color
    val tintColor = when (filter?.id) {
        "golden"   -> 0x66F59E0B.toInt()
        "cool"     -> 0x6606B6D4.toInt()
        "vivid"    -> 0x66EF4444.toInt()
        "mono"     -> 0x6694A3B8.toInt()
        "retro"    -> 0x66C084FC.toInt()
        "cinema"   -> 0x6610B981.toInt()
        "warm"     -> 0x66F97316.toInt()
        "night"    -> 0x661E293B.toInt()
        "dream"    -> 0x66EC4899.toInt()
        "bw"       -> 0x6664748B.toInt()
        "cross"    -> 0x668B5CF6.toInt()
        else       -> 0x00000000.toInt()
    }

    val alpha = (intensity * 255).toInt()
    val finalTint = (tintColor and 0x00FFFFFF) or (alpha shl 24)

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        androidx.compose.ui.platform.View(
            modifier = Modifier
                .fillMaxSize()
                .clip(androidx.compose.foundation.shape.RoundedCornerShape(16.dp))
        ) {
            PlayerView(context).apply {
                player = p
                setShutterBackgroundColor(Color.BLACK.toArgb())
                layoutParams = androidx.view.widget.FrameLayout.LayoutParams(
                    androidx.view.widget.FrameLayout.LayoutParams.MATCH_PARENT,
                    androidx.view.widget.FrameLayout.LayoutParams.MATCH_PARENT
                )
            }
        }

        // Filter tint overlay
        if (finalTint != 0x00000000) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(finalTint)
                    .clip(androidx.compose.foundation.shape.RoundedCornerShape(16.dp))
            )
        }

        // Play/pause overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .align(androidx.compose.ui.Alignment.Center)
                .clickable { onPlayPause() }
        ) {
            androidx.compose.material3.Icon(
                imageVector = if (isPlaying) androidx.compose.material.icons.filled.Pause else androidx.compose.material.icons.filled.PlayArrow,
                contentDescription = if (isPlaying) "Pause" else "Play",
                tint = Color.White,
                modifier = androidx.compose.ui.Modifier
                    .size(56.dp)
                    .background(Color(0x99000000))
                    .clip(androidx.compose.foundation.shape.CircleShape)
            )
        }

        // Loading indicator
        if (uri == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .align(androidx.compose.ui.Alignment.Center)
            ) {
                androidx.compose.material3.CircularProgressIndicator(
                    color = Color(0xFF6366F1),
                    strokeWidth = 4.dp
                )
            }
        }
    }
}

/**
 * Compatibility: convert Compose Color to Android ARGB int.
 */
private fun Color.toArgb(): Int = android.graphics.Color.argb(
    (alpha * 255).toInt(),
    (red * 255).toInt(),
    (green * 255).toInt(),
    (blue * 255).toInt()
)
