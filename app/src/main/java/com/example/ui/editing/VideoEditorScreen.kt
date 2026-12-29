package com.example.ui.editing
import androidx.compose.runtime.collectAsState
import androidx.compose.foundation.layout.ColumnScope

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File

/**
 * CapCut-inspired video editor: preview, filters, trending music, trim/speed,
 * aspect ratio, text overlays and Media3-powered export.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoEditorScreen(
    viewModel: VideoEditorViewModel,
    initialUri: Uri? = null,
    initialIsVideo: Boolean = true,
    initialDurationMs: Long = 60000L,
    onExportCompleted: (Uri?) -> Unit = {},
    onCancel: () -> Unit = {}
) {
    val context = LocalContext.current
    val inputUri by viewModel.inputUri.collectAsState()
    val isVideo by viewModel.isVideo.collectAsState()
    val videoDurationMs by viewModel.videoDurationMs.collectAsState()
    val selectedFilter by viewModel.selectedFilter.collectAsState()
    val filterIntensity by viewModel.filterIntensity.collectAsState()
    val selectedAudio by viewModel.selectedAudio.collectAsState()
    val audioVolume by viewModel.audioVolume.collectAsState()
    val originalAudioVolume by viewModel.originalAudioVolume.collectAsState()
    val trimStartMs by viewModel.trimStartMs.collectAsState()
    val trimEndMs by viewModel.trimEndMs.collectAsState()
    val playbackSpeed by viewModel.playbackSpeed.collectAsState()
    val aspectRatio by viewModel.aspectRatio.collectAsState()
    val textOverlays by viewModel.textOverlays.collectAsState()
    val isExporting by viewModel.isExporting.collectAsState()
    val exportProgress by viewModel.exportProgress.collectAsState()
    val showFilterPicker by viewModel.showFilterPicker.collectAsState()
    val showMusicPicker by viewModel.showMusicPicker.collectAsState()
    val showTextDialog by viewModel.showTextDialog.collectAsState()
    val exportError by viewModel.exportError.collectAsState()

    var isPlaying by remember { mutableStateOf(false) }
    var showTrimEditor by remember { mutableStateOf(false) }

    val pickMediaLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) viewModel.loadMedia(uri, true, 60000L)
    }

    LaunchedEffect(initialUri, initialIsVideo, initialDurationMs) {
        if (initialUri != null) {
            viewModel.loadMedia(initialUri, initialIsVideo, initialDurationMs)
        }
    }

    fun startExport(withoutMusic: Boolean = false) {
        val uri = inputUri ?: return
        val outUri = Uri.fromFile(File(context.cacheDir, "kolab_export_${System.currentTimeMillis()}.mp4"))
        viewModel.export(
            context = context.applicationContext,
            inputUri = uri,
            outputUri = outUri,
            filter = selectedFilter,
            intensity = filterIntensity,
            trimStartMs = trimStartMs,
            trimEndMs = trimEndMs,
            audioTrack = if (withoutMusic) null else selectedAudio,
            audioVolume = audioVolume,
            origAudioVol = originalAudioVolume,
            textOverlays = textOverlays,
            aspectRatio = aspectRatio,
            callback = { success, resultUri, error ->
                if (success) {
                    onExportCompleted(resultUri)
                } else if (!withoutMusic && selectedAudio != null) {
                    // Placeholder or unreachable preview URLs must never block export.
                    startExport(withoutMusic = true)
                } else {
                    android.widget.Toast.makeText(
                        context,
                        error ?: "Export failed",
                        android.widget.Toast.LENGTH_LONG
                    ).show()
                }
            }
        )
    }

    Scaffold(
        containerColor = Color(0xFF020617),
        topBar = {
            TopAppBar(
                title = { Text("Kolab Studio", color = Color.White, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF020617)),
                navigationIcon = {
                    IconButton(onClick = onCancel) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    TextButton(
                        onClick = { if (!isExporting && inputUri != null) startExport() },
                        enabled = !isExporting && inputUri != null
                    ) {
                        Text("Export", color = Color(0xFFA5B4FC), fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // ── Preview area ──────────────────────────────────────────────
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF0F172A)),
                contentAlignment = Alignment.Center
            ) {
                if (inputUri != null && isVideo) {
                    VideoPreview(
                        uri = inputUri,
                        isPlaying = isPlaying,
                        onPlayPause = { isPlaying = !isPlaying },
                        filter = selectedFilter,
                        intensity = filterIntensity
                    )
                    // Live text overlay preview
                    textOverlays.forEach { overlay ->
                        Text(
                            text = overlay.text,
                            color = Color(overlay.color),
                            fontSize = overlay.size.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(
                                    start = (overlay.x * 200).dp,
                                    top = (overlay.y * 300).dp
                                )
                        )
                    }
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "Select a video to start editing",
                            color = Color(0xFF94A3B8),
                            fontSize = 15.sp
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = {
                                pickMediaLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1))
                        ) {
                            Text("Choose video", color = Color.White)
                        }
                    }
                }

                if (isExporting) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0x99020617)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = Color(0xFF6366F1))
                            Spacer(Modifier.height(12.dp))
                            Text(
                                "Exporting ${(exportProgress * 100).toInt()}%",
                                color = Color.White,
                                fontSize = 14.sp
                            )
                            Spacer(Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { exportProgress },
                                modifier = Modifier
                                    .fillMaxWidth(0.6f)
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = Color(0xFF6366F1)
                            )
                        }
                    }
                }
            }

            if (exportError != null) {
                Text(
                    text = exportError ?: "",
                    color = Color(0xFFFCA5A5),
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // ── Active edit summary ───────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("${trimStartMs / 1000}s – ${trimEndMs / 1000}s", color = Color(0xFF94A3B8), fontSize = 12.sp)
                Text("$playbackSpeed×", color = Color(0xFF94A3B8), fontSize = 12.sp)
                Text(aspectRatio, color = Color(0xFF94A3B8), fontSize = 12.sp)
                if (selectedFilter != null) Text(selectedFilter?.name ?: "", color = Color(0xFFA5B4FC), fontSize = 12.sp)
                if (selectedAudio != null) Text("♪ ${selectedAudio?.title}", color = Color(0xFFA5B4FC), fontSize = 12.sp)
            }

            // ── CapCut-style tool bar ─────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0F172A))
                    .padding(horizontal = 8.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                EditorTool("Filters", selectedFilter != null, { viewModel.openFilterPicker() })
                EditorTool("Music", selectedAudio != null, { viewModel.openMusicPicker() })
                EditorTool("Trim", showTrimEditor, { showTrimEditor = true })
                EditorTool("Text", textOverlays.isNotEmpty(), { viewModel.openTextDialog() })
            }

            Spacer(Modifier.height(12.dp))
            Button(
                onClick = { if (!isExporting && inputUri != null) startExport() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(48.dp),
                enabled = !isExporting && inputUri != null,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1))
            ) {
                Text("Export Video", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
            Spacer(Modifier.height(20.dp))
        }
    }

    if (showFilterPicker) {
        FilterPicker(
            filters = viewModel.allFilters,
            selectedFilter = selectedFilter,
            intensity = filterIntensity,
            onSelect = viewModel::selectFilter,
            onIntensityChange = viewModel::setFilterIntensity,
            onClose = viewModel::closeFilterPicker
        )
    }

    if (showMusicPicker) {
        MusicPicker(
            tracks = viewModel.allTracks,
            selectedTrack = selectedAudio,
            volume = audioVolume,
            onSelect = viewModel::selectAudio,
            onVolumeChange = viewModel::setAudioVolume,
            onClose = viewModel::closeMusicPicker
        )
    }

    if (showTrimEditor) {
        TrimEditor(
            durationMs = if (videoDurationMs > 0) videoDurationMs else 60000L,
            trimStartMs = trimStartMs,
            trimEndMs = trimEndMs,
            playbackSpeed = playbackSpeed,
            aspectRatio = aspectRatio,
            originalAudioVolume = originalAudioVolume,
            onTrimRange = viewModel::setTrimRange,
            onSpeedChange = viewModel::setPlaybackSpeed,
            onAspectRatio = viewModel::setAspectRatio,
            onOriginalVolume = viewModel::setOriginalAudioVolume,
            onClose = { showTrimEditor = false }
        )
    }

    if (showTextDialog) {
        TextOverlayEditor(
            overlays = textOverlays,
            onAdd = { text, x, y, size, color ->
                viewModel.addTextOverlay(text, x, y, size, color)
            },
            onRemove = viewModel::removeTextOverlay,
            onClose = viewModel::closeTextDialog
        )
    }
}

@Composable
private fun EditorTool(label: String, active: Boolean, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        val icon = when (label) {
            "Filters" -> Icons.Filled.Tune
            "Music" -> Icons.Filled.MusicNote
            "Text" -> Icons.Filled.TextFields
            else -> Icons.Filled.Tune
        }
        Icon(icon, contentDescription = label, tint = if (active) Color(0xFFA5B4FC) else Color(0xFFCBD5E1))
        Spacer(Modifier.height(4.dp))
        Text(label, color = if (active) Color(0xFFA5B4FC) else Color(0xFF94A3B8), fontSize = 11.sp)
    }
}
