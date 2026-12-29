package com.example.ui.editing
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.editing.models.TextOverlay

private val TEXT_COLORS = listOf(
    Color.White, Color.Black, Color(0xFFEF4444), Color(0xFFF59E0B),
    Color(0xFF10B981), Color(0xFF6366F1), Color(0xFFEC4899)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TextOverlayEditor(
    overlays: List<TextOverlay>,
    onAdd: (String, Float, Float, Int, Int) -> Unit,
    onRemove: (String) -> Unit,
    onClose: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var text by remember { mutableStateOf("") }
    var x by remember { mutableStateOf(0.5f) }
    var y by remember { mutableStateOf(0.5f) }
    var size by remember { mutableStateOf(24f) }
    var color by remember { mutableStateOf(Color.White) }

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
                Text("Add Text", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                IconButton(onClick = onClose) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.White)
                }
            }

            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("Your caption") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 2,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = Color(0xFF6366F1),
                    unfocusedBorderColor = Color(0xFF475569)
                )
            )

            Spacer(Modifier.height(10.dp))
            Text("Size: ${size.toInt()} sp", color = Color(0xFFCBD5E1), fontSize = 13.sp)
            Slider(value = size, onValueChange = { size = it }, valueRange = 14f..64f)

            Text("Horizontal position", color = Color(0xFFCBD5E1), fontSize = 13.sp)
            Slider(value = x, onValueChange = { x = it }, valueRange = 0.1f..0.9f)

            Text("Vertical position", color = Color(0xFFCBD5E1), fontSize = 13.sp)
            Slider(value = y, onValueChange = { y = it }, valueRange = 0.1f..0.9f)

            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TEXT_COLORS.forEach { swatch ->
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(swatch)
                            .clickable { color = swatch }
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            Button(
                onClick = {
                    if (text.isNotBlank()) {
                        onAdd(text.trim(), x, y, size.toInt(), color.toArgb())
                        text = ""
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = text.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1))
            ) {
                Text("Add Text Overlay", color = Color.White, fontWeight = FontWeight.SemiBold)
            }

            if (overlays.isNotEmpty()) {
                Spacer(Modifier.height(14.dp))
                Text("Active overlays (${overlays.size})", color = Color(0xFF94A3B8), fontSize = 12.sp)
                Spacer(Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    overlays.forEach { overlay ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF1E293B))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(overlay.text, color = Color.White, fontSize = 13.sp, maxLines = 1)
                            IconButton(onClick = { onRemove(overlay.id) }) {
                                Icon(Icons.Filled.Close, contentDescription = "Remove", tint = Color(0xFFF87171))
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

private fun Color.toArgb(): Int = android.graphics.Color.argb(
    (alpha * 255).toInt().coerceIn(0, 255),
    (red * 255).toInt().coerceIn(0, 255),
    (green * 255).toInt().coerceIn(0, 255),
    (blue * 255).toInt().coerceIn(0, 255)
)
