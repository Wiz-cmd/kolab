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
import com.example.ui.editing.models.DEFAULT_FILTERS
import com.example.ui.editing.models.VideoFilter

@Composable
fun FilterPicker(
    filters: List<VideoFilter> = DEFAULT_FILTERS,
    selected: com.example.ui.editing.models.VideoFilter?,
    intensity: Float,
    onSelect: (VideoFilter) -> Unit,
    onIntensityChange: (Float) -> Unit,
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
                text = "Filter",
                style = androidx.compose.material3.TextStyle(
                    fontSize = 18.sp,
                    fontWeight = androidx.compose.material3.FontWeight.Bold,
                    color = Color.White
                )
            )
            Spacer(modifier = androidx.compose.foundation.layout.height(16.dp))

            // Filter chips
            androidx.compose.foundation.lazy.LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = filters,
                    key = { it.id }
                ) { filter ->
                    FilterChipItem(
                        filter = filter,
                        isSelected = selectedId == filter.id,
                        onClick = {
                            onSelect(filter)
                        }
                    )
                }
            }

            Spacer(modifier = androidx.compose.foundation.layout.height(24.dp))

            // Intensity slider
            androidx.compose.material3.Text(
                text = "Intensity",
                style = androidx.compose.material3.TextStyle(
                    fontSize = 14.sp,
                    fontWeight = androidx.compose.material3.FontWeight.Medium,
                    color = Color(0xFF94A3B8)
                )
            )
            androidx.compose.material3.Slider(
                value = intensity,
                onValueChange = { onIntensityChange(it) },
                valueRange = 0f..1f,
                steps = 10,
                colors = androidx.compose.material3.SliderDefaults.colors(
                    activeTrackColor = Color(0xFF6366F1),
                    inactiveTrackColor = Color(0xFF334155)
                )
            )
            Spacer(modifier = androidx.compose.foundation.layout.height(8.dp))
            androidx.compose.material3.Text(
                text = "${(intensity * 100).toInt()}%",
                style = androidx.compose.material3.TextStyle(
                    fontSize = 12.sp,
                    color = Color(0xFF64748B)
                )
            )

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
private fun FilterChipItem(
    filter: VideoFilter,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(64.dp)
            .height(64.dp)
            .clickable(onClick = onClick),
        horizontalAlignment = androidx.compose.foundation.layout.Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(
                    if (isSelected) 3.dp else 0.dp,
                    Color(0xFF6366F1),
                    RoundedCornerShape(12.dp)
                )
                .background(Color(0xFF1E293B))
        ) {
            // Filter preview thumbnail (solid color placeholder)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(8.dp))
                    .background(filter.thumbnailColor)
                    .alpha(if (isSelected) 1f else 0.6f)
            )
            if (isSelected) {
                androidx.compose.material3.Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Selected",
                    tint = Color.White,
                    modifier = androidx.compose.ui.Modifier
                        .size(20.dp)
                        .align(androidx.compose.ui.Alignment.BottomEnd)
                )
            }
        }
        Spacer(modifier = androidx.compose.foundation.layout.height(6.dp))
        androidx.compose.material3.Text(
            text = filter.name,
            style = androidx.compose.material3.TextStyle(
                fontSize = 11.sp,
                fontWeight = if (isSelected) androidx.compose.material3.FontWeight.Bold else androidx.compose.material3.FontWeight.Normal,
                color = if (isSelected) Color(0xFF6366F1) else Color(0xFF94A3B8)
            ),
            maxLines = 1
        )
    }
}
