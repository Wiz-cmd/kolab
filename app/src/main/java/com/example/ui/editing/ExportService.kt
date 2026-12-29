package com.example.ui.editing

import android.content.Context
import android.graphics.Typeface
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.text.SpannableString
import android.text.style.AbsoluteSizeSpan
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import androidx.media3.common.Effect
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.BaseAudioProcessor
import androidx.media3.effect.Brightness
import androidx.media3.effect.Contrast
import androidx.media3.effect.HslAdjustment
import androidx.media3.effect.OverlayEffect
import androidx.media3.effect.OverlaySettings
import androidx.media3.effect.RgbAdjustment
import androidx.media3.effect.ScaleAndRotateTransformation
import androidx.media3.effect.SpeedChangeEffect
import androidx.media3.effect.TextOverlay
import androidx.media3.effect.TextureOverlay
import androidx.media3.transformer.Composition
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.EditedMediaItemSequence
import androidx.media3.transformer.Effects
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ProgressHolder
import androidx.media3.transformer.Transformer
import androidx.media3.transformer.TransformationRequest
import com.example.ui.editing.models.AudioTrack
import com.example.ui.editing.models.TextOverlay as EditorTextOverlay
import com.example.ui.editing.models.VideoFilter
import com.google.common.collect.ImmutableList
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.max

/**
 * Exports edited videos using AndroidX Media3 Transformer (GPU-accelerated
 * OpenGL effects + hardware codecs). Supports trimming, colour filters, aspect
 * ratio crop, speed, timed text overlays, and background-music mixing.
 *
 * Transformer must be used on the main thread; callbacks are posted to main.
 */
class ExportService(private val context: Context) {

    private var activeTransformer: Transformer? = null
    private val mainHandler = Handler(Looper.getMainLooper())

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
        textOverlays: List<EditorTextOverlay>,
        aspectRatio: String,
        playbackSpeed: Float = 1.0f,
        progress: ((Float) -> Unit)? = null,
        callback: (success: Boolean, outputUri: Uri?, error: String?) -> Unit
    ) {
        cancel()
        mainHandler.post {
            try {
                val durationMs = (trimEndMs - trimStartMs).coerceAtLeast(1000L)
                val target = targetSize(aspectRatio)
                val inputSize = probeVideoSize(inputUri)

                val videoEffects = buildVideoEffects(
                    filter = filter,
                    intensity = intensity,
                    targetWidth = target.first,
                    targetHeight = target.second,
                    inputWidth = inputSize.first,
                    inputHeight = inputSize.second,
                    textOverlays = textOverlays,
                    trimStartMs = trimStartMs,
                    speed = playbackSpeed
                )

                val videoAudioProcessors = mutableListOf<AudioProcessor>()
                if (origAudioVol < 0.99f) {
                    videoAudioProcessors.add(VolumeAudioProcessor(origAudioVol))
                }
                if (playbackSpeed != 1.0f) {
                    val speedProvider = object : androidx.media3.common.audio.SpeedProvider {
                        override fun getSpeed(timeUs: Long): Float = playbackSpeed
                        override fun getNextSpeedChangeTimeUs(timeUs: Long): Long = Long.MAX_VALUE
                    }
                    val speedPair = Effects.createExperimentalSpeedChangingEffect(speedProvider)
                    speedPair.first?.let { videoAudioProcessors.add(it) }
                    speedPair.second?.let { videoEffects.add(it) }
                }

                val outputFile = File(outputUri.path ?: "")
                outputFile.parentFile?.mkdirs()
                if (outputFile.exists()) outputFile.delete()

                val clippedVideo = MediaItem.Builder()
                    .setUri(inputUri)
                    .setClippingConfiguration(
                        MediaItem.ClippingConfiguration.Builder()
                            .setStartPositionMs(trimStartMs)
                            .setEndPositionMs(trimEndMs)
                            .build()
                    )
                    .build()

                val videoItem = EditedMediaItem.Builder(clippedVideo)
                    .setEffects(Effects(videoAudioProcessors, videoEffects))
                    .setRemoveAudio(origAudioVol <= 0.01f)
                    .build()

                val transformationRequest = TransformationRequest.Builder()
                    .setVideoMimeType(MimeTypes.VIDEO_H264)
                    .setAudioMimeType(MimeTypes.AUDIO_AAC)
                    .build()

                val transformerBuilder = Transformer.Builder(context)
                    .setTransformationRequest(transformationRequest)

                val musicUri = audioTrack?.previewUrl?.let { Uri.parse(it) }
                val canMixMusic = musicUri != null &&
                    (musicUri.scheme == "http" || musicUri.scheme == "https" ||
                        musicUri.scheme == "file" || musicUri.scheme == "content")

                val transformer = if (canMixMusic && audioVolume > 0.01f) {
                    val musicItem = EditedMediaItem.Builder(
                        MediaItem.Builder()
                            .setUri(musicUri!!)
                            .setClippingConfiguration(
                                MediaItem.ClippingConfiguration.Builder()
                                    .setEndPositionMs(durationMs)
                                    .build()
                            )
                            .build()
                    )
                        .setEffects(
                            Effects(
                                listOf(VolumeAudioProcessor(audioVolume.coerceIn(0f, 1f))),
                                emptyList()
                            )
                        )
                        .build()
                    transformerBuilder.build().apply {
                        start(
                            Composition.Builder(
                                EditedMediaItemSequence(videoItem),
                                EditedMediaItemSequence(musicItem)
                            ).build(),
                            outputFile.absolutePath
                        )
                    }
                } else {
                    transformerBuilder.build().apply {
                        start(videoItem, outputFile.absolutePath)
                    }
                }

                activeTransformer = transformer
                val holder = ProgressHolder()
                val poll = object : Runnable {
                    override fun run() {
                        if (activeTransformer !== transformer) return
                        val state = transformer.getProgress(holder)
                        if (state == Transformer.PROGRESS_STATE_AVAILABLE) {
                            progress?.invoke(holder.progress / 100f)
                        }
                        if (state != Transformer.PROGRESS_STATE_NOT_STARTED) {
                            mainHandler.postDelayed(this, 150L)
                        }
                    }
                }
                mainHandler.post(poll)

                var finished = false
                fun finish(success: Boolean, error: String?) {
                    if (finished) return
                    finished = true
                    if (activeTransformer === transformer) activeTransformer = null
                    if (success) progress?.invoke(1f)
                    callback(success, if (success) outputUri else null, error)
                }

                transformer.addListener(object : Transformer.Listener {
                    override fun onCompleted(
                        composition: Composition,
                        exportResult: androidx.media3.transformer.ExportResult
                    ) = finish(true, null)

                    override fun onTransformationCompleted(inputMediaItem: MediaItem) =
                        finish(true, null)

                    override fun onError(
                        composition: Composition,
                        exportResult: androidx.media3.transformer.ExportResult,
                        exportException: ExportException
                    ) = finish(false, exportException.message ?: "Export failed")

                    override fun onTransformationError(
                        inputMediaItem: MediaItem,
                        exception: Exception
                    ) = finish(false, exception.message ?: "Export failed")
                })
            } catch (e: Exception) {
                activeTransformer = null
                callback(false, null, e.message ?: "Export failed")
            }
        }
    }

    fun cancel() {
        mainHandler.post {
            activeTransformer?.cancel()
            activeTransformer = null
        }
    }

    // ── Effect builders ──

    private fun targetSize(aspectRatio: String): Pair<Int, Int> = when (aspectRatio) {
        "1:1" -> 720 to 720
        "16:9" -> 1280 to 720
        else -> 720 to 1280
    }

    private fun probeVideoSize(uri: Uri): Pair<Int, Int> {
        return try {
            val retriever = MediaMetadataRetriever()
            retriever.setDataSource(context, uri)
            val w = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toIntOrNull() ?: 720
            val h = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toIntOrNull() ?: 1280
            val rotation = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION)?.toIntOrNull() ?: 0
            retriever.release()
            if (rotation == 90 || rotation == 270) h to w else w to h
        } catch (_: Exception) {
            720 to 1280
        }
    }

    private fun buildVideoEffects(
        filter: VideoFilter?,
        intensity: Float,
        targetWidth: Int,
        targetHeight: Int,
        inputWidth: Int,
        inputHeight: Int,
        textOverlays: List<EditorTextOverlay>,
        trimStartMs: Long,
        speed: Float
    ): MutableList<Effect> {
        val effects = mutableListOf<Effect>()
        val s = intensity.coerceIn(0f, 1f)

        // 1. Cover-crop to target aspect ratio
        val inputAspect = inputWidth.toFloat() / inputHeight.coerceAtLeast(1)
        val targetAspect = targetWidth.toFloat() / targetHeight.coerceAtLeast(1)
        val scaleX: Float
        val scaleY: Float
        if (inputAspect > targetAspect) {
            scaleX = targetAspect / inputAspect
            scaleY = 1f
        } else {
            scaleX = 1f
            scaleY = inputAspect / targetAspect
        }
        effects.add(ScaleAndRotateTransformation.Builder().setScale(scaleX, scaleY).build())

        // 2. Colour grade matching NativeFilters preview
        if (filter != null && filter.id != "clean" && s > 0f) {
            val hsl = HslAdjustment.Builder()
            val rgb = RgbAdjustment.Builder()
            var rgbUsed = false
            var contrast = 1f
            var brightness = 0f
            when (filter.id) {
                "mono", "bw" -> hsl.adjustSaturation(-1f * s)
                "vivid" -> hsl.adjustSaturation(0.45f * s).adjustLightness(0.02f * s)
                "golden", "warm" -> {
                    rgb.setRedScale(1f + 0.12f * s)
                        .setGreenScale(1f + 0.04f * s)
                        .setBlueScale(1f - 0.10f * s)
                    rgbUsed = true
                    hsl.adjustSaturation(0.15f * s)
                }
                "cool" -> {
                    rgb.setRedScale(1f - 0.10f * s)
                        .setGreenScale(1f + 0.03f * s)
                        .setBlueScale(1f + 0.16f * s)
                    rgbUsed = true
                }
                "retro" -> {
                    hsl.adjustSaturation(-0.25f * s).adjustHue(0.04f * s)
                    contrast = 1f - 0.1f * s
                    brightness = 0.03f * s
                }
                "cinema" -> {
                    hsl.adjustSaturation(0.1f * s)
                    contrast = 1f + 0.12f * s
                    brightness = -0.03f * s
                }
                "night" -> {
                    hsl.adjustSaturation(-0.3f * s)
                    contrast = 1f + 0.08f * s
                    brightness = -0.1f * s
                }
                "dream" -> {
                    hsl.adjustSaturation(0.2f * s).adjustLightness(0.05f * s)
                    brightness = 0.04f * s
                }
                "cross" -> {
                    rgb.setRedScale(1f + 0.18f * s).setBlueScale(1f - 0.18f * s)
                    rgbUsed = true
                    contrast = 1f + 0.08f * s
                }
            }
            effects.add(hsl.build())
            if (rgbUsed) effects.add(rgb.build())
            if (contrast != 1f) effects.add(Contrast(contrast))
            if (brightness != 0f) effects.add(Brightness(brightness))
        }

        // 3. Timed text overlays
        if (textOverlays.isNotEmpty()) {
            val overlays = textOverlays.map { overlay ->
                TimedTextOverlay(overlay, trimStartMs, targetWidth)
            }
            effects.add(OverlayEffect(ImmutableList.copyOf<TextureOverlay>(overlays)))
        }

        // 4. Speed
        if (speed != 1.0f) {
            effects.add(SpeedChangeEffect(speed))
        }

        return effects
    }

    // ── Text overlay ──

    private class TimedTextOverlay(
        private val overlay: EditorTextOverlay,
        private val trimStartMs: Long,
        private val outputWidth: Int
    ) : TextOverlay() {

        private val settings = OverlaySettings.Builder()
            .setBackgroundFrameAnchor(overlay.x.coerceIn(0f, 1f) * 2f - 1f, overlay.y.coerceIn(0f, 1f) * 2f - 1f)
            .setOverlayFrameAnchor(overlay.x.coerceIn(0f, 1f) * 2f - 1f, overlay.y.coerceIn(0f, 1f) * 2f - 1f)
            .build()

        override fun getText(presentationTimeUs: Long): SpannableString {
            val timeMs = presentationTimeUs / 1000L + trimStartMs
            if (timeMs < overlay.startMs || timeMs > overlay.endMs) return SpannableString("")
            val spannable = SpannableString(overlay.text)
            val sizePx = (overlay.size * (outputWidth / 360f)).toInt().coerceIn(16, 180)
            spannable.setSpan(AbsoluteSizeSpan(sizePx), 0, spannable.length, 0)
            spannable.setSpan(ForegroundColorSpan(overlay.color), 0, spannable.length, 0)
            spannable.setSpan(StyleSpan(Typeface.BOLD), 0, spannable.length, 0)
            return spannable
        }

        override fun getOverlaySettings(presentationTimeUs: Long): OverlaySettings = settings
    }

    /** Simple PCM volume multiplier for mixing original audio and music. */
    private class VolumeAudioProcessor(private val volume: Float) : BaseAudioProcessor() {
        override fun onConfigure(inputAudioFormat: AudioProcessor.AudioFormat): AudioProcessor.AudioFormat {
            if (inputAudioFormat.encoding != androidx.media3.common.C.ENCODING_PCM_16BIT &&
                inputAudioFormat.encoding != androidx.media3.common.C.ENCODING_PCM_FLOAT
            ) {
                throw AudioProcessor.UnhandledAudioFormatException(inputAudioFormat)
            }
            return inputAudioFormat
        }

        override fun isActive(): Boolean = volume < 0.999f && volume > 0.001f

        override fun queueInput(inputBuffer: ByteBuffer) {
            val count = inputBuffer.remaining()
            if (count == 0) return
            val out = replaceOutputBuffer(count)
            if (inputAudioFormat.encoding == androidx.media3.common.C.ENCODING_PCM_16BIT) {
                if (ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN) {
                    var i = 0
                    while (i + 1 < count) {
                        val sample = (inputBuffer.get(i).toInt() and 0xFF) or
                            (inputBuffer.get(i + 1).toInt() shl 8)
                        val scaled = (sample * volume).toInt().coerceIn(-32768, 32767)
                        out.put(i, (scaled and 0xFF).toByte())
                        out.put(i + 1, ((scaled shr 8) and 0xFF).toByte())
                        i += 2
                    }
                } else {
                    var i = 0
                    while (i + 1 < count) {
                        val sample = (inputBuffer.get(i).toInt() shl 8) or
                            (inputBuffer.get(i + 1).toInt() and 0xFF)
                        val scaled = (sample * volume).toInt().coerceIn(-32768, 32767)
                        out.put(i, ((scaled shr 8) and 0xFF).toByte())
                        out.put(i + 1, (scaled and 0xFF).toByte())
                        i += 2
                    }
                }
                out.position(count)
            } else {
                var i = 0
                while (i + 3 < count) {
                    val sample = java.lang.Float.intBitsToFloat(inputBuffer.getInt(i))
                    out.putFloat(i, sample * volume)
                    i += 4
                }
                out.position(count)
            }
            inputBuffer.position(inputBuffer.limit())
        }
    }
}
