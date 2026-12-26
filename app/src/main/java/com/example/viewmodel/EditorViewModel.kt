package com.example.viewmodel

import android.app.Application
import android.net.Uri
import androidx.annotation.OptIn
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.util.UnstableApi
import com.example.data.AiRepository
import com.example.data.AppDatabase
import com.example.data.ExportJobEntity
import com.example.data.LocalSampleAiRepository
import com.example.data.ProjectRepository
import com.example.data.SettingsRepository
import com.example.data.StudioPreferences
import com.example.engine.AudioRecorderEngine
import com.example.engine.CodecCapability
import com.example.engine.ExportOutcome
import com.example.engine.MediaMetadataEngine
import com.example.engine.VideoExportEngine
import com.example.model.AspectRatioPreset
import com.example.model.AudioSettings
import com.example.model.ColorGradeState
import com.example.model.EffectPreset
import com.example.model.ExportCodec
import com.example.model.ExportFormat
import com.example.model.ExportResolution
import com.example.model.ExportSettings
import com.example.model.LutPreset
import com.example.model.MaskShape
import com.example.model.MediaAsset
import com.example.model.MediaSourceType
import com.example.model.TextAnimation
import com.example.model.TextLayer
import com.example.model.TimelineClip
import com.example.model.TimelineEffect
import com.example.model.TimelineTrack
import com.example.model.TrackType
import com.example.model.TransitionType
import com.example.model.VideoProject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID

sealed interface AppScreen {
    data object Splash : AppScreen
    data object Onboarding : AppScreen
    data object Home : AppScreen
    data object NewProject : AppScreen
    data object MediaImport : AppScreen
    data object Editor : AppScreen
    data object EffectsStudio : AppScreen
    data object TransitionsLibrary : AppScreen
    data object AudioStudio : AppScreen
    data object TextStudio : AppScreen
    data object ColorGrading : AppScreen
    data object ExportStudio : AppScreen
    data object Projects : AppScreen
    data object Settings : AppScreen
    data object AccountCloud : AppScreen
    data object Billing : AppScreen
}

data class ExportUiState(
    val isExporting: Boolean = false,
    val progress: Float = 0f,
    val statusMessage: String = "Ready to render",
    val lastOutputPath: String = "",
    val lastError: String = "",
    val lastWasJsonPackage: Boolean = false,
)

@OptIn(UnstableApi::class)
class EditorViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val projectRepo = ProjectRepository(db.projectDao(), db.exportJobDao())
    private val settingsRepo = SettingsRepository(application)
    private val exportEngine = VideoExportEngine(application)
    private val recorderEngine = AudioRecorderEngine(application)
    val aiRepository: AiRepository = LocalSampleAiRepository()

    val projects: StateFlow<List<VideoProject>> = projectRepo.allProjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val exportJobs: StateFlow<List<ExportJobEntity>> = projectRepo.allExportJobs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val preferences: StateFlow<StudioPreferences> = settingsRepo.preferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StudioPreferences())

    private val _backStack = MutableStateFlow<List<AppScreen>>(listOf(AppScreen.Splash))
    private val _currentScreen = MutableStateFlow<AppScreen>(AppScreen.Splash)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _activeProject = MutableStateFlow(
        projectRepo.createNewProject("Midnight Tokyo Reel", AspectRatioPreset.REELS_9_16, 60, true)
    )
    val activeProject: StateFlow<VideoProject> = _activeProject.asStateFlow()

    private val _selectedClipId = MutableStateFlow<String?>(null)
    val selectedClipId: StateFlow<String?> = _selectedClipId.asStateFlow()

    private val _playheadMs = MutableStateFlow(0L)
    val playheadMs: StateFlow<Long> = _playheadMs.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _timelineZoom = MutableStateFlow(1f)
    val timelineZoom: StateFlow<Float> = _timelineZoom.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _aiOutputText = MutableStateFlow<String?>(null)
    val aiOutputText: StateFlow<String?> = _aiOutputText.asStateFlow()

    private val _isAiBusy = MutableStateFlow(false)
    val isAiBusy: StateFlow<Boolean> = _isAiBusy.asStateFlow()

    private val _exportState = MutableStateFlow(ExportUiState())
    val exportState: StateFlow<ExportUiState> = _exportState.asStateFlow()

    private val _supportedCodecs = MutableStateFlow<List<CodecCapability>>(emptyList())
    val supportedCodecs: StateFlow<List<CodecCapability>> = _supportedCodecs.asStateFlow()

    private val _isRecordingVoice = MutableStateFlow(false)
    val isRecordingVoice: StateFlow<Boolean> = _isRecordingVoice.asStateFlow()

    private val _voiceAmplitude = MutableStateFlow(0f)
    val voiceAmplitude: StateFlow<Float> = _voiceAmplitude.asStateFlow()

    private val _canUndo = MutableStateFlow(false)
    val canUndo: StateFlow<Boolean> = _canUndo.asStateFlow()

    private val _canRedo = MutableStateFlow(false)
    val canRedo: StateFlow<Boolean> = _canRedo.asStateFlow()

    private val undoStack = ArrayDeque<VideoProject>()
    private val redoStack = ArrayDeque<VideoProject>()

    private var playbackJob: Job? = null
    private var autosaveJob: Job? = null
    private var meterJob: Job? = null
    private var hasLoadedInitialProject: Boolean = false

    init {
        viewModelScope.launch {
            _backStack.collect { stack -> _currentScreen.value = stack.lastOrNull() ?: AppScreen.Home }
        }
        viewModelScope.launch {
            projectRepo.seedStarterProjectsIfEmpty()
            _supportedCodecs.value = exportEngine.detectSupportedCodecs()
            projectRepo.allProjects.collect { list ->
                if (!hasLoadedInitialProject && list.isNotEmpty()) {
                    hasLoadedInitialProject = true
                    _activeProject.value = list.first()
                    _selectedClipId.value = list.first().tracks
                        .firstOrNull { it.type == TrackType.VIDEO }?.clips?.firstOrNull()?.id
                }
            }
        }
    }

    // Navigation
    fun finishSplash() {
        val target = if (preferences.value.onboardingComplete) AppScreen.Home else AppScreen.Onboarding
        _backStack.value = listOf(target)
    }

    fun completeOnboarding() {
        viewModelScope.launch { settingsRepo.setOnboardingComplete(true) }
        _backStack.value = listOf(AppScreen.Home)
    }

    fun navigateTo(screen: AppScreen) {
        if (_backStack.value.lastOrNull() == screen) return
        _backStack.value = _backStack.value + screen
    }

    fun navigateBack(): Boolean {
        val stack = _backStack.value
        if (stack.size <= 1) return false
        _backStack.value = stack.dropLast(1)
        return true
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    // Project lifecycle
    fun openProject(project: VideoProject) {
        pause()
        undoStack.clear()
        redoStack.clear()
        syncUndoRedoFlags()
        _activeProject.value = project
        _playheadMs.value = 0L
        _selectedClipId.value = project.tracks.firstOrNull { it.type == TrackType.VIDEO }?.clips?.firstOrNull()?.id
        navigateTo(AppScreen.Editor)
    }

    fun createProject(name: String, aspect: AspectRatioPreset, fps: Int, withSamples: Boolean) {
        val project = projectRepo.createNewProject(name, aspect, fps, withSamples)
        viewModelScope.launch { projectRepo.saveProject(project) }
        openProject(project)
        showToast("Created \"${project.name}\"")
    }

    fun duplicateProject(project: VideoProject) {
        val copy = project.copy(
            id = UUID.randomUUID().toString(),
            name = "${project.name} Copy",
            createdAtMs = System.currentTimeMillis(),
            updatedAtMs = System.currentTimeMillis(),
        )
        viewModelScope.launch { projectRepo.saveProject(copy) }
        showToast("Duplicated \"${project.name}\"")
    }

    fun deleteProject(id: String) {
        viewModelScope.launch { projectRepo.deleteProject(id) }
        showToast("Project deleted")
    }

    fun renameActiveProject(newName: String) {
        val clean = newName.trim().ifBlank { return }
        mutateProject { it.copy(name = clean) }
    }

    fun exportJsonBundle() {
        val res = exportEngine.exportProjectJsonBundle(_activeProject.value)
        res.onSuccess { file ->
            showToast("Saved JSON: ${file.name}")
        }.onFailure {
            showToast("JSON export failed: ${it.localizedMessage}")
        }
    }

    // Undo / Redo & Mutation helper
    private fun mutateProject(recordUndo: Boolean = true, transform: (VideoProject) -> VideoProject) {
        val current = _activeProject.value
        val updated = transform(current).copy(updatedAtMs = System.currentTimeMillis())
        if (updated == current) return
        if (recordUndo) {
            undoStack.addLast(current)
            if (undoStack.size > 40) undoStack.removeFirst()
            redoStack.clear()
            syncUndoRedoFlags()
        }
        _activeProject.value = updated
        scheduleAutosave(updated)
    }

    private fun scheduleAutosave(project: VideoProject) {
        if (!preferences.value.autosaveEnabled) return
        autosaveJob?.cancel()
        autosaveJob = viewModelScope.launch {
            delay(500L)
            projectRepo.saveProject(project)
        }
    }

    fun saveNow() {
        viewModelScope.launch {
            projectRepo.saveProject(_activeProject.value)
            showToast("Saved locally to Room DB")
        }
    }

    fun undo() {
        if (undoStack.isEmpty()) return
        val prev = undoStack.removeLast()
        redoStack.addLast(_activeProject.value)
        _activeProject.value = prev
        syncUndoRedoFlags()
        scheduleAutosave(prev)
    }

    fun redo() {
        if (redoStack.isEmpty()) return
        val next = redoStack.removeLast()
        undoStack.addLast(_activeProject.value)
        _activeProject.value = next
        syncUndoRedoFlags()
        scheduleAutosave(next)
    }

    private fun syncUndoRedoFlags() {
        _canUndo.value = undoStack.isNotEmpty()
        _canRedo.value = redoStack.isNotEmpty()
    }

    // Playback controls
    fun togglePlayback() {
        if (_isPlaying.value) pause() else play()
    }

    fun play() {
        if (_isPlaying.value) return
        _isPlaying.value = true
        playbackJob = viewModelScope.launch {
            val stepMs = 33L
            while (_isPlaying.value) {
                delay(stepMs)
                val total = _activeProject.value.totalDurationMs.coerceAtLeast(1000L)
                val next = _playheadMs.value + stepMs
                _playheadMs.value = if (next >= total) 0L else next
            }
        }
    }

    fun pause() {
        _isPlaying.value = false
        playbackJob?.cancel()
        playbackJob = null
    }

    fun seekTo(ms: Long) {
        val total = _activeProject.value.totalDurationMs.coerceAtLeast(1000L)
        _playheadMs.value = ms.coerceIn(0L, total)
    }

    fun stepFrames(deltaFrames: Int) {
        pause()
        val fps = _activeProject.value.fps.coerceIn(24, 60)
        val deltaMs = (deltaFrames * 1000L) / fps
        seekTo(_playheadMs.value + deltaMs)
    }

    fun setTimelineZoom(zoom: Float) {
        _timelineZoom.value = zoom.coerceIn(0.6f, 3.0f)
    }

    fun selectClip(clipId: String?) {
        _selectedClipId.value = clipId
    }

    // Media import via Android Photo Picker
    fun importMediaUri(uri: Uri, forcedType: MediaSourceType? = null) {
        viewModelScope.launch {
            val asset = MediaMetadataEngine.extractAsset(getApplication(), uri, forcedType)
            addAssetToTimeline(asset)
            showToast("Imported ${asset.title} (${asset.width}x${asset.height})")
        }
    }

    fun addSampleAsset(drawableKey: String, title: String, sourceType: MediaSourceType = MediaSourceType.SAMPLE_ASSET) {
        val asset = MediaAsset(
            title = title,
            fallbackDrawable = drawableKey,
            mimeType = if (sourceType == MediaSourceType.AUDIO) "audio/mpeg" else "image/jpeg",
            sourceTypeName = sourceType.name,
            durationMs = if (sourceType == MediaSourceType.AUDIO) 10000L else 4500L,
            width = if (drawableKey == "img_sample_portrait") 1080 else 1920,
            height = if (drawableKey == "img_sample_portrait") 1440 else 1080,
            fps = _activeProject.value.fps,
        )
        addAssetToTimeline(asset)
        showToast("Added \"$title\" to timeline")
    }

    fun addOverlaySample(drawableKey: String, title: String) {
        val asset = MediaAsset(
            title = title,
            fallbackDrawable = drawableKey,
            mimeType = "image/jpeg",
            sourceTypeName = MediaSourceType.SAMPLE_ASSET.name,
            durationMs = 4000L,
            width = 1080,
            height = 1080,
            fps = _activeProject.value.fps,
        )
        addAssetToTimeline(asset, forcedTrackType = TrackType.OVERLAY)
        showToast("Added PiP overlay \"$title\"")
    }

    fun addAudioBeatClip(title: String, bpm: Int, durationMs: Long = 12000L) {
        val asset = MediaAsset(
            title = "$title · $bpm BPM",
            fallbackDrawable = "img_studio_hero",
            mimeType = "audio/mpeg",
            sourceTypeName = MediaSourceType.AUDIO.name,
            durationMs = durationMs,
            width = 0,
            height = 0,
            fps = _activeProject.value.fps,
        )
        addAssetToTimeline(asset, forcedTrackType = TrackType.AUDIO)
        showToast("Added beat \"$title\" to A1")
    }

    private fun addAssetToTimeline(asset: MediaAsset, forcedTrackType: TrackType? = null) {
        var added = false
        val targetType = forcedTrackType ?: when (asset.sourceType) {
            MediaSourceType.AUDIO -> TrackType.AUDIO
            else -> TrackType.VIDEO
        }
        mutateProject { project ->
            val hasUnlocked = project.tracks.any { it.type == targetType && !it.locked }
            val workingTracks = if (hasUnlocked) {
                project.tracks
            } else {
                val prefix = when (targetType) {
                    TrackType.VIDEO -> "V"
                    TrackType.OVERLAY -> "OV"
                    TrackType.AUDIO -> "A"
                    TrackType.TEXT -> "T"
                    TrackType.EFFECT -> "FX"
                }
                project.tracks + TimelineTrack(
                    typeName = targetType.name,
                    label = "$prefix${project.tracks.count { it.type == targetType } + 1} ${targetType.label}",
                )
            }
            val updatedTracks = workingTracks.map { track ->
                if (!added && track.type == targetType && !track.locked) {
                    val appendStart = track.clips.maxOfOrNull { it.startMs + it.effectiveDurationMs } ?: 0L
                    val newClip = TimelineClip(
                        assetId = asset.id,
                        title = asset.title,
                        uriString = asset.uriString,
                        fallbackDrawable = asset.fallbackDrawable,
                        sourceTypeName = asset.sourceTypeName,
                        startMs = if (targetType == TrackType.OVERLAY) _playheadMs.value else appendStart,
                        durationMs = asset.durationMs,
                        trimStartMs = 0L,
                        trimEndMs = asset.durationMs,
                        scale = if (targetType == TrackType.OVERLAY) 0.42f else 1f,
                    )
                    _selectedClipId.value = newClip.id
                    added = true
                    track.copy(clips = (track.clips + newClip).sortedBy { it.startMs })
                } else track
            }
            project.copy(assets = project.assets + asset, tracks = updatedTracks)
        }
    }

    // Track controls
    fun toggleTrackLock(trackId: String) {
        mutateProject { p ->
            p.copy(tracks = p.tracks.map { if (it.id == trackId) it.copy(locked = !it.locked) else it })
        }
    }

    fun toggleTrackMute(trackId: String) {
        mutateProject { p ->
            p.copy(tracks = p.tracks.map { if (it.id == trackId) it.copy(muted = !it.muted) else it })
        }
    }

    fun toggleTrackVisibility(trackId: String) {
        mutateProject { p ->
            p.copy(tracks = p.tracks.map { if (it.id == trackId) it.copy(visible = !it.visible) else it })
        }
    }

    fun addTrack(type: TrackType) {
        mutateProject { p ->
            val count = p.tracks.count { it.type == type } + 1
            val prefix = when (type) {
                TrackType.VIDEO -> "V"
                TrackType.OVERLAY -> "OV"
                TrackType.AUDIO -> "A"
                TrackType.TEXT -> "T"
                TrackType.EFFECT -> "FX"
            }
            p.copy(tracks = p.tracks + TimelineTrack(typeName = type.name, label = "$prefix$count ${type.label}"))
        }
        showToast("Added ${type.label} track")
    }

    // Clip editing operations
    fun findSelectedClip(): TimelineClip? {
        val id = _selectedClipId.value
        val all = _activeProject.value.tracks.flatMap { it.clips }
        return all.firstOrNull { it.id == id } ?: all.firstOrNull()
    }

    private fun updateSelectedClip(block: (TimelineClip) -> TimelineClip) {
        val target = findSelectedClip() ?: return
        mutateProject { p ->
            p.copy(tracks = p.tracks.map { track ->
                if (track.locked) track else track.copy(
                    clips = track.clips.map { clip -> if (clip.id == target.id) block(clip) else clip }
                )
            })
        }
    }

    fun splitAtPlayhead() {
        val playhead = _playheadMs.value
        var didSplit = false
        mutateProject { p ->
            p.copy(tracks = p.tracks.map { track ->
                if (track.locked) return@map track
                val newClips = mutableListOf<TimelineClip>()
                for (clip in track.clips.sortedBy { it.startMs }) {
                    val clipEnd = clip.startMs + clip.effectiveDurationMs
                    if (playhead > clip.startMs + 350L && playhead < clipEnd - 350L) {
                        val splitOffsetSource = ((playhead - clip.startMs) * clip.speed).toLong()
                        val left = clip.copy(
                            trimEndMs = clip.trimStartMs + splitOffsetSource,
                        )
                        val right = clip.copy(
                            id = UUID.randomUUID().toString(),
                            title = "${clip.title} B",
                            startMs = playhead,
                            trimStartMs = clip.trimStartMs + splitOffsetSource,
                        )
                        newClips.add(left)
                        newClips.add(right)
                        _selectedClipId.value = right.id
                        didSplit = true
                    } else {
                        newClips.add(clip)
                    }
                }
                track.copy(clips = newClips.sortedBy { it.startMs })
            })
        }
        showToast(if (didSplit) "Split clip at playhead" else "Move playhead inside a clip to split")
    }

    fun moveSelectedClip(moveLeft: Boolean) {
        val target = findSelectedClip() ?: return
        var moved = false
        mutateProject { p ->
            p.copy(tracks = p.tracks.map { track ->
                if (track.locked) return@map track
                val sorted = track.clips.sortedBy { it.startMs }.toMutableList()
                val idx = sorted.indexOfFirst { it.id == target.id }
                if (idx == -1) return@map track
                val swapIdx = if (moveLeft) idx - 1 else idx + 1
                if (swapIdx !in sorted.indices) return@map track
                val tmp = sorted[idx]
                sorted[idx] = sorted[swapIdx]
                sorted[swapIdx] = tmp
                var cursor = 0L
                val repacked = sorted.map { c ->
                    val updated = c.copy(startMs = cursor)
                    cursor += updated.effectiveDurationMs
                    updated
                }
                moved = true
                track.copy(clips = repacked)
            })
        }
        showToast(if (moved) (if (moveLeft) "Moved clip earlier" else "Moved clip later") else "Clip is already at track edge")
    }

    fun mergeSelectedWithNext() {
        val target = findSelectedClip() ?: return
        var merged = false
        mutateProject { p ->
            p.copy(tracks = p.tracks.map { track ->
                if (track.locked) return@map track
                val sorted = track.clips.sortedBy { it.startMs }.toMutableList()
                val idx = sorted.indexOfFirst { it.id == target.id }
                if (idx == -1 || idx >= sorted.lastIndex) return@map track
                val a = sorted[idx]
                val b = sorted[idx + 1]
                val combinedDur = a.effectiveDurationMs + b.effectiveDurationMs
                val joined = a.copy(
                    title = "${a.title.take(10)}+",
                    durationMs = maxOf(a.durationMs + b.durationMs, combinedDur),
                    trimEndMs = a.trimStartMs + (combinedDur * a.speed).toLong(),
                )
                sorted[idx] = joined
                sorted.removeAt(idx + 1)
                var cursor = 0L
                val repacked = sorted.map { c ->
                    val u = c.copy(startMs = cursor)
                    cursor += u.effectiveDurationMs
                    u
                }
                _selectedClipId.value = joined.id
                merged = true
                track.copy(clips = repacked)
            })
        }
        showToast(if (merged) "Merged with next clip" else "Select a clip that has another clip after it")
    }

    fun duplicateSelectedClip() {
        val target = findSelectedClip() ?: return
        mutateProject { p ->
            p.copy(tracks = p.tracks.map { track ->
                if (track.locked || track.clips.none { it.id == target.id }) track
                else {
                    val sorted = track.clips.sortedBy { it.startMs }.toMutableList()
                    val idx = sorted.indexOfFirst { it.id == target.id }
                    val copy = target.copy(
                        id = UUID.randomUUID().toString(),
                        title = "${target.title} Copy",
                    )
                    sorted.add((idx + 1).coerceAtMost(sorted.size), copy)
                    var cursor = 0L
                    val repacked = sorted.map { c ->
                        val u = c.copy(startMs = cursor)
                        cursor += u.effectiveDurationMs
                        u
                    }
                    _selectedClipId.value = copy.id
                    track.copy(clips = repacked)
                }
            })
        }
        showToast("Clip duplicated")
    }

    fun deleteSelectedClip(ripple: Boolean = false) {
        val target = findSelectedClip() ?: return
        var nextSelected: String? = null
        mutateProject { p ->
            p.copy(tracks = p.tracks.map { track ->
                if (track.locked || track.clips.none { it.id == target.id }) track
                else {
                    val remainingRaw = track.clips.sortedBy { it.startMs }.filterNot { it.id == target.id }
                    val remaining = if (ripple) {
                        var cursor = 0L
                        remainingRaw.map { c ->
                            val u = c.copy(startMs = cursor)
                            cursor += u.effectiveDurationMs
                            u
                        }
                    } else remainingRaw
                    nextSelected = remaining.firstOrNull()?.id
                    track.copy(clips = remaining)
                }
            })
        }
        _selectedClipId.value = nextSelected
        showToast(if (ripple) "Ripple deleted clip" else "Clip deleted")
    }

    fun removeClipById(clipId: String) {
        mutateProject { p ->
            p.copy(tracks = p.tracks.map { t ->
                if (t.locked) t else t.copy(clips = t.clips.filterNot { it.id == clipId })
            })
        }
        if (_selectedClipId.value == clipId) _selectedClipId.value = null
        showToast("Removed clip")
    }

    fun updateClipVolumeById(clipId: String, volume: Float) {
        mutateProject(recordUndo = false) { p ->
            p.copy(tracks = p.tracks.map { t ->
                t.copy(clips = t.clips.map { if (it.id == clipId) it.copy(volume = volume.coerceIn(0f, 1.5f)) else it })
            })
        }
    }

    fun trimSelectedClip(deltaStartMs: Long, deltaEndMs: Long) {
        updateSelectedClip { c ->
            val maxEnd = maxOf(c.durationMs, c.trimEndMs)
            val newStart = (c.trimStartMs + deltaStartMs).coerceIn(0L, (c.trimEndMs - 400L).coerceAtLeast(0L))
            val newEnd = (c.trimEndMs + deltaEndMs).coerceIn(newStart + 400L, maxEnd)
            c.copy(trimStartMs = newStart, trimEndMs = newEnd)
        }
    }

    fun setClipSpeed(speed: Float) = updateSelectedClip { it.copy(speed = speed.coerceIn(0.25f, 4f)) }
    fun setClipVolume(volume: Float) = updateSelectedClip { it.copy(volume = volume.coerceIn(0f, 1.5f)) }
    fun setClipFades(fadeInMs: Long, fadeOutMs: Long) = updateSelectedClip {
        it.copy(fadeInMs = fadeInMs.coerceIn(0L, 3000L), fadeOutMs = fadeOutMs.coerceIn(0L, 3000L))
    }
    fun setClipKeyframeZoom(zoomEnd: Float) = updateSelectedClip { it.copy(keyframeZoomEnd = zoomEnd.coerceIn(1f, 1.6f)) }
    fun toggleClipReverse() = updateSelectedClip { it.copy(reversed = !it.reversed) }
    fun rotateClip90() = updateSelectedClip { it.copy(rotationDeg = (it.rotationDeg + 90f) % 360f) }
    fun toggleFlipH() = updateSelectedClip { it.copy(flipH = !it.flipH) }
    fun toggleFlipV() = updateSelectedClip { it.copy(flipV = !it.flipV) }
    fun setClipOpacity(opacity: Float) = updateSelectedClip { it.copy(opacity = opacity.coerceIn(0.1f, 1f)) }
    fun setClipScale(scale: Float) = updateSelectedClip { it.copy(scale = scale.coerceIn(0.4f, 2.5f)) }
    fun setClipMask(mask: MaskShape) = updateSelectedClip { it.copy(maskShapeName = mask.name) }
    fun toggleChromaKey() = updateSelectedClip { it.copy(chromaKeyEnabled = !it.chromaKeyEnabled) }

    fun setClipTransition(type: TransitionType, durationMs: Long = 500L) {
        updateSelectedClip { it.copy(transitionInName = type.name, transitionDurationMs = durationMs.coerceIn(150L, 2000L)) }
        showToast("Applied ${type.label} transition")
    }

    fun freezeFrameAtPlayhead() {
        val target = findSelectedClip() ?: return
        val freeze = target.copy(
            id = UUID.randomUUID().toString(),
            title = "Freeze Frame",
            startMs = _playheadMs.value,
            durationMs = 2000L,
            trimStartMs = 0L,
            trimEndMs = 2000L,
            speed = 1f,
            sourceTypeName = MediaSourceType.SAMPLE_ASSET.name,
        )
        mutateProject { p ->
            p.copy(tracks = p.tracks.map { t ->
                if (t.type == TrackType.VIDEO && !t.locked) {
                    t.copy(clips = (t.clips + freeze).sortedBy { it.startMs })
                } else t
            })
        }
        _selectedClipId.value = freeze.id
        showToast("Inserted 2.0s freeze frame")
    }

    fun setAspectPreset(preset: AspectRatioPreset) {
        mutateProject {
            it.copy(
                aspectPresetName = preset.name,
                canvasWidth = preset.width,
                canvasHeight = preset.height,
            )
        }
    }

    // Effects
    fun addOrUpdateEffect(preset: EffectPreset, intensity: Float = 0.65f) {
        mutateProject { p ->
            val existing = p.effects.firstOrNull { it.preset == preset }
            val updated = if (existing != null) {
                p.effects.map { if (it.id == existing.id) it.copy(intensity = intensity, enabled = true) else it }
            } else {
                p.effects + TimelineEffect(
                    presetName = preset.name,
                    intensity = intensity,
                    startMs = _playheadMs.value.coerceAtMost(p.totalDurationMs - 1000L).coerceAtLeast(0L),
                    durationMs = 4500L,
                )
            }
            p.copy(effects = updated)
        }
        showToast("${preset.label} applied")
    }

    fun updateEffectIntensity(effectId: String, intensity: Float) {
        mutateProject(recordUndo = false) { p ->
            p.copy(effects = p.effects.map { if (it.id == effectId) it.copy(intensity = intensity.coerceIn(0f, 1f)) else it })
        }
    }

    fun toggleEffectEnabled(effectId: String) {
        mutateProject { p ->
            p.copy(effects = p.effects.map { if (it.id == effectId) it.copy(enabled = !it.enabled) else it })
        }
    }

    fun removeEffect(effectId: String) {
        mutateProject { p -> p.copy(effects = p.effects.filterNot { it.id == effectId }) }
    }

    // Color grading
    fun updateColorGrade(block: (ColorGradeState) -> ColorGradeState) {
        mutateProject(recordUndo = false) { p -> p.copy(colorGrade = block(p.colorGrade)) }
    }

    fun applyLut(lut: LutPreset) {
        mutateProject { p ->
            p.copy(
                colorGrade = p.colorGrade.copy(
                    exposure = lut.exposure,
                    contrast = lut.contrast,
                    saturation = lut.saturation,
                    temperature = lut.temperature,
                    tint = lut.tint,
                    highlights = lut.highlights,
                    shadows = lut.shadows,
                    lutPresetName = lut.name,
                )
            )
        }
        showToast("Applied ${lut.label} LUT")
    }

    fun resetColorGrade() {
        mutateProject { it.copy(colorGrade = ColorGradeState()) }
        showToast("Color grading reset")
    }

    // Text & Subtitles
    fun addTextLayer(text: String, isSubtitle: Boolean = false, anim: TextAnimation = TextAnimation.FADE_IN) {
        val clean = text.trim().ifBlank { "New Title" }
        mutateProject { p ->
            val layer = TextLayer(
                text = clean,
                startMs = _playheadMs.value,
                durationMs = 3000L,
                fontSizeSp = if (isSubtitle) 16f else 26f,
                posY = if (isSubtitle) 0.86f else 0.72f,
                animationName = anim.name,
                isSubtitle = isSubtitle,
            )
            p.copy(textLayers = p.textLayers + layer)
        }
        showToast("Added text layer")
    }

    fun updateTextLayer(layerId: String, block: (TextLayer) -> TextLayer) {
        mutateProject(recordUndo = false) { p ->
            p.copy(textLayers = p.textLayers.map { if (it.id == layerId) block(it) else it })
        }
    }

    fun removeTextLayer(layerId: String) {
        mutateProject { p -> p.copy(textLayers = p.textLayers.filterNot { it.id == layerId }) }
    }

    // Audio & Voice-over recording
    fun updateAudioSettings(block: (AudioSettings) -> AudioSettings) {
        mutateProject(recordUndo = false) { p -> p.copy(audioSettings = block(p.audioSettings)) }
    }

    fun startVoiceOverRecording() {
        recorderEngine.startRecording().onSuccess {
            _isRecordingVoice.value = true
            meterJob?.cancel()
            meterJob = viewModelScope.launch {
                while (_isRecordingVoice.value) {
                    _voiceAmplitude.value = recorderEngine.getMaxAmplitudeNormalized()
                    delay(80L)
                }
            }
            showToast("Recording voice-over...")
        }.onFailure {
            showToast("Mic error: ${it.localizedMessage}")
        }
    }

    fun stopVoiceOverRecording() {
        meterJob?.cancel()
        _isRecordingVoice.value = false
        _voiceAmplitude.value = 0f
        val file: File? = recorderEngine.stopRecording()
        if (file != null && file.exists()) {
            mutateProject { p ->
                val clip = TimelineClip(
                    assetId = "vo_${System.currentTimeMillis()}",
                    title = "Voice-Over",
                    uriString = Uri.fromFile(file).toString(),
                    sourceTypeName = MediaSourceType.AUDIO.name,
                    startMs = _playheadMs.value,
                    durationMs = 5000L,
                    trimEndMs = 5000L,
                )
                val audioTrackExists = p.tracks.any { it.type == TrackType.AUDIO }
                val tracks = if (audioTrackExists) {
                    p.tracks.map { if (it.type == TrackType.AUDIO) it.copy(clips = it.clips + clip) else it }
                } else {
                    p.tracks + TimelineTrack(typeName = TrackType.AUDIO.name, label = "A1 Voice", clips = listOf(clip))
                }
                p.copy(
                    tracks = tracks,
                    audioSettings = p.audioSettings.copy(voiceRecordingPath = file.absolutePath),
                )
            }
            showToast("Voice-over saved to Audio track")
        }
    }

    // AI Studio actions (clearly labeled sample preview until Firebase is enabled)
    fun runAiAutoSubtitles() {
        viewModelScope.launch {
            _isAiBusy.value = true
            val result = aiRepository.generateAutoSubtitles(_activeProject.value)
            mutateProject { p -> p.copy(textLayers = p.textLayers + result.data) }
            _aiOutputText.value = "Generated ${result.data.size} sample captions.\n${result.notice}"
            _isAiBusy.value = false
        }
    }

    fun runAiEffectRecommendations() {
        viewModelScope.launch {
            _isAiBusy.value = true
            val result = aiRepository.recommendEffects(_activeProject.value)
            mutateProject { p -> p.copy(effects = p.effects + result.data) }
            _aiOutputText.value = "Applied ${result.data.size} sample FX recommendations.\n${result.notice}"
            _isAiBusy.value = false
        }
    }

    fun runAiAutoEditPlan() {
        viewModelScope.launch {
            _isAiBusy.value = true
            val result = aiRepository.generateAutoEditPlan(_activeProject.value)
            _aiOutputText.value = result.data
            _isAiBusy.value = false
        }
    }

    fun clearAiOutput() {
        _aiOutputText.value = null
    }

    // Export Studio
    fun updateExportSettings(block: (ExportSettings) -> ExportSettings) {
        mutateProject(recordUndo = false) { p -> p.copy(exportSettings = block(p.exportSettings)) }
    }

    fun setExportResolution(res: ExportResolution) = updateExportSettings { it.copy(resolutionName = res.name) }
    fun setExportFormat(fmt: ExportFormat) = updateExportSettings { it.copy(formatName = fmt.name) }
    fun setExportCodec(codec: ExportCodec) = updateExportSettings { it.copy(codecName = codec.name) }

    fun startExport() {
        val project = _activeProject.value
        _exportState.value = ExportUiState(
            isExporting = true,
            progress = 0.04f,
            statusMessage = "Preparing Media3 render graph...",
        )
        exportEngine.startRealMediaExport(
            project = project,
            onProgress = { progress, msg ->
                _exportState.value = _exportState.value.copy(
                    isExporting = true,
                    progress = progress,
                    statusMessage = msg,
                )
            },
            onComplete = { outcome ->
                when (outcome) {
                    is ExportOutcome.VideoExported -> {
                        _exportState.value = ExportUiState(
                            isExporting = false,
                            progress = 1f,
                            statusMessage = "Exported ${project.exportSettings.resolution.label} ${project.exportSettings.format.label}",
                            lastOutputPath = outcome.filePath,
                        )
                        recordExportHistory(project, outcome.filePath, outcome.sizeBytes, "Completed")
                    }
                    is ExportOutcome.ProjectPackageSaved -> {
                        _exportState.value = ExportUiState(
                            isExporting = false,
                            progress = 1f,
                            statusMessage = "Saved editable project bundle (.veai.json). Import a device video for MP4 rendering.",
                            lastOutputPath = outcome.filePath,
                            lastWasJsonPackage = true,
                        )
                        recordExportHistory(project, outcome.filePath, outcome.sizeBytes, "Project JSON")
                    }
                    is ExportOutcome.Failure -> {
                        _exportState.value = ExportUiState(
                            isExporting = false,
                            progress = 0f,
                            statusMessage = "Export failed",
                            lastError = outcome.message,
                        )
                    }
                }
            },
        )
    }

    private fun recordExportHistory(project: VideoProject, path: String, sizeBytes: Long, status: String) {
        viewModelScope.launch {
            projectRepo.recordExportJob(
                ExportJobEntity(
                    id = UUID.randomUUID().toString(),
                    projectId = project.id,
                    projectName = project.name,
                    outputPath = path,
                    formatLabel = project.exportSettings.format.label,
                    resolutionLabel = project.exportSettings.resolution.label,
                    codecLabel = project.exportSettings.codec.label,
                    fps = project.exportSettings.fps,
                    sizeBytes = sizeBytes,
                    status = status,
                    createdAtMs = System.currentTimeMillis(),
                )
            )
        }
    }

    fun cancelExport() {
        exportEngine.cancel()
        _exportState.value = ExportUiState(statusMessage = "Render cancelled")
    }

    // Settings updates
    fun setOfflineMode(v: Boolean) = viewModelScope.launch { settingsRepo.setOfflineMode(v) }
    fun setAutosave(v: Boolean) = viewModelScope.launch { settingsRepo.setAutosave(v) }
    fun setHwDecode(v: Boolean) = viewModelScope.launch { settingsRepo.setHardwareDecoding(v) }
    fun setProxyQuality(v: String) = viewModelScope.launch { settingsRepo.setProxyQuality(v) }
    fun setDefaultAspect(v: String) = viewModelScope.launch { settingsRepo.setDefaultAspect(v) }
    fun setDefaultFps(v: Int) = viewModelScope.launch { settingsRepo.setDefaultFps(v) }
    fun setThermalGuard(v: Boolean) = viewModelScope.launch { settingsRepo.setThermalGuard(v) }
    fun setHaptics(v: Boolean) = viewModelScope.launch { settingsRepo.setHaptics(v) }

    override fun onCleared() {
        pause()
        exportEngine.cancel()
        recorderEngine.release()
        super.onCleared()
    }
}
