package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.model.AudioSettings
import com.example.model.TextAnimation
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
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

@Composable
fun AudioStudioScreen(
    project: VideoProject,
    isRecording: Boolean,
    amplitude: Float,
    onBack: () -> Unit,
    onUpdateAudio: ((AudioSettings) -> AudioSettings) -> Unit,
    onStartRecording: () -> Unit,
    onStopRecording: () -> Unit,
    onPermissionDenied: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val audio = project.audioSettings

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
        StudioTopBar(title = "Audio Studio", subtitle = "Multi-track mix · Voice-Over · EQ", onBack = onBack)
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

@Composable
fun TextStudioScreen(
    project: VideoProject,
    isAiBusy: Boolean,
    aiOutputText: String?,
    onBack: () -> Unit,
    onAddText: (String, Boolean, TextAnimation) -> Unit,
    onRemoveText: (String) -> Unit,
    onAutoSubtitles: () -> Unit,
) {
    BackHandler(onBack = onBack)
    var inputText by remember { mutableStateOf("") }
    var isSubtitle by remember { mutableStateOf(false) }
    var animation by remember { mutableStateOf(TextAnimation.SLIDE_UP) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        StudioTopBar(title = "Text & Subtitles", subtitle = "${project.textLayers.size} layers on timeline", onBack = onBack)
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
                GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(layer.text, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text(
                                "${formatTimecode(layer.startMs)} → ${formatTimecode(layer.startMs + layer.durationMs)} · ${layer.animation.label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonCyan,
                            )
                        }
                        IconButton(onClick = { onRemoveText(layer.id) }) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Delete text", tint = StatusError)
                        }
                    }
                }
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
            value = value,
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
