package com.example.ui.editing

import android.net.Uri
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

/**
 * Video preview surface backed by ExoPlayer.
 *
 * Applies a tint overlay to approximate the selected filter in preview.
 * The exported video uses the matching GPU effect from [ExportService].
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
    val player = remember(context) {
        ExoPlayer.Builder(context).build().apply {
            repeatMode = Player.REPEAT_MODE_ONE
            volume = 0f
        }
    }
    var isBuffering by remember { mutableStateOf(false) }

    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
            }
        }
        player.addListener(listener)
        onDispose {
            player.removeListener(listener)
            player.release()
        }
    }

    LaunchedEffect(uri) {
        if (uri != null) {
            player.setMediaItem(MediaItem.fromUri(uri))
            player.prepare()
        } else {
            player.clearMediaItems()
        }
    }

    LaunchedEffect(isPlaying, uri) {
        if (uri == null) {
            player.pause()
        } else if (isPlaying) {
            player.play()
        } else {
            player.pause()
        }
    }

    val tintArgb = when (filter?.id) {
        "golden" -> 0x66F59E0B.toInt()
        "cool"   -> 0x6606B6D4.toInt()
        "vivid"  -> 0x66EF4444.toInt()
        "mono"   -> 0x6694A3B8.toInt()
        "retro"  -> 0x66C084FC.toInt()
        "cinema" -> 0x6610B981.toInt()
        "warm"   -> 0x66F97316.toInt()
        "night"  -> 0x661E293B.toInt()
        "dream"  -> 0x66EC4899.toInt()
        "bw"     -> 0x6664748B.toInt()
        "cross"  -> 0x668B5CF6.toInt()
        else     -> 0x00000000
    }
    val alpha = (intensity * 255).toInt().coerceIn(0, 255)
    val finalTint = (tintArgb and 0x00FFFFFF) or (alpha shl 24)

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(16.dp)),
            factory = { ctx ->
                PlayerView(ctx).apply {
                    this.player = player
                    useController = false
                    layoutParams = FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                }
            }
        )

        if (finalTint != 0) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(finalTint))
                    .clip(RoundedCornerShape(16.dp))
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable { onPlayPause() },
            contentAlignment = Alignment.Center
        ) {
            if (isBuffering) {
                CircularProgressIndicator(color = Color(0xFF6366F1), strokeWidth = 4.dp)
            } else {
                Icon(
                    imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    tint = Color.White,
                    modifier = Modifier
                        .size(56.dp)
                        .background(Color(0x99000000))
                        .clip(CircleShape)
                )
            }
        }

        if (uri == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFF6366F1), strokeWidth = 4.dp)
            }
        }
    }
}
