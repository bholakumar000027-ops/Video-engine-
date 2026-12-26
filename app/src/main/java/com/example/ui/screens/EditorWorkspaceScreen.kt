package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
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
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.MaskShape
import com.example.model.TimelineClip
import com.example.model.TimelineTrack
import com.example.model.TrackType
import com.example.model.VideoProject
import com.example.model.formatTimecode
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
    onSplit: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: (Boolean) -> Unit,
    onFreezeFrame: () -> Unit,
    onTrim: (Long, Long) -> Unit,
    onSpeedChange: (Float) -> Unit,
    onToggleReverse: () -> Unit,
    onRotate: () -> Unit,
    onFlipH: () -> Unit,
    onScaleChange: (Float) -> Unit,
    onOpacityChange: (Float) -> Unit,
    onMaskChange: (MaskShape) -> Unit,
    onToggleChromaKey: () -> Unit,
    onToggleTrackLock: (String) -> Unit,
    onToggleTrackMute: (String) -> Unit,
    onToggleTrackVisible: (String) -> Unit,
    onAddTrack: (TrackType) -> Unit,
) {
    BackHandler(onBack = onBack)

    var showSpeedSheet by remember { mutableStateOf(false) }
    var showTransformSheet by remember { mutableStateOf(false) }
    var showTrimDialog by remember { mutableStateOf(false) }
    var showAddTrackDialog by remember { mutableStateOf(false) }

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
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = project.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${project.canvasWidth}x${project.canvasHeight} · ${project.fps} FPS",
                    style = MaterialTheme.typography.labelSmall,
                    color = NeonCyan,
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

        // Preview Stage
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(vertical = 8.dp),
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

        // Playhead scrub bar
        Slider(
            value = playheadMs.toFloat(),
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

        // Multi-Track Timeline Editor
        MultiTrackTimelinePanel(
            project = project,
            selectedClipId = selectedClip?.id,
            playheadMs = playheadMs,
            zoom = timelineZoom,
            onSelectClip = onSelectClip,
            onToggleLock = onToggleTrackLock,
            onToggleMute = onToggleTrackMute,
            onToggleVisible = onToggleTrackVisible,
            onAddTrackClick = { showAddTrackDialog = true },
            onSeek = onSeek,
            modifier = Modifier
                .fillMaxWidth()
                .height(206.dp),
        )

        // Bottom Editing Toolbar
        Surface(
            color = StudioBg,
            border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder),
            modifier = Modifier.fillMaxWidth(),
        ) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                item { ToolActionItem("Media", Icons.Default.VideoLibrary, NeonCyan) { onNavigate(AppScreen.MediaImport) } }
                item { ToolActionItem("Split", Icons.Default.ContentCut, TextPrimary, onSplit) }
                item { ToolActionItem("Trim", Icons.Default.Transform, TextPrimary) { showTrimDialog = true } }
                item { ToolActionItem("Speed", Icons.Default.Speed, TextPrimary) { showSpeedSheet = true } }
                item { ToolActionItem("Adjust", Icons.Default.RotateRight, TextPrimary) { showTransformSheet = true } }
                item { ToolActionItem("Effects", Icons.Default.AutoAwesome, ElectricViolet) { onNavigate(AppScreen.EffectsStudio) } }
                item { ToolActionItem("Trans.", Icons.Default.Flip, TrackOverlayColor) { onNavigate(AppScreen.TransitionsLibrary) } }
                item { ToolActionItem("Grade", Icons.Default.ColorLens, NeonCyan) { onNavigate(AppScreen.ColorGrading) } }
                item { ToolActionItem("Audio", Icons.Default.GraphicEq, TrackEffectColor) { onNavigate(AppScreen.AudioStudio) } }
                item { ToolActionItem("Text", Icons.Default.Title, TrackTextColor) { onNavigate(AppScreen.TextStudio) } }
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
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0.5f, 1.0f, 1.5f, 2.0f, 3.0f).forEach { sp ->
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

    if (showTransformSheet && selectedClip != null) {
        ModalBottomSheet(onDismissRequest = { showTransformSheet = false }, containerColor = StudioBg) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Transform, Mask & Chroma Key", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onRotate, modifier = Modifier.weight(1f)) { Text("Rotate 90°") }
                    OutlinedButton(onClick = onFlipH, modifier = Modifier.weight(1f)) { Text("Flip H") }
                    OutlinedButton(onClick = onToggleChromaKey, modifier = Modifier.weight(1f)) {
                        Text(if (selectedClip.chromaKeyEnabled) "Key ON" else "Chroma")
                    }
                }
                Text("Scale · ${"%.2f".format(selectedClip.scale)}x", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                Slider(value = selectedClip.scale, onValueChange = onScaleChange, valueRange = 0.5f..2.2f)
                Text("Opacity · ${(selectedClip.opacity * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                Slider(value = selectedClip.opacity, onValueChange = onOpacityChange, valueRange = 0.1f..1f)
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

    if (showTrimDialog && selectedClip != null) {
        AlertDialog(
            onDismissRequest = { showTrimDialog = false },
            containerColor = CardSurface,
            title = { Text("Trim Clip", color = TextPrimary) },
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
    onToggleLock: (String) -> Unit,
    onToggleMute: (String) -> Unit,
    onToggleVisible: (String) -> Unit,
    onAddTrackClick: () -> Unit,
    onSeek: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val pxPerSec = 56f * zoom
    val totalSec = (project.totalDurationMs / 1000f).coerceAtLeast(10f)
    val contentWidth = (totalSec * pxPerSec).dp
    val hScroll = rememberScrollState()
    val vScroll = rememberScrollState()

    Column(modifier = modifier.background(Color(0xFF0C0C16))) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CardSurface)
                .padding(horizontal = 8.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                "TIMELINE · ${project.tracks.size} Tracks · ${project.effects.size} FX · ${project.textLayers.size} Text",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
            )
            TextButton(onClick = onAddTrackClick) {
                Text("+ Track", style = MaterialTheme.typography.labelSmall, color = NeonCyan)
            }
        }

        Row(modifier = Modifier.fillMaxSize().verticalScroll(vScroll)) {
            // Left track headers
            Column(modifier = Modifier.width(86.dp).background(StudioBg)) {
                Spacer(Modifier.height(22.dp))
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
                    // Time ruler
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(22.dp)
                            .background(Color(0xFF141424)),
                    ) {
                        val stepPx = pxPerSec * density
                        var s = 0
                        while (s * stepPx < size.width) {
                            val x = s * stepPx
                            drawLine(
                                color = Color.White.copy(alpha = 0.35f),
                                start = Offset(x, size.height - 10f),
                                end = Offset(x, size.height),
                                strokeWidth = 1.5f,
                            )
                            s++
                        }
                    }

                    // Tracks
                    project.tracks.forEach { track ->
                        TrackLaneRow(
                            track = track,
                            selectedClipId = selectedClipId,
                            pxPerSec = pxPerSec,
                            onSelectClip = onSelectClip,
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
                                        .background(TrackTextColor.copy(alpha = 0.28f))
                                        .border(1.dp, TrackTextColor, RoundedCornerShape(6.dp))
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
                                            if (fx.enabled) TrackEffectColor.copy(alpha = 0.3f)
                                            else CardSurfaceElevated
                                        )
                                        .border(1.dp, if (fx.enabled) TrackEffectColor else GlassBorder, RoundedCornerShape(6.dp))
                                        .padding(horizontal = 6.dp),
                                    contentAlignment = Alignment.CenterStart,
                                ) {
                                    Text(fx.preset.label, style = MaterialTheme.typography.labelSmall, color = TextPrimary, maxLines = 1)
                                }
                            }
                        }
                    }
                }

                // Playhead needle
                val playheadX = ((playheadMs / 1000f) * pxPerSec).dp
                Box(
                    modifier = Modifier
                        .offset(x = playheadX)
                        .width(2.dp)
                        .height(260.dp)
                        .background(NeonCyan),
                )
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
            .height(48.dp)
            .border(0.5.dp, GlassBorder)
            .padding(horizontal = 6.dp, vertical = 2.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(track.label, style = MaterialTheme.typography.labelSmall, color = accent, maxLines = 1)
        Row {
            Icon(
                imageVector = if (track.locked) Icons.Default.Lock else Icons.Default.LockOpen,
                contentDescription = "Lock track",
                tint = if (track.locked) NeonCyan else TextMuted,
                modifier = Modifier.size(16.dp).clickable(onClick = onToggleLock),
            )
            Spacer(Modifier.width(8.dp))
            if (track.type == TrackType.AUDIO) {
                Icon(
                    imageVector = if (track.muted) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                    contentDescription = "Mute track",
                    tint = if (track.muted) StatusError else TextMuted,
                    modifier = Modifier.size(16.dp).clickable(onClick = onToggleMute),
                )
            } else {
                Icon(
                    imageVector = if (track.visible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                    contentDescription = "Visibility",
                    tint = if (track.visible) TextMuted else StatusError,
                    modifier = Modifier.size(16.dp).clickable(onClick = onToggleVisible),
                )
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
    onSeek: (Long) -> Unit,
) {
    val accent = when (track.type) {
        TrackType.VIDEO -> TrackVideoColor
        TrackType.OVERLAY -> TrackOverlayColor
        TrackType.AUDIO -> TrackAudioColor
        TrackType.TEXT -> TrackTextColor
        TrackType.EFFECT -> TrackEffectColor
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .border(0.5.dp, Color.White.copy(alpha = 0.06f))
            .padding(vertical = 3.dp),
    ) {
        track.clips.forEach { clip: TimelineClip ->
            val x = ((clip.startMs / 1000f) * pxPerSec).dp
            val w = ((clip.effectiveDurationMs / 1000f) * pxPerSec).coerceAtLeast(36f).dp
            val isSelected = clip.id == selectedClipId
            Box(
                modifier = Modifier
                    .offset(x = x)
                    .width(w)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(8.dp))
                    .background(accent.copy(alpha = if (isSelected) 0.48f else 0.25f))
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
                if (track.type == TrackType.AUDIO) {
                    Canvas(modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp, vertical = 6.dp)) {
                        val bars = (size.width / 8f).toInt().coerceAtLeast(4)
                        for (i in 0 until bars) {
                            val amp = 0.25f + 0.7f * abs(sin(i * 0.65f)).toFloat()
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
                Text(
                    text = clip.title,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.align(Alignment.CenterStart).padding(horizontal = 7.dp),
                )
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
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(21.dp))
        Spacer(Modifier.height(3.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextPrimary, maxLines = 1)
    }
}
