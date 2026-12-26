package com.example.model

import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.util.UUID

const val CURRENT_PROJECT_SCHEMA_VERSION = 1

enum class AspectRatioPreset(
    val label: String,
    val ratioLabel: String,
    val width: Int,
    val height: Int,
    val platformHint: String,
) {
    REELS_9_16("Reels / Shorts", "9:16", 1080, 1920, "Instagram Reels · YouTube Shorts"),
    YOUTUBE_16_9("YouTube", "16:9", 1920, 1080, "Widescreen Landscape"),
    SQUARE_1_1("Square", "1:1", 1080, 1080, "Social Feed Post"),
    PORTRAIT_4_5("Portrait", "4:5", 1080, 1350, "Instagram Portrait"),
    CLASSIC_3_4("Classic", "3:4", 1080, 1440, "Tall Portrait"),
    CUSTOM("Custom", "Custom", 1440, 1080, "Custom Canvas"),
}

enum class TrackType(val label: String) {
    VIDEO("Video"),
    OVERLAY("Overlay"),
    AUDIO("Audio"),
    TEXT("Text"),
    EFFECT("FX"),
}

enum class MediaSourceType {
    VIDEO,
    IMAGE,
    AUDIO,
    SAMPLE_ASSET,
}

enum class MaskShape(val label: String) {
    NONE("None"),
    CIRCLE("Circle"),
    ROUNDED("Rounded"),
    CINEMA_BARS("2.39:1"),
    DIAMOND("Diamond"),
    SPLIT("Split"),
}

enum class TransitionType(val label: String, val category: String) {
    NONE("None", "Basic"),
    FADE("Fade", "Basic"),
    DISSOLVE("Dissolve", "Basic"),
    ZOOM("Zoom In", "Motion"),
    SWIPE("Swipe", "Motion"),
    SLIDE("Slide", "Motion"),
    BLUR("Gaussian Blur", "Cinema"),
    SPIN("Spin Warp", "Motion"),
    GLITCH("Glitch Cut", "Stylized"),
    FLASH("White Flash", "Cinema"),
    RGB_SPLIT("RGB Shift", "Stylized"),
    WHIP_PAN("Whip Pan", "Motion"),
    PUSH("Push", "Basic"),
    PULL("Pull", "Basic"),
    CUBE_3D("3D Flip", "3D"),
}

enum class EffectCategory(val label: String) {
    VISUAL("Visual FX"),
    FACE("Face AI"),
    BODY("Body AI"),
    AI_SMART("Smart AI"),
}

enum class EffectPreset(
    val label: String,
    val category: EffectCategory,
    val description: String,
    val requiresCloudAi: Boolean = false,
) {
    LIQUID_RIPPLE("Liquid Ripple", EffectCategory.VISUAL, "Dynamic water wave refraction"),
    WAVE_DISTORT("Wave Distortion", EffectCategory.VISUAL, "Harmonic warp across frame"),
    GLITCH("Glitch", EffectCategory.VISUAL, "Digital scanline offset & jitter"),
    RGB_SPLIT("RGB Split", EffectCategory.VISUAL, "Chromatic channel separation"),
    VHS("VHS Retro", EffectCategory.VISUAL, "Analog tracking & warm tape wear"),
    FILM_GRAIN("Film Grain", EffectCategory.VISUAL, "35mm organic silver noise"),
    MOTION_BLUR("Motion Blur", EffectCategory.VISUAL, "Directional shutter trails"),
    NEON_GLOW("Neon Glow", EffectCategory.VISUAL, "Electric violet/cyan bloom"),
    LIGHT_LEAKS("Light Leaks", EffectCategory.VISUAL, "Anamorphic warm flare sweep"),
    LENS_FLARE("Lens Flare", EffectCategory.VISUAL, "Optical prism specular highlight"),
    PARTICLES("Cinema Particles", EffectCategory.VISUAL, "Floating atmospheric embers"),
    BLUR("Soft Blur", EffectCategory.VISUAL, "Creamy shallow focus blur"),
    SHARPEN("Crisp Sharpen", EffectCategory.VISUAL, "Micro-contrast detail boost"),
    PIXELATE("Pixelation", EffectCategory.VISUAL, "Mosaic privacy / retro grid"),
    CHROMATIC("Chromatic Ab.", EffectCategory.VISUAL, "Edge lens dispersion"),
    FACE_GLOW("Face Studio Glow", EffectCategory.FACE, "Soft portrait skin luminance"),
    FACE_RIPPLE("Face Ripple", EffectCategory.FACE, "Local portrait wave shader"),
    FACE_FRAME("Face Track Frame", EffectCategory.FACE, "Smart centered face framing"),
    BODY_OUTLINE("Body Neon Outline", EffectCategory.BODY, "Stylized silhouette rim glow"),
    BODY_WAVE("Body Liquid Wave", EffectCategory.BODY, "Full-frame motion ripple"),
    AI_ENHANCE("AI Auto Enhance", EffectCategory.AI_SMART, "Dynamic contrast & tone balance"),
    AI_BG_REMOVE("AI BG Removal", EffectCategory.AI_SMART, "Cloud segmentation recipe", true),
    AI_OBJECT_TRACK("Object Tracking", EffectCategory.AI_SMART, "Cloud motion lock plan", true),
}

enum class LutPreset(
    val label: String,
    val exposure: Float,
    val contrast: Float,
    val saturation: Float,
    val temperature: Float,
    val tint: Float,
    val highlights: Float,
    val shadows: Float,
) {
    NONE("Original", 0f, 1f, 1f, 0f, 0f, 0f, 0f),
    TEAL_ORANGE("Teal & Orange", 0.05f, 1.18f, 1.2f, 0.14f, -0.06f, -0.1f, 0.12f),
    KODAK_2383("Kodak 2383", 0.03f, 1.24f, 1.08f, 0.18f, 0.04f, -0.08f, -0.08f),
    CYBERPUNK("Cyber Neon", 0.04f, 1.28f, 1.38f, -0.22f, 0.28f, 0.12f, -0.15f),
    NOIR_BW("Noir Mono", 0.0f, 1.35f, 0.0f, 0.0f, 0.0f, 0.1f, -0.2f),
    MOODY_FOREST("Moody Blue", -0.08f, 1.14f, 0.78f, -0.18f, -0.04f, -0.18f, 0.08f),
    GOLDEN_HOUR("Golden Hour", 0.1f, 1.1f, 1.26f, 0.34f, 0.05f, 0.08f, 0.1f),
}

enum class TextAnimation(val label: String) {
    NONE("Static"),
    FADE_IN("Fade"),
    SLIDE_UP("Slide Up"),
    POP_SCALE("Pop"),
    TYPEWRITER("Typewriter"),
    NEON_PULSE("Neon Pulse"),
}

enum class ExportResolution(val label: String, val shortEdge: Int) {
    P480("480p", 480),
    P720("720p", 720),
    P1080("1080p", 1080),
    P1440("1440p", 1440),
    P2160("4K", 2160),
}

enum class ExportFormat(val label: String, val extension: String, val mimeType: String) {
    MP4("MP4", "mp4", "video/mp4"),
    MOV("MOV", "mov", "video/quicktime"),
    WEBM("WebM", "webm", "video/webm"),
}

enum class ExportCodec(val label: String, val mimeType: String) {
    H264("H.264 / AVC", "video/avc"),
    HEVC("H.265 / HEVC", "video/hevc"),
    VP9("VP9", "video/x-vnd.on2.vp9"),
    AV1("AV1", "video/av01"),
}

@JsonClass(generateAdapter = true)
data class ColorGradeState(
    val exposure: Float = 0f,       // -1f..1f
    val brightness: Float = 0f,     // -0.5f..0.5f
    val contrast: Float = 1f,       // 0.5f..1.8f
    val saturation: Float = 1f,     // 0f..2f
    val temperature: Float = 0f,    // -1f..1f
    val tint: Float = 0f,           // -1f..1f
    val highlights: Float = 0f,     // -1f..1f
    val shadows: Float = 0f,        // -1f..1f
    val whites: Float = 0f,         // -1f..1f
    val blacks: Float = 0f,         // -1f..1f
    val lutPresetName: String = LutPreset.NONE.name,
    val compareBeforeAfter: Boolean = false,
) {
    val lutPreset: LutPreset
        get() = LutPreset.entries.firstOrNull { it.name == lutPresetName } ?: LutPreset.NONE
}

@JsonClass(generateAdapter = true)
data class TimelineEffect(
    val id: String = UUID.randomUUID().toString(),
    val presetName: String,
    val intensity: Float = 0.65f,
    val startMs: Long = 0L,
    val durationMs: Long = 4000L,
    val enabled: Boolean = true,
    val keyframeStart: Float = 0.4f,
    val keyframeEnd: Float = 0.9f,
) {
    val preset: EffectPreset
        get() = EffectPreset.entries.firstOrNull { it.name == presetName } ?: EffectPreset.NEON_GLOW
}

@JsonClass(generateAdapter = true)
data class TextLayer(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val startMs: Long = 0L,
    val durationMs: Long = 3000L,
    val fontName: String = "Space Grotesk",
    val fontSizeSp: Float = 26f,
    val colorHex: Long = 0xFFFFFFFF,
    val outlineHex: Long = 0xFF080810,
    val outlineWidth: Float = 2f,
    val shadowEnabled: Boolean = true,
    val gradientEnabled: Boolean = false,
    val posX: Float = 0.5f,
    val posY: Float = 0.8f,
    val letterSpacing: Float = 0.5f,
    val lineSpacing: Float = 1.2f,
    val alignMode: String = "CENTER",
    val animationName: String = TextAnimation.FADE_IN.name,
    val isSubtitle: Boolean = false,
) {
    val animation: TextAnimation
        get() = TextAnimation.entries.firstOrNull { it.name == animationName } ?: TextAnimation.FADE_IN
}

@JsonClass(generateAdapter = true)
data class MediaAsset(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val uriString: String = "",
    val fallbackDrawable: String = "img_sample_cinema",
    val mimeType: String = "video/mp4",
    val sourceTypeName: String = MediaSourceType.SAMPLE_ASSET.name,
    val durationMs: Long = 5000L,
    val width: Int = 1920,
    val height: Int = 1080,
    val fps: Int = 30,
    val fileSizeBytes: Long = 0L,
    val isMissing: Boolean = false,
) {
    val sourceType: MediaSourceType
        get() = MediaSourceType.entries.firstOrNull { it.name == sourceTypeName } ?: MediaSourceType.SAMPLE_ASSET
}

@JsonClass(generateAdapter = true)
data class TimelineClip(
    val id: String = UUID.randomUUID().toString(),
    val assetId: String,
    val title: String,
    val uriString: String = "",
    val fallbackDrawable: String = "img_sample_cinema",
    val sourceTypeName: String = MediaSourceType.SAMPLE_ASSET.name,
    val startMs: Long = 0L,
    val durationMs: Long = 5000L,
    val trimStartMs: Long = 0L,
    val trimEndMs: Long = 5000L,
    val speed: Float = 1f,
    val volume: Float = 1f,
    val fadeInMs: Long = 0L,
    val fadeOutMs: Long = 0L,
    val opacity: Float = 1f,
    val scale: Float = 1f,
    val rotationDeg: Float = 0f,
    val panX: Float = 0f,
    val panY: Float = 0f,
    val flipH: Boolean = false,
    val flipV: Boolean = false,
    val reversed: Boolean = false,
    val chromaKeyEnabled: Boolean = false,
    val chromaKeyHex: Long = 0xFF00FF00,
    val maskShapeName: String = MaskShape.NONE.name,
    val transitionInName: String = TransitionType.NONE.name,
    val transitionDurationMs: Long = 500L,
    val keyframeZoomEnd: Float = 1f,
) {
    val sourceType: MediaSourceType
        get() = MediaSourceType.entries.firstOrNull { it.name == sourceTypeName } ?: MediaSourceType.SAMPLE_ASSET
    val maskShape: MaskShape
        get() = MaskShape.entries.firstOrNull { it.name == maskShapeName } ?: MaskShape.NONE
    val transitionIn: TransitionType
        get() = TransitionType.entries.firstOrNull { it.name == transitionInName } ?: TransitionType.NONE
    val effectiveDurationMs: Long
        get() = ((trimEndMs - trimStartMs).coerceAtLeast(300L) / speed.coerceIn(0.25f, 4f)).toLong()
}

@JsonClass(generateAdapter = true)
data class TimelineTrack(
    val id: String = UUID.randomUUID().toString(),
    val typeName: String,
    val label: String,
    val locked: Boolean = false,
    val visible: Boolean = true,
    val muted: Boolean = false,
    val clips: List<TimelineClip> = emptyList(),
) {
    val type: TrackType
        get() = TrackType.entries.firstOrNull { it.name == typeName } ?: TrackType.VIDEO
}

@JsonClass(generateAdapter = true)
data class AudioSettings(
    val masterVolume: Float = 1f,
    val musicVolume: Float = 0.72f,
    val voiceOverVolume: Float = 1f,
    val noiseReduction: Boolean = false,
    val eqLowDb: Float = 0f,
    val eqMidDb: Float = 0f,
    val eqHighDb: Float = 0f,
    val duckingEnabled: Boolean = true,
    val beatSyncEnabled: Boolean = false,
    val voiceRecordingPath: String = "",
)

@JsonClass(generateAdapter = true)
data class ExportSettings(
    val formatName: String = ExportFormat.MP4.name,
    val codecName: String = ExportCodec.H264.name,
    val resolutionName: String = ExportResolution.P1080.name,
    val fps: Int = 30,
    val bitrateMbps: Int = 14,
    val audioKbps: Int = 192,
    val burnSubtitles: Boolean = true,
    val hardwareAcceleration: Boolean = true,
) {
    val format: ExportFormat
        get() = ExportFormat.entries.firstOrNull { it.name == formatName } ?: ExportFormat.MP4
    val codec: ExportCodec
        get() = ExportCodec.entries.firstOrNull { it.name == codecName } ?: ExportCodec.H264
    val resolution: ExportResolution
        get() = ExportResolution.entries.firstOrNull { it.name == resolutionName } ?: ExportResolution.P1080
}

@JsonClass(generateAdapter = true)
data class VideoProject(
    val schemaVersion: Int = CURRENT_PROJECT_SCHEMA_VERSION,
    val id: String = UUID.randomUUID().toString(),
    val name: String = "Untitled Edit",
    val aspectPresetName: String = AspectRatioPreset.REELS_9_16.name,
    val canvasWidth: Int = 1080,
    val canvasHeight: Int = 1920,
    val fps: Int = 30,
    val assets: List<MediaAsset> = emptyList(),
    val tracks: List<TimelineTrack> = emptyList(),
    val textLayers: List<TextLayer> = emptyList(),
    val effects: List<TimelineEffect> = emptyList(),
    val colorGrade: ColorGradeState = ColorGradeState(),
    val audioSettings: AudioSettings = AudioSettings(),
    val exportSettings: ExportSettings = ExportSettings(),
    val createdAtMs: Long = System.currentTimeMillis(),
    val updatedAtMs: Long = System.currentTimeMillis(),
) {
    val aspectPreset: AspectRatioPreset
        get() = AspectRatioPreset.entries.firstOrNull { it.name == aspectPresetName } ?: AspectRatioPreset.REELS_9_16

    val totalDurationMs: Long
        get() {
            val clipEnd = tracks.flatMap { it.clips }.maxOfOrNull { it.startMs + it.effectiveDurationMs } ?: 0L
            val textEnd = textLayers.maxOfOrNull { it.startMs + it.durationMs } ?: 0L
            val effectEnd = effects.maxOfOrNull { it.startMs + it.durationMs } ?: 0L
            return maxOf(clipEnd, textEnd, effectEnd, 4000L)
        }

    val totalClipCount: Int
        get() = tracks.sumOf { it.clips.size }

    val primaryDrawable: String
        get() = tracks.firstOrNull { it.type == TrackType.VIDEO }
            ?.clips?.firstOrNull()?.fallbackDrawable ?: "img_sample_cinema"
}

object ProjectSerializer {
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val adapter = moshi.adapter(VideoProject::class.java)

    fun toJson(project: VideoProject): String = adapter.toJson(project)

    fun fromJson(json: String): VideoProject? = runCatching {
        val parsed = adapter.fromJson(json) ?: return null
        migrateIfNeeded(parsed)
    }.getOrNull()

    private fun migrateIfNeeded(project: VideoProject): VideoProject {
        return if (project.schemaVersion < CURRENT_PROJECT_SCHEMA_VERSION) {
            project.copy(schemaVersion = CURRENT_PROJECT_SCHEMA_VERSION)
        } else {
            project
        }
    }
}

fun formatTimecode(ms: Long, fps: Int = 30): String {
    val clamped = ms.coerceAtLeast(0L)
    val totalSeconds = clamped / 1000L
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    val frame = ((clamped % 1000L) * fps / 1000L).toInt()
    return String.format(java.util.Locale.US, "%02d:%02d.%02d", minutes, seconds, frame)
}
