package com.example.data

import com.example.model.AspectRatioPreset
import com.example.model.ColorGradeState
import com.example.model.LutPreset
import com.example.model.MediaAsset
import com.example.model.MediaSourceType
import com.example.model.ProjectSerializer
import com.example.model.TextAnimation
import com.example.model.TextLayer
import com.example.model.TimelineClip
import com.example.model.TimelineEffect
import com.example.model.TimelineTrack
import com.example.model.TrackType
import com.example.model.TransitionType
import com.example.model.VideoProject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class ProjectRepository(
    private val projectDao: ProjectDao,
    private val exportJobDao: ExportJobDao,
) {
    val allProjects: Flow<List<VideoProject>> = projectDao.observeAllProjects().map { list ->
        list.mapNotNull { ProjectSerializer.fromJson(it.jsonPayload) }
    }

    val allExportJobs: Flow<List<ExportJobEntity>> = exportJobDao.observeAllJobs()

    suspend fun saveProject(project: VideoProject) {
        val stamped = project.copy(updatedAtMs = System.currentTimeMillis())
        val entity = ProjectEntity(
            id = stamped.id,
            name = stamped.name,
            jsonPayload = ProjectSerializer.toJson(stamped),
            aspectLabel = stamped.aspectPreset.ratioLabel,
            durationMs = stamped.totalDurationMs,
            clipCount = stamped.totalClipCount,
            thumbnailKey = stamped.primaryDrawable,
            schemaVersion = stamped.schemaVersion,
            createdAtMs = stamped.createdAtMs,
            updatedAtMs = stamped.updatedAtMs,
        )
        projectDao.upsertProject(entity)
    }

    suspend fun deleteProject(id: String) {
        projectDao.deleteProjectById(id)
    }

    suspend fun getProject(id: String): VideoProject? {
        return projectDao.getProjectById(id)?.let { ProjectSerializer.fromJson(it.jsonPayload) }
    }

    suspend fun recordExportJob(job: ExportJobEntity) {
        exportJobDao.insertJob(job)
    }

    suspend fun deleteExportJob(id: String) {
        exportJobDao.deleteJob(id)
    }

    suspend fun seedStarterProjectsIfEmpty() {
        if (projectDao.countProjects() > 0) return
        buildStarterProjects().forEach { saveProject(it) }
    }

    fun createNewProject(
        name: String,
        aspectPreset: AspectRatioPreset,
        fps: Int,
        includeStarterClips: Boolean = true,
    ): VideoProject {
        val sampleAssets = listOf(
            MediaAsset(
                id = "asset_cinema_${UUID.randomUUID().toString().take(6)}",
                title = "Coastal Highway Blue Hour",
                fallbackDrawable = "img_sample_cinema",
                mimeType = "image/jpeg",
                sourceTypeName = MediaSourceType.SAMPLE_ASSET.name,
                durationMs = 5000L,
                width = 1920,
                height = 1080,
                fps = fps,
            ),
            MediaAsset(
                id = "asset_cyber_${UUID.randomUUID().toString().take(6)}",
                title = "Neon Alley Rain",
                fallbackDrawable = "img_sample_cyber",
                mimeType = "image/jpeg",
                sourceTypeName = MediaSourceType.SAMPLE_ASSET.name,
                durationMs = 4500L,
                width = 1440,
                height = 1080,
                fps = fps,
            ),
            MediaAsset(
                id = "asset_portrait_${UUID.randomUUID().toString().take(6)}",
                title = "Creator Studio Rim",
                fallbackDrawable = "img_sample_portrait",
                mimeType = "image/jpeg",
                sourceTypeName = MediaSourceType.SAMPLE_ASSET.name,
                durationMs = 4000L,
                width = 1080,
                height = 1440,
                fps = fps,
            ),
        )

        val videoClips = if (includeStarterClips) {
            listOf(
                TimelineClip(
                    assetId = sampleAssets[0].id,
                    title = "Coastal Drive",
                    fallbackDrawable = "img_sample_cinema",
                    startMs = 0L,
                    durationMs = 5000L,
                    trimEndMs = 5000L,
                    transitionInName = TransitionType.FADE.name,
                    transitionDurationMs = 600L,
                ),
                TimelineClip(
                    assetId = sampleAssets[1].id,
                    title = "Neon Rain",
                    fallbackDrawable = "img_sample_cyber",
                    startMs = 5000L,
                    durationMs = 4500L,
                    trimEndMs = 4500L,
                    transitionInName = TransitionType.ZOOM.name,
                    transitionDurationMs = 500L,
                ),
            )
        } else emptyList()

        return VideoProject(
            name = name.ifBlank { "Untitled Edit" },
            aspectPresetName = aspectPreset.name,
            canvasWidth = aspectPreset.width,
            canvasHeight = aspectPreset.height,
            fps = fps,
            assets = if (includeStarterClips) sampleAssets else emptyList(),
            tracks = listOf(
                TimelineTrack(typeName = TrackType.VIDEO.name, label = "V1 Main", clips = videoClips),
                TimelineTrack(typeName = TrackType.OVERLAY.name, label = "V2 Overlay", clips = emptyList()),
                TimelineTrack(typeName = TrackType.AUDIO.name, label = "A1 Music", clips = emptyList()),
            ),
            textLayers = if (includeStarterClips) {
                listOf(
                    TextLayer(
                        text = name.ifBlank { "CINEMATIC CUT" }.uppercase(),
                        startMs = 300L,
                        durationMs = 2800L,
                        fontSizeSp = 24f,
                        animationName = TextAnimation.SLIDE_UP.name,
                        posY = 0.78f,
                    )
                )
            } else emptyList(),
        )
    }

    private fun buildStarterProjects(): List<VideoProject> {
        val now = System.currentTimeMillis()
        val p1 = createNewProject("Midnight Tokyo Reel", AspectRatioPreset.REELS_9_16, 60, true).copy(
            id = "starter_tokyo_reel",
            createdAtMs = now - 3600_000L,
            updatedAtMs = now - 120_000L,
            colorGrade = ColorGradeState(
                contrast = 1.24f,
                saturation = 1.32f,
                temperature = -0.16f,
                tint = 0.22f,
                lutPresetName = LutPreset.CYBERPUNK.name,
            ),
            effects = listOf(
                TimelineEffect(
                    presetName = "NEON_GLOW",
                    intensity = 0.55f,
                    startMs = 0L,
                    durationMs = 5000L,
                ),
                TimelineEffect(
                    presetName = "FILM_GRAIN",
                    intensity = 0.35f,
                    startMs = 2500L,
                    durationMs = 6000L,
                ),
            ),
            tracks = listOf(
                TimelineTrack(
                    typeName = TrackType.VIDEO.name,
                    label = "V1 Main",
                    clips = listOf(
                        TimelineClip(
                            assetId = "s_cyber",
                            title = "Neon Alley",
                            fallbackDrawable = "img_sample_cyber",
                            startMs = 0L,
                            durationMs = 4500L,
                            trimEndMs = 4500L,
                            transitionInName = TransitionType.GLITCH.name,
                            transitionDurationMs = 450L,
                        ),
                        TimelineClip(
                            assetId = "s_portrait",
                            title = "Rim Portrait",
                            fallbackDrawable = "img_sample_portrait",
                            startMs = 4500L,
                            durationMs = 4200L,
                            trimEndMs = 4200L,
                            transitionInName = TransitionType.RGB_SPLIT.name,
                            transitionDurationMs = 500L,
                        ),
                        TimelineClip(
                            assetId = "s_cinema",
                            title = "Blue Hour Coast",
                            fallbackDrawable = "img_sample_cinema",
                            startMs = 8700L,
                            durationMs = 5000L,
                            trimEndMs = 5000L,
                            transitionInName = TransitionType.DISSOLVE.name,
                            transitionDurationMs = 700L,
                        ),
                    ),
                ),
                TimelineTrack(
                    typeName = TrackType.OVERLAY.name,
                    label = "V2 Overlay",
                    clips = emptyList(),
                ),
                TimelineTrack(
                    typeName = TrackType.AUDIO.name,
                    label = "A1 Synthwave",
                    clips = listOf(
                        TimelineClip(
                            assetId = "s_audio_1",
                            title = "Night Drive 118 BPM",
                            sourceTypeName = MediaSourceType.AUDIO.name,
                            startMs = 0L,
                            durationMs = 13700L,
                            trimEndMs = 13700L,
                            volume = 0.85f,
                            fadeInMs = 800L,
                            fadeOutMs = 1200L,
                        )
                    ),
                ),
            ),
            textLayers = listOf(
                TextLayer(
                    text = "MIDNIGHT TOKYO",
                    startMs = 200L,
                    durationMs = 3600L,
                    fontSizeSp = 28f,
                    colorHex = 0xFFFFFFFF,
                    outlineHex = 0xFF8B5CF6,
                    posY = 0.78f,
                    animationName = TextAnimation.NEON_PULSE.name,
                ),
                TextLayer(
                    text = "Shot on 35mm · Graded in Video Engine AI",
                    startMs = 4800L,
                    durationMs = 3800L,
                    fontSizeSp = 15f,
                    posY = 0.86f,
                    isSubtitle = true,
                    animationName = TextAnimation.FADE_IN.name,
                ),
            ),
        )

        val p2 = createNewProject("Pacific Coast 4K", AspectRatioPreset.YOUTUBE_16_9, 30, true).copy(
            id = "starter_pacific_coast",
            createdAtMs = now - 86_400_000L,
            updatedAtMs = now - 14_400_000L,
            colorGrade = ColorGradeState(
                contrast = 1.18f,
                saturation = 1.18f,
                temperature = 0.14f,
                lutPresetName = LutPreset.TEAL_ORANGE.name,
            ),
            effects = listOf(
                TimelineEffect(
                    presetName = "LIGHT_LEAKS",
                    intensity = 0.42f,
                    startMs = 0L,
                    durationMs = 4000L,
                )
            ),
        )

        return listOf(p1, p2)
    }
}
