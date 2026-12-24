package com.example.ui.editing

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun TrimEditor(
    startMs: Long,
    endMs: Long,
    maxMs: Long,
    onTrimChanged: (Long, Long) -> Unit
) {
    var startSec by remember { mutableStateOf(startMs / 1000f) }
    var endSec by remember { mutableStateOf(endMs / 1000f) }
    var maxSec by remember { mutableStateOf(maxMs / 1000f) }

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            verticalAlignment = androidx.compose.foundation.layout.Alignment.CenterVertically
        ) {
            Text(
                text = "${(startMs / 1000).toInt().toString().padStart(2, '0')}s",
                style = androidx.compose.material3.TextStyle(
                    fontSize = 12.sp,
                    color = Color(0xFF94A3B8)
                )
            )
            Spacer(modifier = androidx.compose.foundation.layout.width(4.dp))
            Slider(
                value = startSec,
                onValueChange = {
                    val newStart = (it * 1000).toLong()
                    if (newStart < endMs - 1000) {
                        onTrimChanged(newStart, endMs)
                    }
                },
                valueRange = 0f..maxSec,
                steps = (maxSec.toInt()).coerceAtLeast(1),
                colors = androidx.compose.material3.SliderDefaults.colors(
                    activeTrackColor = Color(0xFF6366F1),
                    inactiveTrackColor = Color(0xFF334155)
                )
            )
            Spacer(modifier = androidx.compose.foundation.layout.width(4.dp))
            Text(
                text = "${(endMs / 1000).toInt().toString().padStart(2, '0')}s",
                style = androidx.compose.material3.TextStyle(
                    fontSize = 12.sp,
                    color = Color(0xFF94A3B8)
                )
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            verticalAlignment = androidx.compose.foundation.layout.Alignment.CenterVertically
        ) {
            Slider(
                value = endSec,
                onValueChange = {
                    val newEnd = (it * 1000).toLong()
                    if (newEnd > startMs + 1000 && newEnd <= maxMs) {
                        onTrimChanged(startMs, newEnd)
                    }
                },
                valueRange = 1f..maxSec,
                steps = (maxSec.toInt()).coerceAtLeast(1),
                colors = androidx.compose.material3.SliderDefaults.colors(
                    activeTrackColor = Color(0xFF6366F1),
                    inactiveTrackColor = Color(0xFF334155)
                )
            )
        }
    }

    private fun String.padStart(minLength: Int, padChar: Char): String {
        return if (length >= minLength) this else (padChar.repeat(minLength - length) + this)
    }
}

private fun androidx.compose.foundation.layout.Spacer(
    modifier: androidx.compose.ui.Modifier
) = androidx.compose.foundation.Spacer(modifier = modifier)
