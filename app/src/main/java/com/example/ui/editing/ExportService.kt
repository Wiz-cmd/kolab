package com.example.ui.editing

import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import com.arthenica.ffmpegkit.FFmpegKit
import com.arthenica.ffmpegkit.FFmpegKitConfig
import com.arthenica.ffmpegkit.FFmpegSessionCallback
import com.arthenica.ffmpegkit.ReturnCode
import com.example.ui.editing.models.AudioTrack
import com.example.ui.editing.models.TextOverlay
import com.example.ui.editing.models.VideoFilter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * ExportService wraps FFmpeg-kit to burn filters, trim video, mix audio, and
 * add text overlays into a final MP4.
 *
 * Usage:
 *   val service = ExportService(context)
 *   service.export(inputUri, outputUri, filter, trimStartMs, trimEndMs,
 *                  audioTrack, audioVolume, textOverlays) { success, outputUri ->
 *                       // handle result
 *                   }
 */
class ExportService(private val context: Context) {

    private var activeJob: Job? = null
    private val callbackHandler = Handler(Looper.getMainLooper())

    /**
     * Export a video with all editing applied.
     *
     * @param inputUri      Source video URI (file or content)
     * @param outputUri     Destination URI (will be created)
     * @param filter        Filter to burn in (null = none)
     * @param intensity     Filter strength 0.0-1.0
     * @param trimStartMs   Trim start (ms)
     * @param trimEndMs     Trim end (ms)
     * @param audioTrack    Optional music track to mix in
     * @param audioVolume   Music volume 0.0-1.0
     * @param origAudioVol  Original video audio volume 0.0-1.0
     * @param textOverlays  Text stickers with time ranges
     * @param aspectRatio   "9:16", "1:1", or "16:9"
     * @param callback      Called on completion with (success, outputUri or error)
     */
    fun export(
        inputUri: Uri,
        outputUri: Uri,
        filter: VideoFilter?,
        intensity: Float,
        trimStartMs: Long,
        trimEndMs: Long,
        audioTrack: AudioTrack?,
        audioVolume: Float,
        origAudioVol: Float,
        textOverlays: List<com.example.ui.editing.models.TextOverlay>,
        aspectRatio: String,
        callback: (success: Boolean, outputUri: Uri?, error: String?) -> Unit
    ) {
        activeJob = CoroutineScope(Dispatchers.Default).launch {
            try {
                val inputPath = uriToPath(inputUri)
                val outputPath = uriToPath(outputUri)

                // Ensure output directory exists
                val outputFile = File(outputPath)
                outputFile.parentFile.mkdirs()

                // Build FFmpeg filter_complex
                val filterComplex = buildFilterComplex(
                    filter = filter,
                    intensity = intensity,
                    trimStartMs = trimStartMs,
                    trimEndMs = trimEndMs,
                    audioTrack = audioTrack,
                    audioVolume = audioVolume,
                    origAudioVol = origAudioVol,
                    textOverlays = textOverlays,
                    aspectRatio = aspectRatio
                )

                val durationMs = trimEndMs - trimStartMs
                val durationSec = durationMs / 1000.0

                val args = mutableListOf<String>()
                args.add("-y") // overwrite output
                args.add("-i")
                args.add(inputPath)

                // If we have an audio track, add it as second input
                if (audioTrack != null) {
                    val audioPath = uriToPath(Uri.parse(audioTrack.previewUrl))
                    // Note: previewUrl may be a URL, not a local path. For production,
                    // download the preview first, then pass the local path here.
                    args.add("-i")
                    args.add(audioPath)
                }

                args.add("-filter_complex")
                args.add(filterComplex)

                args.add("-map")
                args.add("[v]")
                args.add("-map")
                args.add("[a]")

                args.add("-c:v")
                args.add("libx264")
                args.add("-preset")
                args.add("fast")
                args.add("-crf")
                args.add("23")
                args.add("-c:a")
                args.add("aac")
                args.add("-b:a")
                args.add("128k")
                args.add("-shortest")
                args.add("-t")
                args.add(durationSec.toString())
                args.add(outputPath)

                FFmpegKitConfig.enableRedirection(callback)

                val session = FFmpegKit.executeAsync(
                    args.joinToString(" "),
                    FFmpegSessionCallback { session ->
                        val rc = session.getReturnCode()
                        if (ReturnCode.isSuccess(rc)) {
                            callbackHandler.post {
                                callback(true, outputUri, null)
                            }
                        } else {
                            val failReason = session.getFailReason() ?: "Unknown FFmpeg error"
                            val logs = session.getLogs() ?: ""
                            callbackHandler.post {
                                callback(false, null, "$failReason: $logs")
                            }
                        }
                    },
                    { _, _ -> }, // log callback
                    { _, percentage -> },
                    { _, timeUs -> },
                    { _ -> }
                )

                session.join()

            } catch (e: Exception) {
                callbackHandler.post {
                    callback(false, null, e.message ?: "Export failed")
                }
            }
        }
    }

    fun cancel() {
        activeJob?.cancel()
        activeJob = null
    }

    // ── Helpers ──

    private fun uriToPath(uri: Uri): String {
        return if (uri.scheme == "file" || uri.scheme == null) {
            uri.path ?: uri.toString()
        } else {
            // Content URI: copy to cache first
            val file = File(context.cacheDir, "kolab_export_${System.currentTimeMillis()}.tmp")
            context.contentResolver.openInputStream(uri)?.use { input ->
                file.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            file.absolutePath
        }
    }

    /**
     * Build an FFmpeg filter_complex string that:
     * 1. Trims video to [trimStartMs, trimEndMs]
     * 2. Applies aspect ratio crop/pad
     * 3. Applies color filter (via `curves` or `eq`/`hue` etc.)
     * 4. Burns text overlays (drawtext)
     * 5. Mixes optional background music with original audio
     */
    private fun buildFilterComplex(
        filter: VideoFilter?,
        intensity: Float,
        trimStartMs: Long,
        trimEndMs: Long,
        audioTrack: AudioTrack?,
        audioVolume: Float,
        origAudioVol: Float,
        textOverlays: List<com.example.ui.editing.models.TextOverlay>,
        aspectRatio: String
    ): String {
        val startSec = trimStartMs / 1000.0
        val durationSec = (trimEndMs - trimStartMs) / 1000.0

        val parts = mutableListOf<String>()

        // 1. Trim + aspect ratio
        val trimFilter = "trim=start=$startSec:duration=$durationSec,setpts=PTS-STARTPTS"
        val scaleFilter = when (aspectRatio) {
            "1:1" -> "scale=720:720:force_original_aspect_ratio=decrease,pad=720:720:(ow-iw)/2:(oh-ih)/2"
            "16:9" -> "scale=1280:720:force_original_aspect_ratio=decrease,pad=1280:720:(ow-iw)/2:(oh-ih)/2"
            else -> "scale=720:1280:force_original_aspect_ratio=decrease,pad=720:1280:(ow-iw)/2:(oh-ih)/2" // 9:16
        }
        parts.add("[0:v]$trimFilter,$scaleFilter[v0]")

        // 2. Apply color filter via ffmpeg `eq` or `curves`
        val colorFilter = buildColorFilter(filter, intensity)
        if (colorFilter.isNotEmpty()) {
            parts.add("[v0]$colorFilter[v1]")
            parts.add("[v1]format=yuv420p[v]")
        } else {
            parts.add("[v0]format=yuv420p[v]")
        }

        // 3. Text overlays (drawtext)
        var textFilterInput = "[v]"
        var filterIndex = 1
        for (overlay in textOverlays) {
            val startSecOverlay = overlay.startMs / 1000.0
            val endSecOverlay = overlay.endMs / 1000.0
            val escapedText = overlay.text.replace("'", "\\'").replace(":", "\\:")
            val fontSize = overlay.size
            val fontColor = overlay.color
            val x = (overlay.x * 720).toInt() // assume 720 width base
            val y = (overlay.y * 1280).toInt() // assume 1280 height base for 9:16

            parts.add(
                "[$filterIndex-1:v]drawtext=text='$escapedText':x=$x:y=$y:" +
                "fontsize=$fontSize:fontcolor=$fontColor:" +
                "enable='between(t,$startSecOverlay,$endSecOverlay)'[v$filterIndex]"
            )
            textFilterInput = "[v$filterIndex]"
            filterIndex++
        }
        if (textOverlays.isNotEmpty()) {
            parts.add("$textFilterInput[v]")
        }

        // 4. Audio mixing
        if (audioTrack != null) {
            val audioStart = trimStartMs / 1000.0
            val audioFilter = "[1:a]atrim=start=$audioStart:duration=$durationSec,asetpts=PTS-STARTPTS,volume=$audioVolume[aud];" +
                "[0:a]volume=$origAudioVol[avod];" +
                "[aud][avod]amerge=inputs=2[a]"
            parts.add(audioFilter)
        } else {
            parts.add("[0:a]volume=$origAudioVol[a]")
        }

        return parts.joinToString(";")
    }

    /**
     * Map our VideoFilter to FFmpeg `eq`/`curves`/`hue` filters.
     * FFmpeg doesn't have named filters like "golden", so we approximate
     * with eq (contrast/brightness/saturation) and curves.
     */
    private fun buildColorFilter(filter: VideoFilter?, intensity: Float): String {
        if (filter == null || intensity <= 0f) return ""

        val s = intensity
        val sat = 1.0f
        val bri = 0.0f
        val con = 1.0f

        val eqArgs = when (filter.id) {
            "golden"   -> "saturation=${1.0 + 0.2 * s}:brightness=${0.05 * s}:contrast=${1.0 + 0.1 * s}"
            "cool"     -> "saturation=${1.0 + 0.1 * s}:brightness=${-0.05 * s}:contrast=${1.0 + 0.05 * s}"
            "vivid"    -> "saturation=${1.0 + 0.4 * s}:brightness=${0.02 * s}:contrast=${1.0 + 0.15 * s}"
            "mono"     -> "saturation=0"
            "retro"    -> "saturation=${1.0 - 0.2 * s}:brightness=${0.03 * s}:contrast=${1.0 - 0.1 * s}"
            "cinema"   -> "saturation=${1.0 + 0.1 * s}:brightness=${-0.03 * s}:contrast=${1.0 + 0.05 * s}"
            "warm"     -> "saturation=${1.0 + 0.15 * s}:brightness=${0.04 * s}:contrast=${1.0 + 0.05 * s}"
            "night"    -> "saturation=${1.0 - 0.3 * s}:brightness=${-0.1 * s}:contrast=${1.0 + 0.05 * s}"
            "dream"    -> "saturation=${1.0 + 0.2 * s}:brightness=${0.03 * s}:contrast=${0.95}"
            "bw"       -> "saturation=0"
            "cross"    -> "saturation=${1.0 + 0.1 * s}:contrast=${1.0 + 0.05 * s}"
            else       -> "saturation=1:brightness=0:contrast=1"
        }

        return "eq=$eqArgs"
    }
}
