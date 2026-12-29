package com.example.ui.editing

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrimEditor(
    durationMs: Long,
    trimStartMs: Long,
    trimEndMs: Long,
    playbackSpeed: Float,
    aspectRatio: String,
    originalAudioVolume: Float,
    onTrimRange: (Long, Long) -> Unit,
    onSpeedChange: (Float) -> Unit,
    onAspectRatio: (String) -> Unit,
    onOriginalVolume: (Float) -> Unit,
    onClose: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val maxDuration = durationMs.coerceAtLeast(1000L)

    ModalBottomSheet(
        onDismissRequest = onClose,
        sheetState = sheetState,
        containerColor = Color(0xFF0F172A)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Trim & Adjust", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                IconButton(onClick = onClose) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.White)
                }
            }

            Spacer(Modifier.height(12.dp))
            Text("Start: ${trimStartMs / 1000}s", color = Color(0xFFCBD5E1), fontSize = 13.sp)
            Slider(
                value = trimStartMs.toFloat(),
                onValueChange = { onTrimRange(it.toLong().coerceAtMost(trimEndMs - 1000L), trimEndMs) },
                valueRange = 0f..(maxDuration - 1000L).toFloat().coerceAtLeast(1f)
            )

            Text("End: ${trimEndMs / 1000}s", color = Color(0xFFCBD5E1), fontSize = 13.sp)
            Slider(
                value = trimEndMs.toFloat(),
                onValueChange = { onTrimRange(trimStartMs, it.toLong().coerceAtLeast(trimStartMs + 1000L)) },
                valueRange = 1000f..maxDuration.toFloat()
            )

            Spacer(Modifier.height(8.dp))
            Text("Speed: ${playbackSpeed}x", color = Color(0xFFCBD5E1), fontSize = 13.sp)
            Slider(value = playbackSpeed, onValueChange = onSpeedChange, valueRange = 0.5f..2.0f)

            Text("Original audio: ${(originalAudioVolume * 100).toInt()}%", color = Color(0xFFCBD5E1), fontSize = 13.sp)
            Slider(value = originalAudioVolume, onValueChange = onOriginalVolume, valueRange = 0f..1f)

            Spacer(Modifier.height(10.dp))
            Text("Aspect ratio", color = Color(0xFFCBD5E1), fontSize = 13.sp)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("9:16", "1:1", "16:9").forEach { ratio ->
                    val selected = aspectRatio == ratio
                    Button(
                        onClick = { onAspectRatio(ratio) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selected) Color(0xFF6366F1) else Color(0xFF1E293B)
                        )
                    ) {
                        Text(ratio, color = Color.White, fontSize = 13.sp)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Button(
                onClick = onClose,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1))
            ) {
                Text("Done", color = Color.White, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
