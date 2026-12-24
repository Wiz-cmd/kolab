package com.example.ui.editing

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.DismissDirection
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.ui.editing.models.AudioTrack
import com.example.ui.editing.models.TRENDING_TRACKS

@Composable
fun MusicPicker(
    tracks: List<AudioTrack> = TRENDING_TRACKS,
    selected: AudioTrack?,
    onSelect: (AudioTrack) -> Unit,
    onClose: () -> Unit
) {
    val selectedId = selected?.id

    ModalBottomSheet(
        onDismissRequest = onClose,
        containerColor = Color(0xFF0F172A),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, top = 20.dp, bottom = 32.dp)
        ) {
            Text(
                text = "Music",
                style = androidx.compose.material3.TextStyle(
                    fontSize = 18.sp,
                    fontWeight = androidx.compose.material3.FontWeight.Bold,
                    color = Color.White
                )
            )
            Spacer(modifier = androidx.compose.foundation.layout.height(16.dp))

            // Music track list
            androidx.compose.foundation.lazy.LazyColumn(
                modifier = Modifier.fillMaxWidth()
            ) {
                items(
                    items = tracks,
                    key = { it.id }
                ) { track ->
                    MusicTrackItem(
                        track = track,
                        isSelected = selectedId == track.id,
                        onClick = {
                            onSelect(track)
                        }
                    )
                    Spacer(modifier = androidx.compose.foundation.layout.height(8.dp))
                }
            }

            Spacer(modifier = androidx.compose.foundation.layout.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween
            ) {
                TextButton(
                    onClick = { onClose() },
                    colors = androidx.compose.material3.TextButtonDefaults.textButtonColors(
                        containerColor = Color(0xFF334155)
                    )
                ) {
                    Text(text = "Cancel")
                }
                Button(
                    onClick = { onClose() },
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF6366F1),
                        contentColor = Color.White
                    )
                ) {
                    Text(text = "Done")
                }
            }
        }
    }
}

@Composable
private fun MusicTrackItem(
    track: AudioTrack,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp)
            .clickable(onClick = onClick),
        verticalAlignment = androidx.compose.foundation.layout.Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(track.thumbnailColor)
        ) {
            androidx.compose.material3.Icon(
                imageVector = Icons.Default.MusicNote,
                contentDescription = "Music",
                tint = Color.White,
                modifier = androidx.compose.ui.Modifier
                    .size(24.dp)
                    .align(androidx.compose.ui.Alignment.Center)
            )
        }
        Spacer(modifier = androidx.compose.foundation.layout.width(12.dp))
        Column {
            Text(
                text = track.title,
                style = androidx.compose.material3.TextStyle(
                    fontSize = 14.sp,
                    fontWeight = androidx.compose.material3.FontWeight.Medium,
                    color = Color.White
                ),
                maxLines = 1
            )
            Text(
                text = "${track.artist} • ${track.genre}",
                style = androidx.compose.material3.TextStyle(
                    fontSize = 12.sp,
                    color = Color(0xFF94A3B8)
                ),
                maxLines = 1
            )
        }
        Spacer(modifier = androidx.compose.foundation.layout.width(0.dp).weight(1f))
        if (track.isTrending) {
            Box(
                modifier = Modifier
                    .padding(horizontal = 6.dp, vertical = 2.dp)
                    .background(Color(0xFFEF4444))
                    .clip(RoundedCornerShape(4.dp))
            ) {
                Text(
                    text = "TRENDING",
                    style = androidx.compose.material3.TextStyle(
                        fontSize = 8.sp,
                        fontWeight = androidx.compose.material3.FontWeight.Bold,
                        color = Color.White
                    )
                )
            }
        }
        if (isSelected) {
            androidx.compose.material3.Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "Selected",
                tint = Color(0xFF6366F1),
                modifier = androidx.compose.ui.Modifier.size(20.dp)
            )
        }
    }
}
