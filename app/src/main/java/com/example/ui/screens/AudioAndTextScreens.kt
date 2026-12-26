package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.model.AudioSettings
import com.example.model.TextAnimation
import com.example.model.TextLayer
import com.example.model.TrackType
import com.example.model.VideoProject
import com.example.model.formatTimecode
import com.example.ui.components.AiSampleNoticeBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.StudioTopBar
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.StatusError
import com.example.ui.theme.StudioBg
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

@Composable
fun AudioStudioScreen(
    project: VideoProject,
    isRecording: Boolean,
    amplitude: Float,
    onBack: () -> Unit,
    onUpdateAudio: ((AudioSettings) -> AudioSettings) -> Unit,
    onAddBeatClip: (String, Int, Long) -> Unit,
    onRemoveClipById: (String) -> Unit,
    onUpdateClipVolumeById: (String, Float) -> Unit,
    onStartRecording: () -> Unit,
    onStopRecording: () -> Unit,
    onPermissionDenied: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val audio = project.audioSettings
    val audioClips = remember(project.tracks) {
        project.tracks.filter { it.type == TrackType.AUDIO }.flatMap { it.clips }
    }

    val micPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onStartRecording() else onPermissionDenied()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        StudioTopBar(title = "Audio Studio", subtitle = "Multi-track mix · Voice-Over · Beats · EQ", onBack = onBack)
        LazyColumn(
            modifier = Modifier.widthIn(max = 760.dp).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Voice-Over Recorder", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text(
                        if (isRecording) "Recording live AAC 44.1 kHz..." else "Record narration straight to Audio track",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isRecording) StatusError else TextMuted,
                    )
                    Spacer(Modifier.height(10.dp))
                    Canvas(modifier = Modifier.fillMaxWidth().height(54.dp)) {
                        val bars = 36
                        val step = size.width / bars
                        for (i in 0 until bars) {
                            val dynamic = if (isRecording) {
                                (amplitude * (0.4f + (i % 5) * 0.14f)).coerceIn(0.08f, 0.95f)
                            } else 0.12f
                            val h = size.height * dynamic
                            drawLine(
                                color = if (isRecording) NeonCyan else ElectricViolet.copy(alpha = 0.5f),
                                start = Offset(i * step + step / 2f, (size.height - h) / 2f),
                                end = Offset(i * step + step / 2f, (size.height + h) / 2f),
                                strokeWidth = 5f,
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    GradientPrimaryButton(
                        text = if (isRecording) "Stop & Add to Timeline" else "Record Voice-Over",
                        onClick = {
                            if (isRecording) {
                                onStopRecording()
                            } else {
                                val hasPerm = ContextCompat.checkSelfPermission(
                                    context, Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                                if (hasPerm) onStartRecording() else micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        },
                        icon = {
                            Icon(
                                if (isRecording) Icons.Default.Stop else Icons.Default.Mic,
                                contentDescription = null,
                                tint = TextPrimary,
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "audio_record_button",
                    )
                }
            }
            item {
                Text("Studio Beat Loops", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Spacer(Modifier.height(6.dp))
                val beats = listOf(
                    Triple("Night Synthwave", 118, 12000L),
                    Triple("Cinematic Rise", 92, 10000L),
                    Triple("Phonk Drill", 136, 9000L),
                    Triple("Lo-Fi Rain", 82, 14000L),
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(beats) { (title, bpm, dur) ->
                        GlassCard(
                            onClick = { onAddBeatClip(title, bpm, dur) },
                            contentPadding = PaddingValues(12.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Default.MusicNote, null, tint = NeonCyan, modifier = Modifier.size(16.dp))
                                Text(title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                Icon(Icons.Default.Add, null, tint = ElectricViolet, modifier = Modifier.size(16.dp))
                            }
                            Text("$bpm BPM · ${dur / 1000}s", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        }
                    }
                }
            }
            if (audioClips.isNotEmpty()) {
                item {
                    Text("Timeline Audio Clips (${audioClips.size})", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                }
                items(audioClips, key = { it.id }) { clip ->
                    GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(clip.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                Text(formatTimecode(clip.effectiveDurationMs), style = MaterialTheme.typography.labelSmall, color = NeonCyan)
                            }
                            IconButton(onClick = { onRemoveClipById(clip.id) }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete audio", tint = StatusError)
                            }
                        }
                        LabeledSlider("Clip Gain", clip.volume, 0f..1.5f) { onUpdateClipVolumeById(clip.id, it) }
                    }
                }
            }
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Volume Faders", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    LabeledSlider("Master Output", audio.masterVolume, 0f..1.5f) { v -> onUpdateAudio { it.copy(masterVolume = v) } }
                    LabeledSlider("Background Music", audio.musicVolume, 0f..1.5f) { v -> onUpdateAudio { it.copy(musicVolume = v) } }
                    LabeledSlider("Voice-Over Level", audio.voiceOverVolume, 0f..1.5f) { v -> onUpdateAudio { it.copy(voiceOverVolume = v) } }
                }
            }
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("3-Band Equalizer (dB)", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    LabeledSlider("Low (100 Hz)", audio.eqLowDb, -12f..12f) { v -> onUpdateAudio { it.copy(eqLowDb = v) } }
                    LabeledSlider("Mid (1 kHz)", audio.eqMidDb, -12f..12f) { v -> onUpdateAudio { it.copy(eqMidDb = v) } }
                    LabeledSlider("High (8 kHz)", audio.eqHighDb, -12f..12f) { v -> onUpdateAudio { it.copy(eqHighDb = v) } }
                }
            }
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    ToggleRow("Noise Reduction", "Filter ambient room hiss", audio.noiseReduction) { v -> onUpdateAudio { it.copy(noiseReduction = v) } }
                    ToggleRow("Auto Audio Ducking", "Lower music beneath speech", audio.duckingEnabled) { v -> onUpdateAudio { it.copy(duckingEnabled = v) } }
                    ToggleRow("Beat Detection Markers", "Snap cuts to rhythm", audio.beatSyncEnabled) { v -> onUpdateAudio { it.copy(beatSyncEnabled = v) } }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TextStudioScreen(
    project: VideoProject,
    isAiBusy: Boolean,
    aiOutputText: String?,
    onBack: () -> Unit,
    onAddText: (String, Boolean, TextAnimation) -> Unit,
    onUpdateText: (String, (TextLayer) -> TextLayer) -> Unit,
    onRemoveText: (String) -> Unit,
    onAutoSubtitles: () -> Unit,
) {
    BackHandler(onBack = onBack)
    var inputText by remember { mutableStateOf("") }
    var isSubtitle by remember { mutableStateOf(false) }
    var animation by remember { mutableStateOf(TextAnimation.SLIDE_UP) }
    var editingLayer by remember { mutableStateOf<TextLayer?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        StudioTopBar(title = "Text, Stickers & Subs", subtitle = "${project.textLayers.size} layers on timeline", onBack = onBack)
        LazyColumn(
            modifier = Modifier.widthIn(max = 760.dp).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { AiSampleNoticeBanner() }
            item {
                OutlinedButton(
                    onClick = onAutoSubtitles,
                    enabled = !isAiBusy,
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("auto_subtitles_button"),
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(8.dp))
                    Text("Generate Sample Auto-Subtitles", color = NeonCyan)
                }
            }
            if (!aiOutputText.isNullOrBlank()) {
                item {
                    GlassCard(borderColor = NeonCyan.copy(alpha = 0.5f)) {
                        Text(aiOutputText, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                    }
                }
            }
            item {
                Text("Quick Stickers & Badges", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Spacer(Modifier.height(6.dp))
                val stickers = listOf("LIVE NOW", "NEW REEL", "4K HDR", "SUBSCRIBE", "FOLLOW", "CINEMA")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(stickers) { s ->
                        FilterChip(
                            selected = false,
                            onClick = { onAddText(s, true, TextAnimation.POP_SCALE) },
                            label = { Text(s) },
                        )
                    }
                }
            }
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        label = { Text("Enter Title or Caption") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonCyan,
                            unfocusedBorderColor = GlassBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("text_layer_input"),
                    )
                    Spacer(Modifier.height(8.dp))
                    ToggleRow("Caption / Subtitle Style", "Dark pill backdrop", isSubtitle) { isSubtitle = it }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(TextAnimation.entries) { anim ->
                            FilterChip(selected = animation == anim, onClick = { animation = anim }, label = { Text(anim.label) })
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    GradientPrimaryButton(
                        text = "Add to Timeline",
                        onClick = {
                            onAddText(inputText.ifBlank { "New Title" }, isSubtitle, animation)
                            inputText = ""
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "add_text_layer_button",
                    )
                }
            }
            items(project.textLayers, key = { it.id }) { layer ->
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { editingLayer = layer },
                    contentPadding = PaddingValues(12.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(layer.text, style = MaterialTheme.typography.titleSmall, color = Color(layer.colorHex))
                            Text(
                                "${formatTimecode(layer.startMs)} → ${formatTimecode(layer.startMs + layer.durationMs)} · ${layer.fontName} · ${layer.animation.label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonCyan,
                            )
                        }
                        IconButton(onClick = { editingLayer = layer }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit text", tint = TextMuted)
                        }
                        IconButton(onClick = { onRemoveText(layer.id) }) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Delete text", tint = StatusError)
                        }
                    }
                }
            }
        }
    }

    editingLayer?.let { current ->
        val live = project.textLayers.firstOrNull { it.id == current.id } ?: current
        ModalBottomSheet(onDismissRequest = { editingLayer = null }, containerColor = StudioBg) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Edit Text Layer", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                OutlinedTextField(
                    value = live.text,
                    onValueChange = { txt -> onUpdateText(live.id) { it.copy(text = txt) } },
                    singleLine = true,
                    label = { Text("Text") },
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(0xFFFFFFFF, 0xFFFACC15, 0xFF06B6D4, 0xFF8B5CF6, 0xFFFF5E7E).forEach { hex ->
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color(hex))
                                .border(if (live.colorHex == hex) 2.5.dp else 1.dp, if (live.colorHex == hex) TextPrimary else GlassBorder, CircleShape)
                                .clickable { onUpdateText(live.id) { it.copy(colorHex = hex) } },
                        )
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf("Space Grotesk", "Inter", "JetBrains Mono")) { f ->
                        FilterChip(selected = live.fontName == f, onClick = { onUpdateText(live.id) { it.copy(fontName = f) } }, label = { Text(f) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Top" to 0.2f, "Center" to 0.5f, "Bottom" to 0.85f).forEach { (lbl, py) ->
                        FilterChip(
                            selected = kotlin.math.abs(live.posY - py) < 0.1f,
                            onClick = { onUpdateText(live.id) { it.copy(posY = py) } },
                            label = { Text(lbl) },
                        )
                    }
                }
                LabeledSlider("Font Size", live.fontSizeSp, 12f..40f) { s -> onUpdateText(live.id) { it.copy(fontSizeSp = s) } }
                Spacer(Modifier.height(10.dp))
            }
        }
    }
}

@Composable
internal fun LabeledSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth().padding(top = 6.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = TextMuted)
            Text("%.2f".format(value), style = MaterialTheme.typography.labelSmall, color = NeonCyan)
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onChange,
            valueRange = range,
            colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = ElectricViolet),
        )
    }
}

@Composable
internal fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextMuted)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
