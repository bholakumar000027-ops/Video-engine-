package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Output
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.ExportJobEntity
import com.example.data.StudioPreferences
import com.example.engine.CodecCapability
import com.example.engine.MediaMetadataEngine
import com.example.engine.estimateFileSizeMb
import com.example.model.ExportCodec
import com.example.model.ExportFormat
import com.example.model.ExportResolution
import com.example.model.ExportSettings
import com.example.model.VideoProject
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.StudioTopBar
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StudioBg
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.viewmodel.ExportUiState

@Composable
fun ExportStudioScreen(
    project: VideoProject,
    exportState: ExportUiState,
    supportedCodecs: List<CodecCapability>,
    exportJobs: List<ExportJobEntity>,
    onBack: () -> Unit,
    onSetFormat: (ExportFormat) -> Unit,
    onSetCodec: (ExportCodec) -> Unit,
    onSetResolution: (ExportResolution) -> Unit,
    onUpdateExport: ((ExportSettings) -> ExportSettings) -> Unit,
    onStartExport: () -> Unit,
    onCancelExport: () -> Unit,
    onExportJsonBundle: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val s = project.exportSettings
    val estimatedMb = estimateFileSizeMb(project.totalDurationMs, s.bitrateMbps, s.audioKbps)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        StudioTopBar(
            title = "Export Studio",
            subtitle = "Media3 Transformer · Hardware Codec Probe",
            onBack = onBack,
        )
        LazyColumn(
            modifier = Modifier.widthIn(max = 760.dp).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(project.name, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(
                                "${s.resolution.label} · ${s.fps} FPS · ${s.format.label} · ${s.codec.label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonCyan,
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Est. Size", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            Text("~%.1f MB".format(estimatedMb), style = MaterialTheme.typography.titleMedium, color = ElectricViolet)
                        }
                    }
                    if (exportState.isExporting || exportState.progress > 0f) {
                        Spacer(Modifier.height(12.dp))
                        LinearProgressIndicator(
                            progress = { exportState.progress.coerceIn(0f, 1f) },
                            color = NeonCyan,
                            trackColor = StudioBg,
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(exportState.statusMessage, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                    }
                    if (exportState.lastError.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(exportState.lastError, style = MaterialTheme.typography.bodySmall, color = StatusError)
                    }
                    if (exportState.lastOutputPath.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text("Saved: ${exportState.lastOutputPath}", style = MaterialTheme.typography.labelSmall, color = StatusSuccess)
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (exportState.isExporting) {
                        OutlinedButton(
                            onClick = onCancelExport,
                            modifier = Modifier.weight(1f).height(50.dp),
                        ) { Text("Cancel Render", color = StatusError) }
                    } else {
                        GradientPrimaryButton(
                            text = "Render & Export",
                            onClick = onStartExport,
                            icon = { Icon(Icons.Default.Output, null, tint = TextPrimary, modifier = Modifier.size(18.dp)) },
                            modifier = Modifier.weight(1f),
                            testTag = "export_start_button",
                        )
                    }
                    OutlinedButton(
                        onClick = onExportJsonBundle,
                        modifier = Modifier.height(50.dp).testTag("export_json_button"),
                    ) {
                        Icon(Icons.Default.Download, contentDescription = "Save JSON", tint = NeonCyan, modifier = Modifier.size(18.dp))
                    }
                }
            }

            item {
                Text("Container Format", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ExportFormat.entries.forEach { fmt ->
                        FilterChip(selected = s.format == fmt, onClick = { onSetFormat(fmt) }, label = { Text(fmt.label) })
                    }
                }
            }

            item {
                Text("Detected Device Codecs", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(supportedCodecs) { cap ->
                        FilterChip(
                            selected = s.codec == cap.codec,
                            enabled = cap.supported,
                            onClick = { if (cap.supported) onSetCodec(cap.codec) },
                            label = {
                                Text(
                                    "${cap.codec.label}${if (cap.hardwareAccelerated) " · HW" else if (cap.supported) " · SW" else " · N/A"}"
                                )
                            },
                        )
                    }
                }
            }

            item {
                Text("Resolution & Frame Rate", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ExportResolution.entries) { res ->
                        FilterChip(selected = s.resolution == res, onClick = { onSetResolution(res) }, label = { Text(res.label) })
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(24, 25, 30, 50, 60).forEach { f ->
                        FilterChip(selected = s.fps == f, onClick = { onUpdateExport { it.copy(fps = f) } }, label = { Text("$f") })
                    }
                }
            }

            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Video Bitrate", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        Text("${s.bitrateMbps} Mbps", style = MaterialTheme.typography.labelSmall, color = NeonCyan)
                    }
                    Slider(
                        value = s.bitrateMbps.toFloat(),
                        onValueChange = { v -> onUpdateExport { it.copy(bitrateMbps = v.toInt()) } },
                        valueRange = 4f..60f,
                        colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = ElectricViolet),
                    )
                    ToggleRow("Burn-in Subtitles", "Overlay captions onto video", s.burnSubtitles) { v ->
                        onUpdateExport { it.copy(burnSubtitles = v) }
                    }
                    ToggleRow("Hardware Acceleration", "Prefer MediaCodec HW encoder", s.hardwareAcceleration) { v ->
                        onUpdateExport { it.copy(hardwareAcceleration = v) }
                    }
                }
            }

            if (exportJobs.isNotEmpty()) {
                item { Text("Recent Exports (${exportJobs.size})", style = MaterialTheme.typography.titleSmall, color = TextPrimary) }
                items(exportJobs, key = { it.id }) { job ->
                    GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = StatusSuccess, modifier = Modifier.size(20.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(job.projectName, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                Text(
                                    "${job.resolutionLabel} · ${job.formatLabel} · ${job.fps} FPS · ${MediaMetadataEngine.formatFileSize(job.sizeBytes)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeonCyan,
                                )
                            }
                            Text(job.status, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    prefs: StudioPreferences,
    onBack: () -> Unit,
    onOfflineMode: (Boolean) -> Unit,
    onAutosave: (Boolean) -> Unit,
    onHwDecode: (Boolean) -> Unit,
    onProxyQuality: (String) -> Unit,
    onDefaultFps: (Int) -> Unit,
    onThermalGuard: (Boolean) -> Unit,
    onHaptics: (Boolean) -> Unit,
    onOpenBilling: () -> Unit,
    onOpenAccount: () -> Unit,
) {
    BackHandler(onBack = onBack)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        StudioTopBar(title = "Settings", subtitle = "Video Engine AI preferences", onBack = onBack)
        LazyColumn(
            modifier = Modifier.widthIn(max = 760.dp).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Engine & Performance", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    ToggleRow("Hardware Decoding", "Use MediaCodec GPU acceleration", prefs.hardwareDecoding, onHwDecode)
                    ToggleRow("Thermal Guard", "Adaptive resolution under high heat", prefs.thermalGuardEnabled, onThermalGuard)
                    ToggleRow("Autosave to Room DB", "Save timeline edits continuously", prefs.autosaveEnabled, onAutosave)
                    ToggleRow("Offline-First Mode", "Keep all editing local on device", prefs.offlineModeOnly, onOfflineMode)
                    ToggleRow("Timeline Haptics", "Subtle feedback on split & snap", prefs.hapticFeedbackEnabled, onHaptics)
                }
            }
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Proxy Preview Quality", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf("Fast (480p)", "Balanced (720p)", "Ultra (1080p)")) { q ->
                            FilterChip(selected = prefs.proxyPreviewQuality == q, onClick = { onProxyQuality(q) }, label = { Text(q) })
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Default Project FPS", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(24, 30, 60).forEach { f ->
                            FilterChip(selected = prefs.defaultFps == f, onClick = { onDefaultFps(f) }, label = { Text("$f") })
                        }
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = onOpenAccount, modifier = Modifier.weight(1f)) { Text("Cloud & Account", color = NeonCyan) }
                    OutlinedButton(onClick = onOpenBilling, modifier = Modifier.weight(1f)) { Text("Studio Plans", color = ElectricViolet) }
                }
            }
        }
    }
}

@Composable
fun AccountCloudScreen(onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    Column(
        modifier = Modifier.fillMaxSize().background(ObsidianBg).navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        StudioTopBar(title = "Account & Cloud Sync", subtitle = "Offline-first workspace", onBack = onBack)
        Column(
            modifier = Modifier.widthIn(max = 600.dp).fillMaxSize().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            GlassCard(modifier = Modifier.fillMaxWidth(), borderColor = StatusWarning.copy(alpha = 0.5f)) {
                Icon(Icons.Default.CloudOff, contentDescription = null, tint = StatusWarning, modifier = Modifier.size(32.dp))
                Spacer(Modifier.height(8.dp))
                Text("Firebase Not Enabled", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Cloud authentication (Google Sign-In), cross-device Firestore project sync, and live Gemini AI require enabling Firebase setup. " +
                        "All local video editing, Room database saves, Media3 playback/export, and voice-over recording remain fully functional offline.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted,
                )
            }
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Active Local Storage", style = MaterialTheme.typography.titleSmall, color = NeonCyan)
                Spacer(Modifier.height(4.dp))
                Text("• SQLite Room DB: Projects & Export History", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                Text("• DataStore Preferences: Studio Config", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                Text("• App Files Dir: Voice-overs, JSON bundles & MP4 renders", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
            }
        }
    }
}

@Composable
fun BillingScreen(onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    Column(
        modifier = Modifier.fillMaxSize().background(ObsidianBg).navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        StudioTopBar(title = "Studio Plans", subtitle = "Feature tier comparison", onBack = onBack)
        Column(
            modifier = Modifier.widthIn(max = 600.dp).fillMaxSize().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            GlassCard(modifier = Modifier.fillMaxWidth(), borderColor = NeonCyan.copy(alpha = 0.5f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = NeonCyan)
                    Text("Local Creator (Active)", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                }
                Spacer(Modifier.height(6.dp))
                Text("• Unlimited offline multi-track timelines", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                Text("• 10-band color grading + 7 LUT presets", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                Text("• Media3 hardware export + voice-over recorder", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                Text("• No watermarks on local exports", style = MaterialTheme.typography.bodySmall, color = TextMuted)
            }
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Cloud Pro (Requires Backend Setup)", style = MaterialTheme.typography.titleMedium, color = ElectricViolet)
                Spacer(Modifier.height(6.dp))
                Text("Connect Firebase or a custom backend (FastAPI + GPU workers + S3) to unlock cloud project sync, live Gemini AI processing, and remote rendering.", style = MaterialTheme.typography.bodySmall, color = TextMuted)
            }
        }
    }
}
