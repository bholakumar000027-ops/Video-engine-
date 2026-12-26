package com.example.engine

import android.content.Context
import android.media.MediaCodecList
import android.net.Uri
import android.os.Handler
import android.os.Looper
import androidx.media3.common.Effect
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.Contrast
import androidx.media3.effect.HslAdjustment
import androidx.media3.effect.Presentation
import androidx.media3.effect.RgbAdjustment
import androidx.media3.transformer.Composition
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.ProgressHolder
import androidx.media3.transformer.Transformer
import com.example.model.ExportCodec
import com.example.model.ProjectSerializer
import com.example.model.TrackType
import com.example.model.VideoProject
import java.io.File

data class CodecCapability(
    val codec: ExportCodec,
    val supported: Boolean,
    val hardwareAccelerated: Boolean,
)

@UnstableApi
class VideoExportEngine(private val context: Context) {
    private val mainHandler = Handler(Looper.getMainLooper())
    private var activeTransformer: Transformer? = null
    private var progressRunnable: Runnable? = null

    fun detectSupportedCodecs(): List<CodecCapability> {
        val encoders = runCatching {
            MediaCodecList(MediaCodecList.REGULAR_CODECS).codecInfos.filter { it.isEncoder }
        }.getOrDefault(emptyList())

        return ExportCodec.entries.map { codec ->
            val matching = encoders.filter { info ->
                info.supportedTypes.any { it.equals(codec.mimeType, ignoreCase = true) }
            }
            val isHw = matching.any { info ->
                !info.name.contains("google", ignoreCase = true) &&
                    !info.name.contains("sw", ignoreCase = true) &&
                    !info.name.contains("c2.android", ignoreCase = true)
            }
            CodecCapability(
                codec = codec,
                supported = matching.isNotEmpty() || codec == ExportCodec.H264,
                hardwareAccelerated = isHw,
            )
        }
    }

    fun exportProjectJsonBundle(project: VideoProject): Result<File> = runCatching {
        val dir = File(context.filesDir, "exports").apply { mkdirs() }
        val safeName = project.name.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').ifBlank { "project" }
        val file = File(dir, "${safeName}_v${project.schemaVersion}.veai.json")
        file.writeText(ProjectSerializer.toJson(project))
        file
    }

    fun startRealMediaExport(
        project: VideoProject,
        onProgress: (Float, String) -> Unit,
        onComplete: (ExportOutcome) -> Unit,
    ) {
        cancel()
        val exportDir = File(context.filesDir, "exports").apply { mkdirs() }
        val safeName = project.name.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').ifBlank { "video_engine" }
        val ext = project.exportSettings.format.extension
        val outputFile = File(exportDir, "${safeName}_${System.currentTimeMillis()}.$ext")

        val videoClips = project.tracks
            .firstOrNull { it.type == TrackType.VIDEO }
            ?.clips
            ?.sortedBy { it.startMs }
            ?.filter { it.uriString.isNotBlank() }
            .orEmpty()

        if (videoClips.isEmpty()) {
            // Honest fallback: no real local video URI imported yet; export complete project package JSON
            val jsonFile = exportProjectJsonBundle(project).getOrElse {
                onComplete(ExportOutcome.Failure(it.localizedMessage ?: "Export failed"))
                return
            }
            onProgress(1f, "Saved project package (.veai.json) — import a device video for MP4 transcoding")
            onComplete(
                ExportOutcome.ProjectPackageSaved(
                    filePath = jsonFile.absolutePath,
                    sizeBytes = jsonFile.length(),
                )
            )
            return
        }

        val effects = buildMedia3Effects(project)
        val editedItems = videoClips.map { clip ->
            val clipping = MediaItem.ClippingConfiguration.Builder()
                .setStartPositionMs(clip.trimStartMs.coerceAtLeast(0L))
                .setEndPositionMs(clip.trimEndMs.coerceAtLeast(clip.trimStartMs + 500L))
                .build()
            val mediaItem = MediaItem.Builder()
                .setUri(Uri.parse(clip.uriString))
                .setClippingConfiguration(clipping)
                .build()
            EditedMediaItem.Builder(mediaItem)
                .setRemoveAudio(project.tracks.firstOrNull { it.type == TrackType.AUDIO }?.muted == true || clip.volume <= 0.01f)
                .setEffects(androidx.media3.transformer.Effects(emptyList(), effects))
                .build()
        }

        val sequence = androidx.media3.transformer.EditedMediaItemSequence.Builder(editedItems).build()
        val composition = Composition.Builder(listOf(sequence)).build()

        val transformer = Transformer.Builder(context)
            .setVideoMimeType(project.exportSettings.codec.mimeType)
            .addListener(object : Transformer.Listener {
                override fun onCompleted(composition: Composition, exportResult: ExportResult) {
                    stopPolling()
                    activeTransformer = null
                    onProgress(1f, "Render complete (${editedItems.size} clip(s))")
                    onComplete(
                        ExportOutcome.VideoExported(
                            filePath = outputFile.absolutePath,
                            sizeBytes = outputFile.length().coerceAtLeast(exportResult.fileSizeBytes),
                            durationMs = exportResult.durationMs,
                        )
                    )
                }

                override fun onError(
                    composition: Composition,
                    exportResult: ExportResult,
                    exportException: ExportException,
                ) {
                    stopPolling()
                    activeTransformer = null
                    onComplete(
                        ExportOutcome.Failure(
                            exportException.localizedMessage ?: "Media3 encoding error (${exportException.errorCodeName})"
                        )
                    )
                }
            })
            .build()

        activeTransformer = transformer
        onProgress(0.02f, "Initializing Media3 ${project.exportSettings.codec.label} (${editedItems.size} clip(s))...")

        try {
            transformer.start(composition, outputFile.absolutePath)
            startPolling(transformer, onProgress)
        } catch (e: Exception) {
            activeTransformer = null
            onComplete(ExportOutcome.Failure(e.localizedMessage ?: "Could not start Transformer"))
        }
    }

    private fun buildMedia3Effects(project: VideoProject): List<Effect> {
        val grade = project.colorGrade
        val list = mutableListOf<Effect>()

        val targetShort = project.exportSettings.resolution.shortEdge
        val (w, h) = if (project.canvasWidth >= project.canvasHeight) {
            ((targetShort * project.canvasWidth / project.canvasHeight.toFloat()).toInt() and 0xFFFE) to targetShort
        } else {
            targetShort to ((targetShort * project.canvasHeight / project.canvasWidth.toFloat()).toInt() and 0xFFFE)
        }
        list.add(Presentation.createForWidthAndHeight(w.coerceAtLeast(360), h.coerceAtLeast(360), Presentation.LAYOUT_SCALE_TO_FIT_WITH_CROP))

        val contrastDelta = (grade.contrast - 1f).coerceIn(-0.8f, 0.8f)
        if (kotlin.math.abs(contrastDelta) > 0.02f) {
            list.add(Contrast(contrastDelta))
        }

        val satDelta = ((grade.saturation - 1f) * 100f).coerceIn(-100f, 100f)
        val lightDelta = ((grade.exposure + grade.brightness) * 50f).coerceIn(-60f, 60f)
        if (kotlin.math.abs(satDelta) > 1f || kotlin.math.abs(lightDelta) > 1f) {
            list.add(
                HslAdjustment.Builder()
                    .adjustSaturation(satDelta)
                    .adjustLightness(lightDelta)
                    .build()
            )
        }

        val rGain = (1f + grade.temperature * 0.2f).coerceIn(0.6f, 1.4f)
        val gGain = (1f - grade.tint * 0.12f).coerceIn(0.7f, 1.3f)
        val bGain = (1f - grade.temperature * 0.2f).coerceIn(0.6f, 1.4f)
        if (kotlin.math.abs(grade.temperature) > 0.02f || kotlin.math.abs(grade.tint) > 0.02f) {
            list.add(
                RgbAdjustment.Builder()
                    .setRedScale(rGain)
                    .setGreenScale(gGain)
                    .setBlueScale(bGain)
                    .build()
            )
        }
        return list
    }

    private fun startPolling(transformer: Transformer, onProgress: (Float, String) -> Unit) {
        val holder = ProgressHolder()
        val runnable = object : Runnable {
            override fun run() {
                if (activeTransformer == null) return
                val state = transformer.getProgress(holder)
                if (state == Transformer.PROGRESS_STATE_AVAILABLE) {
                    val p = (holder.progress / 100f).coerceIn(0.02f, 0.99f)
                    onProgress(p, "Encoding frames · ${holder.progress}%")
                } else if (state == Transformer.PROGRESS_STATE_WAITING_FOR_AVAILABILITY) {
                    onProgress(0.15f, "Preparing decoder surface...")
                }
                mainHandler.postDelayed(this, 180L)
            }
        }
        progressRunnable = runnable
        mainHandler.postDelayed(runnable, 180L)
    }

    private fun stopPolling() {
        progressRunnable?.let { mainHandler.removeCallbacks(it) }
        progressRunnable = null
    }

    fun cancel() {
        stopPolling()
        runCatching { activeTransformer?.cancel() }
        activeTransformer = null
    }
}

sealed interface ExportOutcome {
    data class VideoExported(val filePath: String, val sizeBytes: Long, val durationMs: Long) : ExportOutcome
    data class ProjectPackageSaved(val filePath: String, val sizeBytes: Long) : ExportOutcome
    data class Failure(val message: String) : ExportOutcome
}

fun estimateFileSizeMb(durationMs: Long, bitrateMbps: Int, audioKbps: Int): Double {
    val sec = (durationMs.coerceAtLeast(1000L)) / 1000.0
    val totalBits = sec * (bitrateMbps * 1_000_000.0 + audioKbps * 1_000.0)
    return (totalBits / 8.0) / (1024.0 * 1024.0)
}
