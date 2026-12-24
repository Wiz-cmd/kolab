package com.example.ui.editing

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ColorPicker
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.ui.editing.models.TextOverlay

@Composable
fun TextOverlayEditor(
    visible: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, Float, Float, Int, Int) -> Unit,
    initialText: String = "",
    initialX: Float = 0.5f,
    initialY: Float = 0.5f,
    initialSize: Int = 24,
    initialColor: Int = Color.White
) {
    if (!visible) return

    var text by remember { mutableStateOf(initialText) }
    var x by remember { mutableStateOf(initialX) }
    var y by remember { mutableStateOf(initialY) }
    var size by remember { mutableStateOf(initialSize) }
    var color by remember { mutableStateOf(initialColor) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x88000000))
            .align(androidx.compose.ui.Alignment.Center)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .background(Color(0xFF0F172A))
                .clip(androidx.compose.foundation.shape.RoundedCornerShape(20.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Text Overlay",
                style = androidx.compose.material3.TextStyle(
                    fontSize = 18.sp,
                    fontWeight = androidx.compose.material3.FontWeight.Bold,
                    color = Color.White
                )
            )
            Spacer(modifier = androidx.compose.foundation.layout.height(16.dp))

            androidx.compose.material3.TextField(
                value = text,
                onValueChange = { text = it },
                label = { Text(text = "Text content") },
                singleLine = false,
                maxLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = androidx.compose.foundation.layout.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = androidx.compose.foundation.layout.Alignment.CenterVertically
            ) {
                Text(
                    text = "Size",
                    style = androidx.compose.material3.TextStyle(
                        fontSize = 12.sp,
                        color = Color(0xFF94A3B8)
                    )
                )
                Spacer(modifier = androidx.compose.foundation.layout.width(8.dp))
                Slider(
                    value = size.toFloat(),
                    onValueChange = { size = it.toInt() },
                    valueRange = 12f..72f,
                    steps = 12,
                    colors = androidx.compose.material3.SliderDefaults.colors(
                        activeTrackColor = Color(0xFF6366F1)
                    )
                )
                Spacer(modifier = androidx.compose.foundation.layout.width(8.dp))
                Text(
                    text = size.toString(),
                    style = androidx.compose.material3.TextStyle(
                        fontSize = 12.sp,
                        color = Color.White
                    ),
                    modifier = androidx.compose.ui.Modifier.width(32.dp)
                )
            }
            Spacer(modifier = androidx.compose.foundation.layout.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = androidx.compose.foundation.layout.Alignment.CenterVertically
            ) {
                Text(
                    text = "Color",
                    style = androidx.compose.material3.TextStyle(
                        fontSize = 12.sp,
                        color = Color(0xFF94A3B8)
                    )
                )
                Spacer(modifier = androidx.compose.foundation.layout.width(8.dp))
                ColorPicker(
                    color = color,
                    onColorChange = { color = it }
                )
            }
            Spacer(modifier = androidx.compose.foundation.layout.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween
            ) {
                TextButton(
                    onClick = { onDismiss() },
                    colors = androidx.compose.material3.TextButtonDefaults.textButtonColors(
                        containerColor = Color(0xFF334155)
                    )
                ) {
                    Text(text = "Cancel")
                }
                Button(
                    onClick = {
                        if (text.isNotBlank()) {
                            onSave(text, x, y, size, color)
                        }
                    },
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF6366F1),
                        contentColor = Color.White
                    ),
                    enabled = text.isNotBlank()
                ) {
                    Text(text = "Add")
                }
            }
        }

        // Close when clicking outside
        androidx.compose.foundation.clickable(
            onClick = { onDismiss() },
            indication = null
        ) {
            androidx.compose.foundation.layout.Box(Modifier.fillMaxSize())
        }
    }
}
