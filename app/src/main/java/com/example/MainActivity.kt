package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.AccountCloudScreen
import com.example.ui.screens.AudioStudioScreen
import com.example.ui.screens.BillingScreen
import com.example.ui.screens.ColorGradingScreen
import com.example.ui.screens.EditorWorkspaceScreen
import com.example.ui.screens.EffectsStudioScreen
import com.example.ui.screens.ExportStudioScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.MediaImportScreen
import com.example.ui.screens.NewProjectScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProjectsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.TextStudioScreen
import com.example.ui.screens.TransitionsLibraryScreen
import com.example.ui.theme.CardSurfaceElevated
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.VideoEngineTheme
import com.example.viewmodel.AppScreen
import com.example.viewmodel.EditorViewModel
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VideoEngineTheme {
                VideoEngineApp()
            }
        }
    }
}

@Composable
private fun VideoEngineApp(vm: EditorViewModel = viewModel()) {
    val screen by vm.currentScreen.collectAsStateWithLifecycle()
    val projects by vm.projects.collectAsStateWithLifecycle()
    val activeProject by vm.activeProject.collectAsStateWithLifecycle()
    val selectedClipId by vm.selectedClipId.collectAsStateWithLifecycle()
    val playheadMs by vm.playheadMs.collectAsStateWithLifecycle()
    val isPlaying by vm.isPlaying.collectAsStateWithLifecycle()
    val zoom by vm.timelineZoom.collectAsStateWithLifecycle()
    val canUndo by vm.canUndo.collectAsStateWithLifecycle()
    val canRedo by vm.canRedo.collectAsStateWithLifecycle()
    val prefs by vm.preferences.collectAsStateWithLifecycle()
    val exportState by vm.exportState.collectAsStateWithLifecycle()
    val exportJobs by vm.exportJobs.collectAsStateWithLifecycle()
    val supportedCodecs by vm.supportedCodecs.collectAsStateWithLifecycle()
    val isAiBusy by vm.isAiBusy.collectAsStateWithLifecycle()
    val aiOutput by vm.aiOutputText.collectAsStateWithLifecycle()
    val isRecording by vm.isRecordingVoice.collectAsStateWithLifecycle()
    val amplitude by vm.voiceAmplitude.collectAsStateWithLifecycle()
    val toast by vm.toastMessage.collectAsStateWithLifecycle()

    LaunchedEffect(toast) {
        if (toast != null) {
            delay(2400L)
            vm.clearToast()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(ObsidianBg)) {
        AnimatedContent(
            targetState = screen,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "screen_transition",
        ) { target ->
            when (target) {
                AppScreen.Splash -> SplashScreen(onFinished = vm::finishSplash)
                AppScreen.Onboarding -> OnboardingScreen(onComplete = vm::completeOnboarding)
                AppScreen.Home -> HomeDashboardScreen(
                    projects = projects,
                    onNavigate = vm::navigateTo,
                    onOpenProject = vm::openProject,
                    onQuickCreate = { preset ->
                        vm.createProject("${preset.label} Cut", preset, prefs.defaultFps, true)
                    },
                )
                AppScreen.NewProject -> NewProjectScreen(
                    onBack = { vm.navigateBack() },
                    onCreate = { name, preset, fps, samples ->
                        vm.createProject(name, preset, fps, samples)
                    },
                )
                AppScreen.MediaImport -> MediaImportScreen(
                    assets = activeProject.assets,
                    onBack = { vm.navigateBack() },
                    onImportUri = vm::importMediaUri,
                    onAddSample = vm::addSampleAsset,
                    onOpenEditor = { vm.navigateTo(AppScreen.Editor) },
                )
                AppScreen.Editor -> EditorWorkspaceScreen(
                    project = activeProject,
                    selectedClipId = selectedClipId,
                    playheadMs = playheadMs,
                    isPlaying = isPlaying,
                    timelineZoom = zoom,
                    canUndo = canUndo,
                    canRedo = canRedo,
                    onBack = { vm.navigateBack() },
                    onNavigate = vm::navigateTo,
                    onTogglePlay = vm::togglePlayback,
                    onSeek = vm::seekTo,
                    onStepFrames = vm::stepFrames,
                    onSetZoom = vm::setTimelineZoom,
                    onSelectClip = vm::selectClip,
                    onUndo = vm::undo,
                    onRedo = vm::redo,
                    onSave = vm::saveNow,
                    onRenameProject = vm::renameActiveProject,
                    onSplit = vm::splitAtPlayhead,
                    onMoveClip = vm::moveSelectedClip,
                    onMergeWithNext = vm::mergeSelectedWithNext,
                    onDuplicate = vm::duplicateSelectedClip,
                    onDelete = vm::deleteSelectedClip,
                    onFreezeFrame = vm::freezeFrameAtPlayhead,
                    onTrim = vm::trimSelectedClip,
                    onSpeedChange = vm::setClipSpeed,
                    onVolumeChange = vm::setClipVolume,
                    onFadesChange = vm::setClipFades,
                    onKeyframeZoomChange = vm::setClipKeyframeZoom,
                    onToggleReverse = vm::toggleClipReverse,
                    onRotate = vm::rotateClip90,
                    onFlipH = vm::toggleFlipH,
                    onFlipV = vm::toggleFlipV,
                    onScaleChange = vm::setClipScale,
                    onOpacityChange = vm::setClipOpacity,
                    onMaskChange = vm::setClipMask,
                    onToggleChromaKey = vm::toggleChromaKey,
                    onAspectChange = vm::setAspectPreset,
                    onAddOverlaySample = vm::addOverlaySample,
                    onToggleTrackLock = vm::toggleTrackLock,
                    onToggleTrackMute = vm::toggleTrackMute,
                    onToggleTrackVisible = vm::toggleTrackVisibility,
                    onAddTrack = vm::addTrack,
                )
                AppScreen.EffectsStudio -> EffectsStudioScreen(
                    project = activeProject,
                    playheadMs = playheadMs,
                    isAiBusy = isAiBusy,
                    aiOutputText = aiOutput,
                    onBack = { vm.navigateBack() },
                    onApplyEffect = vm::addOrUpdateEffect,
                    onUpdateIntensity = vm::updateEffectIntensity,
                    onToggleEffect = vm::toggleEffectEnabled,
                    onRemoveEffect = vm::removeEffect,
                    onRunAiRecommend = vm::runAiEffectRecommendations,
                    onRunAiAutoEdit = vm::runAiAutoEditPlan,
                    onClearAiOutput = vm::clearAiOutput,
                )
                AppScreen.TransitionsLibrary -> TransitionsLibraryScreen(
                    project = activeProject,
                    playheadMs = playheadMs,
                    onBack = { vm.navigateBack() },
                    onApplyTransition = vm::setClipTransition,
                )
                AppScreen.AudioStudio -> AudioStudioScreen(
                    project = activeProject,
                    isRecording = isRecording,
                    amplitude = amplitude,
                    onBack = { vm.navigateBack() },
                    onUpdateAudio = vm::updateAudioSettings,
                    onAddBeatClip = vm::addAudioBeatClip,
                    onRemoveClipById = vm::removeClipById,
                    onUpdateClipVolumeById = vm::updateClipVolumeById,
                    onStartRecording = vm::startVoiceOverRecording,
                    onStopRecording = vm::stopVoiceOverRecording,
                    onPermissionDenied = { vm.showToast("Microphone permission required for voice-over") },
                )
                AppScreen.TextStudio -> TextStudioScreen(
                    project = activeProject,
                    isAiBusy = isAiBusy,
                    aiOutputText = aiOutput,
                    onBack = { vm.navigateBack() },
                    onAddText = vm::addTextLayer,
                    onUpdateText = vm::updateTextLayer,
                    onRemoveText = vm::removeTextLayer,
                    onAutoSubtitles = vm::runAiAutoSubtitles,
                )
                AppScreen.ColorGrading -> ColorGradingScreen(
                    project = activeProject,
                    playheadMs = playheadMs,
                    onBack = { vm.navigateBack() },
                    onUpdateGrade = vm::updateColorGrade,
                    onApplyLut = vm::applyLut,
                    onReset = vm::resetColorGrade,
                )
                AppScreen.ExportStudio -> ExportStudioScreen(
                    project = activeProject,
                    exportState = exportState,
                    supportedCodecs = supportedCodecs,
                    exportJobs = exportJobs,
                    onBack = { vm.navigateBack() },
                    onSetFormat = vm::setExportFormat,
                    onSetCodec = vm::setExportCodec,
                    onSetResolution = vm::setExportResolution,
                    onUpdateExport = vm::updateExportSettings,
                    onStartExport = vm::startExport,
                    onCancelExport = vm::cancelExport,
                    onExportJsonBundle = vm::exportJsonBundle,
                )
                AppScreen.Projects -> ProjectsScreen(
                    projects = projects,
                    onBack = { vm.navigateBack() },
                    onOpen = vm::openProject,
                    onDuplicate = vm::duplicateProject,
                    onDelete = vm::deleteProject,
                    onNewProject = { vm.navigateTo(AppScreen.NewProject) },
                    onExportJson = { vm.exportJsonBundle() },
                )
                AppScreen.Settings -> SettingsScreen(
                    prefs = prefs,
                    onBack = { vm.navigateBack() },
                    onOfflineMode = vm::setOfflineMode,
                    onAutosave = vm::setAutosave,
                    onHwDecode = vm::setHwDecode,
                    onProxyQuality = vm::setProxyQuality,
                    onDefaultFps = vm::setDefaultFps,
                    onThermalGuard = vm::setThermalGuard,
                    onHaptics = vm::setHaptics,
                    onOpenBilling = { vm.navigateTo(AppScreen.Billing) },
                    onOpenAccount = { vm.navigateTo(AppScreen.AccountCloud) },
                )
                AppScreen.AccountCloud -> AccountCloudScreen(onBack = { vm.navigateBack() })
                AppScreen.Billing -> BillingScreen(onBack = { vm.navigateBack() })
            }
        }

        if (!toast.isNullOrBlank()) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 86.dp, start = 20.dp, end = 20.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(CardSurfaceElevated)
                    .border(1.dp, NeonCyan.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
                Text(
                    text = toast.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimary,
                )
            }
        }
    }
}
