package com.example.engine

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import com.example.R
import com.example.model.MediaAsset
import com.example.model.MediaSourceType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

object MediaMetadataEngine {

    suspend fun extractAsset(
        context: Context,
        uri: Uri,
        forcedSourceType: MediaSourceType? = null,
    ): MediaAsset = withContext(Dispatchers.IO) {
        val resolver = context.contentResolver
        val mime = resolver.getType(uri) ?: when (forcedSourceType) {
            MediaSourceType.IMAGE -> "image/jpeg"
            MediaSourceType.AUDIO -> "audio/mpeg"
            else -> "video/mp4"
        }
        val sourceType = forcedSourceType ?: when {
            mime.startsWith("image/") -> MediaSourceType.IMAGE
            mime.startsWith("audio/") -> MediaSourceType.AUDIO
            else -> MediaSourceType.VIDEO
        }

        var displayName = uri.lastPathSegment?.substringAfterLast('/') ?: "Imported Media"
        var sizeBytes = 0L
        runCatching {
            resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { c ->
                if (c.moveToFirst()) {
                    val nameIdx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIdx = c.getColumnIndex(OpenableColumns.SIZE)
                    if (nameIdx >= 0 && !c.isNull(nameIdx)) displayName = c.getString(nameIdx)
                    if (sizeIdx >= 0 && !c.isNull(sizeIdx)) sizeBytes = c.getLong(sizeIdx)
                }
            }
        }

        var durationMs = if (sourceType == MediaSourceType.IMAGE) 4500L else 6000L
        var width = 1080
        var height = 1920
        var fps = 30
        var missing = false

        if (sourceType == MediaSourceType.VIDEO || sourceType == MediaSourceType.AUDIO) {
            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(context, uri)
                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                    ?.toLongOrNull()?.let { if (it > 0) durationMs = it }
                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)
                    ?.toIntOrNull()?.let { if (it > 0) width = it }
                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)
                    ?.toIntOrNull()?.let { if (it > 0) height = it }
                val frameCount = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_FRAME_COUNT)
                    ?.toFloatOrNull()
                if (frameCount != null && durationMs > 0L) {
                    val calc = (frameCount / (durationMs / 1000f)).toInt()
                    if (calc in 10..120) fps = calc
                }
            } catch (_: Exception) {
                missing = sizeBytes == 0L
            } finally {
                runCatching { retriever.release() }
            }
        }

        MediaAsset(
            id = "asset_${UUID.randomUUID().toString().take(8)}",
            title = displayName.substringBeforeLast('.').ifBlank { displayName },
            uriString = uri.toString(),
            fallbackDrawable = when (sourceType) {
                MediaSourceType.IMAGE -> "img_sample_portrait"
                MediaSourceType.AUDIO -> "img_studio_hero"
                else -> "img_sample_cinema"
            },
            mimeType = mime,
            sourceTypeName = sourceType.name,
            durationMs = durationMs.coerceAtLeast(1000L),
            width = width,
            height = height,
            fps = fps,
            fileSizeBytes = sizeBytes,
            isMissing = missing,
        )
    }

    fun isUriAccessible(context: Context, uriString: String): Boolean {
        if (uriString.isBlank()) return true
        return runCatching {
            val uri = Uri.parse(uriString)
            context.contentResolver.openAssetFileDescriptor(uri, "r")?.use { true } ?: false
        }.getOrDefault(false)
    }

    fun resolveDrawableRes(name: String): Int = when (name) {
        "img_studio_hero" -> R.drawable.img_studio_hero
        "img_sample_cyber" -> R.drawable.img_sample_cyber
        "img_sample_portrait" -> R.drawable.img_sample_portrait
        else -> R.drawable.img_sample_cinema
    }

    fun formatFileSize(bytes: Long): String {
        if (bytes <= 0L) return "Sample"
        val kb = bytes / 1024.0
        val mb = kb / 1024.0
        return when {
            mb >= 1.0 -> String.format(java.util.Locale.US, "%.1f MB", mb)
            else -> String.format(java.util.Locale.US, "%.0f KB", kb)
        }
    }
}
