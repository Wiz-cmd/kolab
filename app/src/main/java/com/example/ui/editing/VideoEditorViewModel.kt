package com.example.ui.editing

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ui.editing.models.AudioTrack
import com.example.ui.editing.models.DEFAULT_FILTERS
import com.example.ui.editing.models.TRENDING_TRACKS
import com.example.ui.editing.models.TextOverlay
import com.example.ui.editing.models.VideoFilter
import com.example.ui.editing.models.findFilterById
import com.example.ui.editing.models.findTrackById
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class VideoEditorViewModel : ViewModel() {

    // ── Input media ──
    private val _inputUri = MutableStateFlow<Uri?>(null)
    val inputUri: StateFlow<Uri?> = _inputUri.asStateFlow()

    private val _isVideo = MutableStateFlow(false)
    val isVideo: StateFlow<Boolean> = _isVideo.asStateFlow()

    private val _videoDurationMs = MutableStateFlow(0L)
    val videoDurationMs: StateFlow<Long> = _videoDurationMs.asStateFlow()

    // ── Editing state ──
    private val _selectedFilter = MutableStateFlow<VideoFilter?>(null)
    val selectedFilter: StateFlow<VideoFilter?> = _selectedFilter.asStateFlow()

    private val _filterIntensity = MutableStateFlow(1.0f)
    val filterIntensity: StateFlow<Float> = _filterIntensity.asStateFlow()

    private val _selectedAudio = MutableStateFlow<AudioTrack?>(null)
    val selectedAudio: StateFlow<AudioTrack?> = _selectedAudio.asStateFlow()

    private val _audioVolume = MutableStateFlow(0.8f)
    val audioVolume: StateFlow<Float> = _audioVolume.asStateFlow()

    private val _originalAudioVolume = MutableStateFlow(1.0f)
    val originalAudioVolume: StateFlow<Float> = _originalAudioVolume.asStateFlow()

    private val _trimStartMs = MutableStateFlow(0L)
    val trimStartMs: StateFlow<Long> = _trimStartMs.asStateFlow()

    private val _trimEndMs = MutableStateFlow(60000L) // default 60s cap
    val trimEndMs: StateFlow<Long> = _trimEndMs.asStateFlow()

    private val _playbackSpeed = MutableStateFlow(1.0f)
    val playbackSpeed: StateFlow<Float> = _playbackSpeed.asStateFlow()

    private val _aspectRatio = MutableStateFlow("9:16")
    val aspectRatio: StateFlow<String> = _aspectRatio.asStateFlow()

    private val _textOverlays = MutableStateFlow<List<TextOverlay>>(emptyList())
    val textOverlays: StateFlow<List<TextOverlay>> = _textOverlays.asStateFlow()

    // ── UI state ──
    private val _isExporting = MutableStateFlow(false)
    val isExporting: StateFlow<Boolean> = _isExporting.asStateFlow()

    private val _exportProgress = MutableStateFlow(0f)
    val exportProgress: StateFlow<Float> = _exportProgress.asStateFlow()

    private val _showFilterPicker = MutableStateFlow(false)
    val showFilterPicker: StateFlow<Boolean> = _showFilterPicker.asStateFlow()

    private val _showMusicPicker = MutableStateFlow(false)
    val showMusicPicker: StateFlow<Boolean> = _showMusicPicker.asStateFlow()

    private val _showTextDialog = MutableStateFlow(false)
    val showTextDialog: StateFlow<Boolean> = _showTextDialog.asStateFlow()

    private val _exportError = MutableStateFlow<String?>(null)
    val exportError: StateFlow<String?> = _exportError.asStateFlow()

    init {
        // Default to first 60 seconds if video is longer
        _trimEndMs.value = 60000
    }

    fun loadMedia(uri: Uri, isVideo: Boolean, durationMs: Long) {
        _inputUri.value = uri
        _isVideo.value = isVideo
        _videoDurationMs.value = durationMs
        _trimStartMs.value = 0
        _trimEndMs.value = durationMs.coerceAtMost(60000)
        _selectedFilter.value = null
        _filterIntensity.value = 1.0f
        _selectedAudio.value = null
        _audioVolume.value = 0.8f
        _originalAudioVolume.value = 1.0f
        _textOverlays.value = emptyList()
    }

    fun selectFilter(filter: VideoFilter?) {
        _selectedFilter.value = filter
    }

    fun setFilterIntensity(intensity: Float) {
        _filterIntensity.value = intensity.coerceIn(0f, 1f)
    }

    fun selectAudio(track: AudioTrack?) {
        _selectedAudio.value = track
    }

    fun setAudioVolume(volume: Float) {
        _audioVolume.value = volume.coerceIn(0f, 1f)
    }

    fun setOriginalAudioVolume(volume: Float) {
        _originalAudioVolume.value = volume.coerceIn(0f, 1f)
    }

    fun setTrimRange(startMs: Long, endMs: Long) {
        _trimStartMs.value = startMs.coerceAtLeast(0)
        _trimEndMs.value = endMs.coerceAtMost(_videoDurationMs.value).coerceAtLeast(startMs + 1000)
    }

    fun setPlaybackSpeed(speed: Float) {
        _playbackSpeed.value = speed.coerceIn(0.5f, 2.0f)
    }

    fun setAspectRatio(ratio: String) {
        _aspectRatio.value = ratio
    }

    fun addTextOverlay(text: String, x: Float, y: Float, size: Int, color: Int) {
        val overlay = TextOverlay(
            id = java.util.UUID.randomUUID().toString(),
            text = text,
            x = x,
            y = y,
            size = size,
            color = color,
            startMs = _trimStartMs.value,
            endMs = _trimEndMs.value
        )
        _textOverlays.value = _textOverlays.value + overlay
    }

    fun removeTextOverlay(id: String) {
        _textOverlays.value = _textOverlays.value.filter { it.id != id }
    }

    fun updateTextOverlay(id: String, text: String, x: Float, y: Float, size: Int, color: Int) {
        _textOverlays.value = _textOverlays.value.map {
            if (it.id == id) it.copy(text = text, x = x, y = y, size = size, color = color) else it
        }
    }

    fun openFilterPicker() {
        _showFilterPicker.value = true
    }

    fun closeFilterPicker() {
        _showFilterPicker.value = false
    }

    fun openMusicPicker() {
        _showMusicPicker.value = true
    }

    fun closeMusicPicker() {
        _showMusicPicker.value = false
    }

    fun openTextDialog() {
        _showTextDialog.value = true
    }

    fun closeTextDialog() {
        _showTextDialog.value = false
    }

    fun clearErrors() {
        _exportError.value = null
    }

    fun getFilterById(id: String): VideoFilter? = findFilterById(id)
    fun getTrackById(id: String): AudioTrack? = findTrackById(id)

    val allFilters: List<VideoFilter> get() = DEFAULT_FILTERS
    val allTracks: List<AudioTrack> get() = TRENDING_TRACKS

    val canExport: Boolean
        get() = _inputUri.value != null && !_isExporting.value

    private var exportService: ExportService? = null

    fun export(
        context: Context,
        inputUri: Uri,
        outputUri: Uri,
        filter: VideoFilter?,
        intensity: Float,
        trimStartMs: Long,
        trimEndMs: Long,
        audioTrack: AudioTrack?,
        audioVolume: Float,
        origAudioVol: Float,
        textOverlays: List<TextOverlay>,
        aspectRatio: String,
        callback: (success: Boolean, outputUri: Uri?, error: String?) -> Unit
    ) {
        if (_isExporting.value) return
        _isExporting.value = true
        _exportProgress.value = 0f
        _exportError.value = null

        val service = ExportService(context.applicationContext)
        exportService = service
        service.export(
            inputUri = inputUri,
            outputUri = outputUri,
            filter = filter,
            intensity = intensity,
            trimStartMs = trimStartMs,
            trimEndMs = trimEndMs,
            audioTrack = audioTrack,
            audioVolume = audioVolume,
            origAudioVol = origAudioVol,
            textOverlays = textOverlays,
            aspectRatio = aspectRatio,
            playbackSpeed = _playbackSpeed.value,
            progress = { p -> _exportProgress.value = p },
            callback = { success, uri, error ->
                _isExporting.value = false
                if (success) _exportProgress.value = 1f else _exportError.value = error
                callback(success, uri, error)
            }
        )
    }

    fun cancelExport() {
        exportService?.cancel()
        exportService = null
        _isExporting.value = false
        _exportProgress.value = 0f
    }

    override fun onCleared() {
        cancelExport()
        super.onCleared()
    }

    fun reset() {
        _inputUri.value = null
        _isVideo.value = false
        _videoDurationMs.value = 0
        _selectedFilter.value = null
        _filterIntensity.value = 1.0f
        _selectedAudio.value = null
        _audioVolume.value = 0.8f
        _originalAudioVolume.value = 1.0f
        _trimStartMs.value = 0
        _trimEndMs.value = 60000
        _playbackSpeed.value = 1.0f
        _aspectRatio.value = "9:16"
        _textOverlays.value = emptyList()
        _isExporting.value = false
        _exportProgress.value = 0f
        _exportError.value = null
    }
}
