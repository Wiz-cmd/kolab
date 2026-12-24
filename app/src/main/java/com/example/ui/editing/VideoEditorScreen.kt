package com.example.ui.editing

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.ui.editing.models.VideoFilter
import com.example.ui.editing.models.findFilterById

@Composable
fun VideoEditorScreen(
    viewModel: VideoEditorViewModel,
    initialUri: Uri?,
    initialIsVideo: Boolean = true,
    initialDurationMs: Long = 60000,
    onExportCompleted: (Uri) -> Unit,
    onCancel: () -> Unit
) {
    val context = LocalContext.current

    val uri by viewModel.inputUri.collectAsState()
    val isVideo by viewModel.isVideo.collectAsState()
    val selectedFilter by viewModel.selectedFilter.collectAsState()
    val filterIntensity by viewModel.filterIntensity.collectAsState()
    val selectedAudio by viewModel.selectedAudio.collectAsState()
    val audioVolume by viewModel.audioVolume.collectAsState()
    val originalAudioVolume by viewModel.originalAudioVolume.collectAsState()
    val trimStartMs by viewModel.trimStartMs.collectAsState()
    val trimEndMs by viewModel.trimEndMs.collectAsState()
    val playbackSpeed by viewModel.playbackSpeed.collectAsState()
    val aspectRatio by viewModel.aspectRatio.collectAsState()
    val isExporting by viewModel.isExporting.collectAsState()
    val exportProgress by viewModel.exportProgress.collectAsState()
    val showFilterPicker by viewModel.showFilterPicker.collectAsState()
    val showMusicPicker by viewModel.showMusicPicker.collectAsState()
    val showTextDialog by viewModel.showTextDialog.collectAsState()
    val exportError by viewModel.exportError.collectAsState()

    // Media picker launcher
    val pickMediaLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.loadMedia(uri, true, 60000)
        }
    }

    // Initialize media on first composition
    androidx.compose.runtime.LaunchedEffect(initialUri, initialIsVideo, initialDurationMs) {
        if (initialUri != null) {
            viewModel.loadMedia(initialUri, initialIsVideo, initialDurationMs)
        }
    }

    var showTextInput by remember { mutableStateOf(false) }
    var newText by remember { mutableStateOf("") }
    var textX by remember { mutableStateOf(0.5f) }
    var textY by remember { mutableStateOf(0.5f) }
    var textSize by remember { mutableStateOf(24) }
    var textColor by remember { mutableStateOf(Color.White) }

    // Export
    val exportService = remember {
        ExportService(context)
    }

    androidx.compose.runtime.LaunchedEffect(exportError) {
        if (exportError != null) {
            // Show error via snackbar or dialog - for now just log
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Edit Video", style = androidx.compose.material3.TextStyle(fontWeight = androidx.compose.material3.FontWeight.Bold, color = Color.White)) },
                colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF020617)),
                navigationIcon = {
                    IconButton(onClick = { onCancel() }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    TextButton(
                        onClick = {
                            viewModel.export(
                                context = context.applicationContext,
                                inputUri = uri ?: return@TextButton,
                                outputUri = android.net.Uri.fromFile(java.io.File(context.cacheDir, "kolab_export_${System.currentTimeMillis()}.mp4")),
                                filter = selectedFilter,
                                intensity = filterIntensity,
                                trimStartMs = trimStartMs,
                                trimEndMs = trimEndMs,
                                audioTrack = selectedAudio,
                                audioVolume = audioVolume,
                                origAudioVol = originalAudioVolume,
                                textOverlays = viewModel.textOverlays.value,
                                aspectRatio = aspectRatio,
                                callback = { success, outputUri, error ->
                                    if (success && outputUri != null) {
                                        onExportCompleted(outputUri)
                                    } else {
                                        viewModel._exportError.value = error ?: "Export failed"
                                    }
                                }
                            )
                        },
                        enabled = viewModel.canExport && !isExporting,
                        colors = androidx.compose.material3.TextButtonDefaults.textButtonColors(
                            containerColor = Color(0xFF334155)
                        )
                    ) {
                        if (isExporting) {
                            androidx.compose.material3.CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                color = Color.White,
                                modifier = androidx.compose.ui.Modifier.size(16.dp)
                            )
                        } else {
                            Text(text = "Export")
                        }
                    }
                },
                elevation = 4.dp
            )
        },
        snackbarHost = { SnackbarHost(hostState = viewModel.snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFF020617))
        ) {
            // ── Preview ──
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(320.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF1E293B))
                    .align(androidx.compose.ui.Alignment.CenterHorizontally)
                    .clickable { if (uri == null) pickMediaLauncher.launch(null) }
            ) {
                VideoPreview(
                    uri = uri,
                    isPlaying = !isExporting,
                    onPlayPause = { /* toggle via viewModel if needed */ },
                    filter = selectedFilter,
                    intensity = filterIntensity
                )

                if (uri == null) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .align(androidx.compose.ui.Alignment.Center)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Image,
                                contentDescription = "Select media",
                                tint = Color(0xFF64748B),
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Select Media",
                                style = androidx.compose.material3.TextStyle(
                                    fontSize = 16.sp,
                                    fontWeight = androidx.compose.material3.FontWeight.Medium,
                                    color = Color.White
                                )
                            )
                            Text(
                                text = "Tap to choose a video or image to edit",
                                style = androidx.compose.material3.TextStyle(
                                    fontSize = 12.sp,
                                    color = Color(0xFF94A3B8)
                                )
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── Filter row ──
            androidx.compose.material3.Text(
                text = "Filter",
                style = androidx.compose.material3.TextStyle(
                    fontSize = 14.sp,
                    fontWeight = androidx.compose.material3.FontWeight.Medium,
                    color = Color(0xFF94A3B8)
                ),
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))

            androidx.compose.foundation.lazy.LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    items = viewModel.allFilters,
                    key = { it.id }
                ) { filter ->
                    FilterChipItem(
                        filter = filter,
                        isSelected = selectedFilter?.id == filter.id,
                        onClick = { viewModel.selectFilter(filter) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // ── Intensity slider ──
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = androidx.compose.foundation.layout.Alignment.CenterVertically
            ) {
                Text(
                    text = "Intensity",
                    style = androidx.compose.material3.TextStyle(
                        fontSize = 12.sp,
                        color = Color(0xFF94A3B8)
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))
                Slider(
                    value = filterIntensity,
                    onValueChange = { viewModel.setFilterIntensity(it) },
                    valueRange = 0f..1f,
                    steps = 10,
                    colors = androidx.compose.material3.SliderDefaults.colors(
                        activeTrackColor = Color(0xFF6366F1)
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${(filterIntensity * 100).toInt()}%",
                    style = androidx.compose.material3.TextStyle(
                        fontSize = 12.sp,
                        color = Color.White
                    ),
                    modifier = Modifier.width(40.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // ── Music row ──
            androidx.compose.material3.Text(
                text = "Music",
                style = androidx.compose.material3.TextStyle(
                    fontSize = 14.sp,
                    fontWeight = androidx.compose.material3.FontWeight.Medium,
                    color = Color(0xFF94A3B8)
                ),
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))

            androidx.compose.foundation.lazy.LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(70.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    items = viewModel.allTracks,
                    key = { it.id }
                ) { track ->
                    MusicTrackItem(
                        track = track,
                        isSelected = selectedAudio?.id == track.id,
                        onClick = { viewModel.selectAudio(track) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // ── Volume controls ──
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = androidx.compose.foundation.layout.Alignment.CenterVertically
            ) {
                Text(
                    text = "Music Volume",
                    style = androidx.compose.material3.TextStyle(
                        fontSize = 12.sp,
                        color = Color(0xFF94A3B8)
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))
                Slider(
                    value = audioVolume,
                    onValueChange = { viewModel.setAudioVolume(it) },
                    valueRange = 0f..1f,
                    steps = 10,
                    colors = androidx.compose.material3.SliderDefaults.colors(
                        activeTrackColor = Color(0xFF6366F1)
                    )
                )
            }

            if (isVideo) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalAlignment = androidx.compose.foundation.layout.Alignment.CenterVertically
                ) {
                    Text(
                        text = "Original Audio",
                        style = androidx.compose.material3.TextStyle(
                            fontSize = 12.sp,
                            color = Color(0xFF94A3B8)
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Slider(
                        value = originalAudioVolume,
                        onValueChange = { viewModel.setOriginalAudioVolume(it) },
                        valueRange = 0f..1f,
                        steps = 10,
                        colors = androidx.compose.material3.SliderDefaults.colors(
                            activeTrackColor = Color(0xFF6366F1)
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // ── Trim editor (video only) ──
            if (isVideo) {
                TrimEditor(
                    startMs = trimStartMs,
                    endMs = trimEndMs,
                    maxMs = viewModel.videoDurationMs.value,
                    onTrimChanged = { s, e -> viewModel.setTrimRange(s, e) }
                )
                Spacer(modifier = Modifier.height(20.dp))
            }

            // ── Aspect ratio & speed ──
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = androidx.compose.foundation.layout.Alignment.CenterVertically
            ) {
                Text(
                    text = "Aspect",
                    style = androidx.compose.material3.TextStyle(
                        fontSize = 12.sp,
                        color = Color(0xFF94A3B8)
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))
                AspectRatioSelector(
                    selected = aspectRatio,
                    onSelected = { viewModel.setAspectRatio(it) }
                )
                Spacer(modifier = Modifier.width(0.dp).weight(1f))
                Text(
                    text = "Speed ${playbackSpeed.toString().take(3)}x",
                    style = androidx.compose.material3.TextStyle(
                        fontSize = 12.sp,
                        color = Color(0xFF94A3B8)
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))
                Slider(
                    value = playbackSpeed,
                    onValueChange = { viewModel.setPlaybackSpeed(it) },
                    valueRange = 0.5f..2.0f,
                    steps = 3,
                    colors = androidx.compose.material3.SliderDefaults.colors(
                        activeTrackColor = Color(0xFF6366F1)
                    )
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // ── Text overlay ──
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = androidx.compose.foundation.layout.Alignment.CenterVertically
            ) {
                Text(
                    text = "Text",
                    style = androidx.compose.material3.TextStyle(
                        fontSize = 14.sp,
                        fontWeight = androidx.compose.material3.FontWeight.Medium,
                        color = Color(0xFF94A3B8)
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = { viewModel.openTextDialog() },
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF334155)
                    )
                ) {
                    Text(text = "Add Text Overlay")
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // ── Export button ──
            Button(
                onClick = {
                    viewModel.export(
                        context = context.applicationContext,
                        inputUri = uri ?: return,
                        outputUri = android.net.Uri.fromFile(java.io.File(context.cacheDir, "kolab_export_${System.currentTimeMillis()}.mp4")),
                        filter = selectedFilter,
                        intensity = filterIntensity,
                        trimStartMs = trimStartMs,
                        trimEndMs = trimEndMs,
                        audioTrack = selectedAudio,
                        audioVolume = audioVolume,
                        origAudioVol = originalAudioVolume,
                        textOverlays = viewModel.textOverlays.value,
                        aspectRatio = aspectRatio,
                        callback = { success, outputUri, error ->
                            if (success && outputUri != null) {
                                onExportCompleted(outputUri)
                            } else {
                                viewModel._exportError.value = error ?: "Export failed"
                            }
                        }
                    )
                },
                enabled = viewModel.canExport && !isExporting,
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF6366F1),
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .padding(horizontal = 20.dp)
            ) {
                if (isExporting) {
                    androidx.compose.material3.CircularProgressIndicator(
                        strokeWidth = 2.dp,
                        color = Color.White,
                        modifier = androidx.compose.ui.Modifier.size(16.dp)
                    )
                } else {
                    Text(text = "Export Video")
                }
            }
        }

        // ── Overlays ──
        AnimatedVisibility(
            visible = showFilterPicker,
            enter = fadeIn(tween(200)) + slideInVertically(initialOffsetY = { 400 }, tween(200)),
            exit = fadeOut(tween(200)) + slideInVertically(targetOffsetY = { 400 }, tween(200))
        ) {
            FilterPicker(
                filters = viewModel.allFilters,
                selected = selectedFilter,
                intensity = filterIntensity,
                onSelect = { filter ->
                    viewModel.selectFilter(filter)
                    viewModel.closeFilterPicker()
                },
                onIntensityChange = { viewModel.setFilterIntensity(it) },
                onClose = { viewModel.closeFilterPicker() }
            )
        }

        AnimatedVisibility(
            visible = showMusicPicker,
            enter = fadeIn(tween(200)) + slideInVertically(initialOffsetY = { 400 }, tween(200)),
            exit = fadeOut(tween(200)) + slideInVertically(targetOffsetY = { 400 }, tween(200))
        ) {
            MusicPicker(
                tracks = viewModel.allTracks,
                selected = selectedAudio,
                onSelect = { track ->
                    viewModel.selectAudio(track)
                    viewModel.closeMusicPicker()
                },
                onClose = { viewModel.closeMusicPicker() }
            )
        }

        if (showTextDialog) {
            TextOverlayEditor(
                visible = showTextDialog,
                onDismiss = { viewModel.closeTextDialog() },
                onSave = { text, x, y, size, color ->
                    viewModel.addTextOverlay(text, x, y, size, color)
                    viewModel.closeTextDialog()
                }
            )
        }
    }
}

// ── Sub-components (inline for self-containment) ──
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
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(8.dp))
                    .background(filter.thumbnailColor)
                    .alpha(if (isSelected) 1f else 0.6f)
            )
            if (isSelected) {
                Icon(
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
        Text(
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

@Composable
private fun MusicTrackItem(
    track: com.example.ui.editing.models.AudioTrack,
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
            Icon(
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
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "Selected",
                tint = Color(0xFF6366F1),
                modifier = androidx.compose.ui.Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun AspectRatioSelector(
    selected: String,
    onSelected: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = androidx.compose.foundation.layout.Alignment.CenterVertically
    ) {
        listOf("9:16", "1:1", "16:9").forEach { ratio ->
            TextButton(
                onClick = { onSelected(ratio) },
                colors = androidx.compose.material3.TextButtonDefaults.textButtonColors(
                    containerColor = if (selected == ratio) Color(0xFF6366F1) else Color.Transparent,
                    contentColor = if (selected == ratio) Color.White else Color(0xFF94A3B8)
                )
            ) {
                Text(text = ratio)
            }
        }
    }
}
