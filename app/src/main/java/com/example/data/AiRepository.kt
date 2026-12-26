package com.example.data

import com.example.model.EffectPreset
import com.example.model.TextAnimation
import com.example.model.TextLayer
import com.example.model.TimelineEffect
import com.example.model.VideoProject
import kotlinx.coroutines.delay

/**
 * Single AI boundary interface.
 * Cloud Gemini calls in AI Studio Android apps require Firebase AI Logic.
 * Because Firebase setup was declined, [LocalSampleAiRepository] provides
 * clearly labeled sample preview responses without any hardcoded API keys.
 */
interface AiRepository {
    val isLiveCloudAiEnabled: Boolean
    val statusNotice: String

    suspend fun generateAutoSubtitles(project: VideoProject): AiResult<List<TextLayer>>
    suspend fun recommendEffects(project: VideoProject): AiResult<List<TimelineEffect>>
    suspend fun generateAutoEditPlan(project: VideoProject): AiResult<String>
    suspend fun suggestEnhancementSummary(project: VideoProject): AiResult<String>
}

data class AiResult<T>(
    val data: T,
    val isSamplePreview: Boolean,
    val notice: String,
)

class LocalSampleAiRepository : AiRepository {
    override val isLiveCloudAiEnabled: Boolean = false
    override val statusNotice: String =
        "Sample preview mode — enable Firebase AI Logic for live cloud Gemini AI."

    override suspend fun generateAutoSubtitles(project: VideoProject): AiResult<List<TextLayer>> {
        delay(650)
        val total = project.totalDurationMs.coerceAtLeast(4000L)
        val slot = (total / 3L).coerceAtLeast(1200L)
        val captions = listOf(
            TextLayer(
                text = "[Sample] Opening shot · ${project.aspectPreset.ratioLabel} frame",
                startMs = 200L,
                durationMs = (slot - 300L).coerceAtLeast(900L),
                fontSizeSp = 15f,
                posY = 0.86f,
                isSubtitle = true,
                animationName = TextAnimation.FADE_IN.name,
            ),
            TextLayer(
                text = "[Sample] Dynamic motion beat cut at ${project.fps} FPS",
                startMs = slot,
                durationMs = (slot - 250L).coerceAtLeast(900L),
                fontSizeSp = 15f,
                posY = 0.86f,
                isSubtitle = true,
                animationName = TextAnimation.SLIDE_UP.name,
            ),
            TextLayer(
                text = "[Sample] Graded in Video Engine AI Studio",
                startMs = slot * 2,
                durationMs = (total - slot * 2).coerceAtLeast(1000L),
                fontSizeSp = 15f,
                posY = 0.86f,
                isSubtitle = true,
                animationName = TextAnimation.FADE_IN.name,
            ),
        )
        return AiResult(
            data = captions,
            isSamplePreview = true,
            notice = statusNotice,
        )
    }

    override suspend fun recommendEffects(project: VideoProject): AiResult<List<TimelineEffect>> {
        delay(550)
        val half = (project.totalDurationMs / 2L).coerceAtLeast(1800L)
        val recs = listOf(
            TimelineEffect(
                presetName = EffectPreset.NEON_GLOW.name,
                intensity = 0.55f,
                startMs = 0L,
                durationMs = half,
            ),
            TimelineEffect(
                presetName = EffectPreset.CHROMATIC.name,
                intensity = 0.48f,
                startMs = (half - 400L).coerceAtLeast(0L),
                durationMs = 2400L,
            ),
            TimelineEffect(
                presetName = EffectPreset.FILM_GRAIN.name,
                intensity = 0.35f,
                startMs = 0L,
                durationMs = project.totalDurationMs,
            ),
        )
        return AiResult(
            data = recs,
            isSamplePreview = true,
            notice = statusNotice,
        )
    }

    override suspend fun generateAutoEditPlan(project: VideoProject): AiResult<String> {
        delay(500)
        val clipCount = project.totalClipCount
        val durationSec = project.totalDurationMs / 1000f
        val plan = buildString {
            appendLine("[SAMPLE PREVIEW — Requires Firebase AI Logic for live Gemini]")
            appendLine("Analyzed $clipCount clip(s) · %.1fs · ${project.aspectPreset.ratioLabel} @ ${project.fps} FPS".format(durationSec))
            appendLine("• Cut 1: Trim opening lead-in by 0.3s for instant hook")
            appendLine("• Transition: Apply RGB Shift or Zoom Cut between primary shots")
            appendLine("• Color: Lift shadows +0.10 and add Teal & Orange LUT for depth")
            appendLine("• Audio: Enable ducking so dialogue stays -6dB above music")
        }
        return AiResult(data = plan.trim(), isSamplePreview = true, notice = statusNotice)
    }

    override suspend fun suggestEnhancementSummary(project: VideoProject): AiResult<String> {
        delay(450)
        val summary = "[SAMPLE PREVIEW] Balanced exposure (+0.06), contrast (1.18), saturation (1.12) " +
            "for ${project.name}. Enable Firebase AI Logic for live Gemini frame analysis."
        return AiResult(data = summary, isSamplePreview = true, notice = statusNotice)
    }
}
