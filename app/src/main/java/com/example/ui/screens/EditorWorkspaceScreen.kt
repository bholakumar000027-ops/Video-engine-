package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MergeType
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Title
import androidx.compose.material.icons.filled.Transform
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AspectRatioPreset
import com.example.model.MaskShape
import com.example.model.TimelineClip
import com.example.model.TimelineTrack
import com.example.model.TrackType
import com.example.model.TransitionType
import com.example.model.VideoProject
import com.example.model.formatTimecode
import com.example.ui.components.SampleDrawableImage
import com.example.ui.components.StudioPreviewStage
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceElevated
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.StatusError
import com.example.ui.theme.StudioBg
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TrackAudioColor
import com.example.ui.theme.TrackEffectColor
import com.example.ui.theme.TrackOverlayColor
import com.example.ui.theme.TrackTextColor
import com.example.ui.theme.TrackVideoColor
import com.example.viewmodel.AppScreen
import kotlin.math.abs
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorWorkspaceScreen(
    project: VideoProject,
    selectedClipId: String?,
    playheadMs: Long,
    isPlaying: Boolean,
    timelineZoom: Float,
    canUndo: Boolean,
    canRedo: Boolean,
    onBack: () -> Unit,
    onNavigate: (AppScreen) -> Unit,
    onTogglePlay: () -> Unit,
    onSeek: (Long) -> Unit,
    onStepFrames: (Int) -> Unit,
    onSetZoom: (Float) -> Unit,
    onSelectClip: (String?) -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onSave: () -> Unit,
    onRenameProject: (String) -> Unit,
    onSplit: () -> Unit,
    onMoveClip: (Boolean) -> Unit,
    onMergeWithNext: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: (Boolean) -> Unit,
    onFreezeFrame: () -> Unit,
    onTrim: (Long, Long) -> Unit,
    onSpeedChange: (Float) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onFadesChange: (Long, Long) -> Unit,
    onKeyframeZoomChange: (Float) -> Unit,
    onToggleReverse: () -> Unit,
    onRotate: () -> Unit,
    onFlipH: () -> Unit,
    onFlipV: () -> Unit,
    onScaleChange: (Float) -> Unit,
    onOpacityChange: (Float) -> Unit,
    onMaskChange: (MaskShape) -> Unit,
    onToggleChromaKey: () -> Unit,
    onAspectChange: (AspectRatioPreset) -> Unit,
    onAddOverlaySample: (String, String) -> Unit,
    onToggleTrackLock: (String) -> Unit,
    onToggleTrackMute: (String) -> Unit,
    onToggleTrackVisible: (String) -> Unit,
    onAddTrack: (TrackType) -> Unit,
) {
    BackHandler(onBack = onBack)

    var showSpeedSheet by remember { mutableStateOf(false) }
    var showTransformSheet by remember { mutableStateOf(false) }
    var showTrimDialog by remember { mutableStateOf(false) }
    var showVolumeSheet by remember { mutableStateOf(false) }
    var showRatioSheet by remember { mutableStateOf(false) }
    var showOverlaySheet by remember { mutableStateOf(false) }
    var showAddTrackDialog by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }
    var renameText by remember(project.name) { mutableStateOf(project.name) }

    val selectedClip = remember(project, selectedClipId) {
        val all = project.tracks.flatMap { it.clips }
        all.firstOrNull { it.id == selectedClipId } ?: all.firstOrNull()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .navigationBarsPadding(),
    ) {
        // Editor Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(StudioBg)
                .statusBarsPadding()
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("editor_back_button")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { showRenameDialog = true },
            ) {
                Text(
                    text = project.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${project.aspectPreset.ratioLabel} · ${project.fps} FPS · Tap to rename",
                    style = MaterialTheme.typography.labelSmall,
                    color = NeonCyan,
                    maxLines = 1,
                )
            }
            IconButton(onClick = onUndo, enabled = canUndo) {
                Icon(
                    Icons.AutoMirrored.Filled.Undo,
                    contentDescription = "Undo",
                    tint = if (canUndo) TextPrimary else TextMuted.copy(alpha = 0.35f),
                )
            }
            IconButton(onClick = onRedo, enabled = canRedo) {
                Icon(
                    Icons.AutoMirrored.Filled.Redo,
                    contentDescription = "Redo",
                    tint = if (canRedo) TextPrimary else TextMuted.copy(alpha = 0.35f),
                )
            }
            IconButton(onClick = onSave, modifier = Modifier.testTag("editor_save_button")) {
                Icon(Icons.Default.Save, contentDescription = "Save", tint = TextMuted)
            }
            Box(
                modifier = Modifier
                    .padding(end = 8.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Brush.horizontalGradient(listOf(ElectricViolet, NeonCyan)))
                    .clickable { onNavigate(AppScreen.ExportStudio) }
                    .padding(horizontal = 14.dp, vertical = 8.dp)
                    .testTag("editor_export_button"),
            ) {
                Text("Export", style = MaterialTheme.typography.labelMedium, color = TextPrimary)
            }
        }

        // Live Preview Stage
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(vertical = 6.dp),
            contentAlignment = Alignment.Center,
        ) {
            StudioPreviewStage(
                project = project,
                playheadMs = playheadMs,
                isPlaying = isPlaying,
                modifier = Modifier.fillMaxHeight(),
            )
        }

        // Transport Controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(StudioBg)
                .padding(horizontal = 12.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "${formatTimecode(playheadMs, project.fps)} / ${formatTimecode(project.totalDurationMs, project.fps)}",
                style = MaterialTheme.typography.labelMedium,
                color = NeonCyan,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { onStepFrames(-1) }) {
                    Icon(Icons.Default.FastRewind, contentDescription = "Prev Frame", tint = TextMuted)
                }
                Surface(
                    shape = CircleShape,
                    color = ElectricViolet,
                    modifier = Modifier.testTag("editor_play_pause_button"),
                    onClick = onTogglePlay,
                ) {
                    Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            tint = TextPrimary,
                        )
                    }
                }
                IconButton(onClick = { onStepFrames(1) }) {
                    Icon(Icons.Default.FastForward, contentDescription = "Next Frame", tint = TextMuted)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { onSetZoom(timelineZoom - 0.25f) }) {
                    Icon(Icons.Default.ZoomOut, contentDescription = "Zoom Out", tint = TextMuted, modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = { onSetZoom(timelineZoom + 0.25f) }) {
                    Icon(Icons.Default.ZoomIn, contentDescription = "Zoom In", tint = TextMuted, modifier = Modifier.size(20.dp))
                }
            }
        }

        // Smooth playhead scrub slider
        Slider(
            value = playheadMs.toFloat().coerceIn(0f, project.totalDurationMs.coerceAtLeast(1000L).toFloat()),
            onValueChange = { onSeek(it.toLong()) },
            valueRange = 0f..project.totalDurationMs.coerceAtLeast(1000L).toFloat(),
            colors = SliderDefaults.colors(
                thumbColor = NeonCyan,
                activeTrackColor = ElectricViolet,
                inactiveTrackColor = CardSurfaceElevated,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .background(StudioBg)
                .padding(horizontal = 12.dp)
                .height(26.dp),
        )

        // CapCut-Style Multi-Track Timeline Editor
        MultiTrackTimelinePanel(
            project = project,
            selectedClipId = selectedClip?.id,
            playheadMs = playheadMs,
            zoom = timelineZoom,
            onSelectClip = onSelectClip,
            onOpenTransitions = { onNavigate(AppScreen.TransitionsLibrary) },
            onToggleLock = onToggleTrackLock,
            onToggleMute = onToggleTrackMute,
            onToggleVisible = onToggleTrackVisible,
            onAddTrackClick = { showAddTrackDialog = true },
            onSeek = onSeek,
            modifier = Modifier
                .fillMaxWidth()
                .height(216.dp),
        )

        // CapCut Bottom Editing Toolbar
        Surface(
            color = StudioBg,
            border = BorderStroke(1.dp, GlassBorder),
            modifier = Modifier.fillMaxWidth(),
        ) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                item { ToolActionItem("Media", Icons.Default.VideoLibrary, NeonCyan) { onNavigate(AppScreen.MediaImport) } }
                item { ToolActionItem("Split", Icons.Default.ContentCut, TextPrimary, onSplit) }
                item { ToolActionItem("Trim", Icons.Default.Transform, TextPrimary) { showTrimDialog = true } }
                item { ToolActionItem("Speed", Icons.Default.Speed, TextPrimary) { showSpeedSheet = true } }
                item { ToolActionItem("Volume", Icons.Default.VolumeUp, TrackAudioColor) { showVolumeSheet = true } }
                item { ToolActionItem("Adjust", Icons.Default.RotateRight, TextPrimary) { showTransformSheet = true } }
                item { ToolActionItem("Overlay", Icons.Default.Layers, TrackOverlayColor) { showOverlaySheet = true } }
                item { ToolActionItem("Effects", Icons.Default.AutoAwesome, ElectricViolet) { onNavigate(AppScreen.EffectsStudio) } }
                item { ToolActionItem("Trans.", Icons.Default.Flip, TrackOverlayColor) { onNavigate(AppScreen.TransitionsLibrary) } }
                item { ToolActionItem("Grade", Icons.Default.ColorLens, NeonCyan) { onNavigate(AppScreen.ColorGrading) } }
                item { ToolActionItem("Audio", Icons.Default.GraphicEq, TrackEffectColor) { onNavigate(AppScreen.AudioStudio) } }
                item { ToolActionItem("Text", Icons.Default.Title, TrackTextColor) { onNavigate(AppScreen.TextStudio) } }
                item { ToolActionItem("Ratio", Icons.Default.AspectRatio, TextPrimary) { showRatioSheet = true } }
                item { ToolActionItem("Move L", Icons.AutoMirrored.Filled.ArrowBack, TextMuted) { onMoveClip(true) } }
                item { ToolActionItem("Move R", Icons.AutoMirrored.Filled.ArrowForward, TextMuted) { onMoveClip(false) } }
                item { ToolActionItem("Merge", Icons.Default.MergeType, TextPrimary, onMergeWithNext) }
                item { ToolActionItem("Freeze", Icons.Default.Add, TextPrimary, onFreezeFrame) }
                item { ToolActionItem("Dup.", Icons.Default.ContentCopy, TextPrimary, onDuplicate) }
                item { ToolActionItem("Ripple", Icons.Default.Delete, StatusError) { onDelete(true) } }
            }
        }
    }

    if (showSpeedSheet && selectedClip != null) {
        ModalBottomSheet(onDismissRequest = { showSpeedSheet = false }, containerColor = StudioBg) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Clip Speed · ${"%.2f".format(selectedClip.speed)}x", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Slider(
                    value = selectedClip.speed,
                    onValueChange = onSpeedChange,
                    valueRange = 0.25f..4.0f,
                    colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = ElectricViolet),
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf(0.5f, 0.75f, 1.0f, 1.5f, 2.0f, 3.0f, 4.0f)) { sp ->
                        FilterChip(
                            selected = abs(selectedClip.speed - sp) < 0.05f,
                            onClick = { onSpeedChange(sp) },
                            label = { Text("${sp}x") },
                        )
                    }
                }
                OutlinedButton(onClick = onToggleReverse, modifier = Modifier.fillMaxWidth()) {
                    Text(if (selectedClip.reversed) "Reverse: ON (tap to disable)" else "Reverse Clip")
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }

    if (showVolumeSheet && selectedClip != null) {
        ModalBottomSheet(onDismissRequest = { showVolumeSheet = false }, containerColor = StudioBg) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Clip Audio · ${selectedClip.title}", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                LabeledSlider("Clip Volume", selectedClip.volume, 0f..1.5f, onVolumeChange)
                LabeledSlider("Fade In (sec)", selectedClip.fadeInMs / 1000f, 0f..3f) { sec ->
                    onFadesChange((sec * 1000f).toLong(), selectedClip.fadeOutMs)
                }
                LabeledSlider("Fade Out (sec)", selectedClip.fadeOutMs / 1000f, 0f..3f) { sec ->
                    onFadesChange(selectedClip.fadeInMs, (sec * 1000f).toLong())
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }

    if (showTransformSheet && selectedClip != null) {
        ModalBottomSheet(onDismissRequest = { showTransformSheet = false }, containerColor = StudioBg) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Transform, Keyframe Zoom & Mask", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { OutlinedButton(onClick = onRotate) { Text("Rotate 90°") } }
                    item { OutlinedButton(onClick = onFlipH) { Text("Flip H") } }
                    item { OutlinedButton(onClick = onFlipV) { Text("Flip V") } }
                    item {
                        OutlinedButton(onClick = onToggleChromaKey) {
                            Text(if (selectedClip.chromaKeyEnabled) "Key ON" else "Chroma")
                        }
                    }
                }
                LabeledSlider("Scale", selectedClip.scale, 0.5f..2.2f, onScaleChange)
                LabeledSlider("Opacity", selectedClip.opacity, 0.1f..1f, onOpacityChange)
                LabeledSlider("Keyframe Zoom End", selectedClip.keyframeZoomEnd, 1f..1.6f, onKeyframeZoomChange)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(MaskShape.entries) { mask ->
                        FilterChip(
                            selected = selectedClip.maskShape == mask,
                            onClick = { onMaskChange(mask) },
                            label = { Text(mask.label) },
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }

    if (showRatioSheet) {
        ModalBottomSheet(onDismissRequest = { showRatioSheet = false }, containerColor = StudioBg) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Canvas Aspect Ratio", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(AspectRatioPreset.entries) { preset ->
                        FilterChip(
                            selected = project.aspectPreset == preset,
                            onClick = {
                                onAspectChange(preset)
                                showRatioSheet = false
                            },
                            label = { Text("${preset.ratioLabel} ${preset.label}") },
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }

    if (showOverlaySheet) {
        ModalBottomSheet(onDismissRequest = { showOverlaySheet = false }, containerColor = StudioBg) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Add Picture-in-Picture Overlay (V2)", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(
                        "img_sample_portrait" to "Portrait PiP",
                        "img_sample_cyber" to "Neon PiP",
                        "img_sample_cinema" to "Road PiP",
                    ).forEach { (key, title) ->
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.dp, GlassBorder, RoundedCornerShape(12.dp))
                                .clickable {
                                    onAddOverlaySample(key, title)
                                    showOverlaySheet = false
                                }
                                .padding(6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            SampleDrawableImage(key, title, Modifier.fillMaxWidth().height(72.dp).clip(RoundedCornerShape(8.dp)))
                            Spacer(Modifier.height(4.dp))
                            Text(title, style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }

    if (showTrimDialog && selectedClip != null) {
        AlertDialog(
            onDismissRequest = { showTrimDialog = false },
            containerColor = CardSurface,
            title = { Text("Trim Clip · ${selectedClip.title}", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "In: ${formatTimecode(selectedClip.trimStartMs)}  ·  Out: ${formatTimecode(selectedClip.trimEndMs)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = NeonCyan,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { onTrim(300L, 0L) }, modifier = Modifier.weight(1f)) { Text("In +0.3s") }
                        OutlinedButton(onClick = { onTrim(-300L, 0L) }, modifier = Modifier.weight(1f)) { Text("In -0.3s") }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { onTrim(0L, -300L) }, modifier = Modifier.weight(1f)) { Text("Out -0.3s") }
                        OutlinedButton(onClick = { onTrim(0L, 300L) }, modifier = Modifier.weight(1f)) { Text("Out +0.3s") }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showTrimDialog = false }) { Text("Done", color = NeonCyan) } },
        )
    }

    if (showRenameDialog) {
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            containerColor = CardSurface,
            title = { Text("Rename Project", color = TextPrimary) },
            text = {
                OutlinedTextField(
                    value = renameText,
                    onValueChange = { renameText = it },
                    singleLine = true,
                    label = { Text("Project name") },
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onRenameProject(renameText)
                    showRenameDialog = false
                }) { Text("Save", color = NeonCyan) }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) { Text("Cancel") }
            },
        )
    }

    if (showAddTrackDialog) {
        AlertDialog(
            onDismissRequest = { showAddTrackDialog = false },
            containerColor = CardSurface,
            title = { Text("Add Timeline Track", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TrackType.entries.forEach { t ->
                        OutlinedButton(
                            onClick = {
                                onAddTrack(t)
                                showAddTrackDialog = false
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text("+ ${t.label} Track") }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showAddTrackDialog = false }) { Text("Close") } },
        )
    }
}

@Composable
private fun MultiTrackTimelinePanel(
    project: VideoProject,
    selectedClipId: String?,
    playheadMs: Long,
    zoom: Float,
    onSelectClip: (String?) -> Unit,
    onOpenTransitions: () -> Unit,
    onToggleLock: (String) -> Unit,
    onToggleMute: (String) -> Unit,
    onToggleVisible: (String) -> Unit,
    onAddTrackClick: () -> Unit,
    onSeek: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val pxPerSec = 58f * zoom
    val totalSec = (project.totalDurationMs / 1000f).coerceAtLeast(10f)
    val contentWidth = (totalSec * pxPerSec).dp
    val hScroll = rememberScrollState()
    val vScroll = rememberScrollState()
    val laneTotalHeight = (24 + project.tracks.size * 50 + (if (project.textLayers.isNotEmpty()) 30 else 0) + (if (project.effects.isNotEmpty()) 28 else 0)).dp

    Column(modifier = modifier.background(Color(0xFF0C0C16))) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CardSurface)
                .padding(horizontal = 10.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                "TIMELINE · ${project.totalClipCount} Clips · ${project.effects.size} FX · ${project.textLayers.size} Text",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
            )
            TextButton(onClick = onAddTrackClick) {
                Text("+ Track", style = MaterialTheme.typography.labelSmall, color = NeonCyan)
            }
        }

        Row(modifier = Modifier.fillMaxSize().verticalScroll(vScroll)) {
            // Left track headers
            Column(modifier = Modifier.width(88.dp).background(StudioBg)) {
                Spacer(Modifier.height(24.dp))
                project.tracks.forEach { track ->
                    TrackHeaderCell(
                        track = track,
                        onToggleLock = { onToggleLock(track.id) },
                        onToggleMute = { onToggleMute(track.id) },
                        onToggleVisible = { onToggleVisible(track.id) },
                    )
                }
                if (project.textLayers.isNotEmpty()) {
                    SimpleTrackHeader("T1 Subs", TrackTextColor)
                }
                if (project.effects.isNotEmpty()) {
                    SimpleTrackHeader("FX Layer", TrackEffectColor)
                }
            }

            // Right scrollable tracks + ruler + playhead
            Box(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(hScroll),
            ) {
                Column(modifier = Modifier.width(contentWidth)) {
                    // Time ruler with second labels
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(24.dp)
                            .background(Color(0xFF141424)),
                    ) {
                        val secCount = totalSec.toInt()
                        for (s in 0..secCount) {
                            val x = (s * pxPerSec).dp
                            Box(
                                modifier = Modifier
                                    .offset(x = x)
                                    .width(40.dp)
                                    .fillMaxHeight()
                                    .clickable { onSeek(s * 1000L) },
                            ) {
                                Text(
                                    text = "${s}s",
                                    fontSize = 9.sp,
                                    color = TextMuted.copy(alpha = 0.78f),
                                    modifier = Modifier.padding(start = 2.dp, top = 2.dp),
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .width(1.dp)
                                        .height(6.dp)
                                        .background(Color.White.copy(alpha = 0.35f)),
                                )
                            }
                        }
                    }

                    // Tracks
                    project.tracks.forEach { track ->
                        TrackLaneRow(
                            track = track,
                            selectedClipId = selectedClipId,
                            pxPerSec = pxPerSec,
                            onSelectClip = onSelectClip,
                            onOpenTransitions = onOpenTransitions,
                            onSeek = onSeek,
                        )
                    }

                    // Text strip
                    if (project.textLayers.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(30.dp)
                                .padding(vertical = 2.dp),
                        ) {
                            project.textLayers.forEach { txt ->
                                val x = ((txt.startMs / 1000f) * pxPerSec).dp
                                val w = ((txt.durationMs / 1000f) * pxPerSec).coerceAtLeast(38f).dp
                                Box(
                                    modifier = Modifier
                                        .offset(x = x)
                                        .width(w)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(TrackTextColor.copy(alpha = 0.3f))
                                        .border(1.dp, TrackTextColor, RoundedCornerShape(6.dp))
                                        .clickable { onSeek(txt.startMs) }
                                        .padding(horizontal = 6.dp),
                                    contentAlignment = Alignment.CenterStart,
                                ) {
                                    Text(txt.text, style = MaterialTheme.typography.labelSmall, color = TextPrimary, maxLines = 1)
                                }
                            }
                        }
                    }

                    // FX strip
                    if (project.effects.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(28.dp)
                                .padding(vertical = 2.dp),
                        ) {
                            project.effects.forEach { fx ->
                                val x = ((fx.startMs / 1000f) * pxPerSec).dp
                                val w = ((fx.durationMs / 1000f) * pxPerSec).coerceAtLeast(40f).dp
                                Box(
                                    modifier = Modifier
                                        .offset(x = x)
                                        .width(w)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(
                                            if (fx.enabled) TrackEffectColor.copy(alpha = 0.32f)
                                            else CardSurfaceElevated
                                        )
                                        .border(1.dp, if (fx.enabled) TrackEffectColor else GlassBorder, RoundedCornerShape(6.dp))
                                        .clickable { onSeek(fx.startMs) }
                                        .padding(horizontal = 6.dp),
                                    contentAlignment = Alignment.CenterStart,
                                ) {
                                    Text(fx.preset.label, style = MaterialTheme.typography.labelSmall, color = TextPrimary, maxLines = 1)
                                }
                            }
                        }
                    }
                }

                // Dynamic full-height playhead needle with CapCut diamond tip
                val playheadX = ((playheadMs / 1000f) * pxPerSec).dp
                Column(
                    modifier = Modifier.offset(x = playheadX - 5.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(NeonCyan),
                    )
                    Box(
                        modifier = Modifier
                            .width(2.dp)
                            .height(laneTotalHeight)
                            .background(NeonCyan),
                    )
                }
            }
        }
    }
}

@Composable
private fun TrackHeaderCell(
    track: TimelineTrack,
    onToggleLock: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleVisible: () -> Unit,
) {
    val accent = when (track.type) {
        TrackType.VIDEO -> TrackVideoColor
        TrackType.OVERLAY -> TrackOverlayColor
        TrackType.AUDIO -> TrackAudioColor
        TrackType.TEXT -> TrackTextColor
        TrackType.EFFECT -> TrackEffectColor
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .border(0.5.dp, GlassBorder)
            .padding(horizontal = 4.dp, vertical = 2.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(track.label, style = MaterialTheme.typography.labelSmall, color = accent, maxLines = 1, modifier = Modifier.padding(start = 4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable(onClick = onToggleLock),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (track.locked) Icons.Default.Lock else Icons.Default.LockOpen,
                    contentDescription = "Lock track",
                    tint = if (track.locked) NeonCyan else TextMuted,
                    modifier = Modifier.size(15.dp),
                )
            }
            if (track.type == TrackType.AUDIO) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(onClick = onToggleMute),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (track.muted) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                        contentDescription = "Mute track",
                        tint = if (track.muted) StatusError else TextMuted,
                        modifier = Modifier.size(15.dp),
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(onClick = onToggleVisible),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (track.visible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = "Visibility",
                        tint = if (track.visible) TextMuted else StatusError,
                        modifier = Modifier.size(15.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun SimpleTrackHeader(label: String, color: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(29.dp)
            .border(0.5.dp, GlassBorder)
            .padding(horizontal = 6.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = color, maxLines = 1)
    }
}

@Composable
private fun TrackLaneRow(
    track: TimelineTrack,
    selectedClipId: String?,
    pxPerSec: Float,
    onSelectClip: (String?) -> Unit,
    onOpenTransitions: () -> Unit,
    onSeek: (Long) -> Unit,
) {
    val accent = when (track.type) {
        TrackType.VIDEO -> TrackVideoColor
        TrackType.OVERLAY -> TrackOverlayColor
        TrackType.AUDIO -> TrackAudioColor
        TrackType.TEXT -> TrackTextColor
        TrackType.EFFECT -> TrackEffectColor
    }
    val sortedClips = remember(track.clips) { track.clips.sortedBy { it.startMs } }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .border(0.5.dp, Color.White.copy(alpha = 0.06f))
            .padding(vertical = 3.dp),
    ) {
        sortedClips.forEachIndexed { idx, clip: TimelineClip ->
            val x = ((clip.startMs / 1000f) * pxPerSec).dp
            val w = ((clip.effectiveDurationMs / 1000f) * pxPerSec).coerceAtLeast(38f).dp
            val isSelected = clip.id == selectedClipId
            Box(
                modifier = Modifier
                    .offset(x = x)
                    .width(w)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(8.dp))
                    .background(accent.copy(alpha = if (isSelected) 0.52f else 0.25f))
                    .border(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) NeonCyan else accent,
                        shape = RoundedCornerShape(8.dp),
                    )
                    .clickable {
                        onSelectClip(clip.id)
                        onSeek(clip.startMs)
                    },
            ) {
                if (track.type == TrackType.VIDEO || track.type == TrackType.OVERLAY) {
                    // CapCut filmstrip repeated thumbnails inside clip bar
                    Row(modifier = Modifier.fillMaxSize().alpha(0.65f)) {
                        val tiles = (w.value / 42f).toInt().coerceIn(1, 10)
                        repeat(tiles) {
                            SampleDrawableImage(
                                drawableKey = clip.fallbackDrawable,
                                contentDescription = clip.title,
                                modifier = Modifier.weight(1f).fillMaxHeight(),
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = if (isSelected) 0.25f else 0.42f)),
                    )
                } else if (track.type == TrackType.AUDIO) {
                    Canvas(modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp, vertical = 6.dp)) {
                        val bars = (size.width / 8f).toInt().coerceAtLeast(4)
                        for (i in 0 until bars) {
                            val amp = 0.22f + 0.72f * abs(sin(i * 0.65f)).toFloat()
                            val bx = i * 8f
                            val bh = size.height * amp
                            drawLine(
                                color = NeonCyan.copy(alpha = 0.85f),
                                start = Offset(bx, (size.height - bh) / 2f),
                                end = Offset(bx, (size.height + bh) / 2f),
                                strokeWidth = 3f,
                            )
                        }
                    }
                }

                // Selected cyan edge grip handles like CapCut
                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .width(6.dp)
                            .fillMaxHeight()
                            .background(NeonCyan),
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .width(6.dp)
                            .fillMaxHeight()
                            .background(NeonCyan),
                    )
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(horizontal = if (isSelected) 10.dp else 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = clip.title,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (abs(clip.speed - 1f) > 0.05f) {
                        Text(
                            text = "${"%.1f".format(clip.speed)}x",
                            fontSize = 8.sp,
                            color = NeonCyan,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color.Black.copy(alpha = 0.65f))
                                .padding(horizontal = 3.dp),
                        )
                    }
                }
            }

            // Iconic CapCut transition button between adjacent video clips
            if (track.type == TrackType.VIDEO && idx > 0) {
                val transActive = clip.transitionIn != TransitionType.NONE
                Box(
                    modifier = Modifier
                        .offset(x = x - 11.dp)
                        .align(Alignment.CenterStart)
                        .size(22.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (transActive) NeonCyan else TextPrimary)
                        .border(1.5.dp, ObsidianBg, RoundedCornerShape(6.dp))
                        .clickable {
                            onSelectClip(clip.id)
                            onOpenTransitions()
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (transActive) "✦" else "│",
                        fontSize = 11.sp,
                        color = ObsidianBg,
                    )
                }
            }
        }
    }
}

@Composable
private fun ToolActionItem(
    label: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 9.dp, vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(20.dp))
        Spacer(Modifier.height(3.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextPrimary, maxLines = 1)
    }
}
