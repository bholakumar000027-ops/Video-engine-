package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.engine.MediaMetadataEngine
import com.example.model.AspectRatioPreset
import com.example.model.MediaAsset
import com.example.model.MediaSourceType
import com.example.model.VideoProject
import com.example.model.formatTimecode
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.SampleDrawableImage
import com.example.ui.components.StudioTopBar
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

@Composable
fun NewProjectScreen(
    onBack: () -> Unit,
    onCreate: (String, AspectRatioPreset, Int, Boolean) -> Unit,
) {
    BackHandler(onBack = onBack)
    var name by remember { mutableStateOf("Cinema Edit") }
    var preset by remember { mutableStateOf(AspectRatioPreset.REELS_9_16) }
    var fps by remember { mutableIntStateOf(30) }
    var includeSamples by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        StudioTopBar(title = "New Project", subtitle = "Configure canvas & timeline", onBack = onBack)
        LazyColumn(
            modifier = Modifier.widthIn(max = 680.dp).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            item {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Project Name") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonCyan,
                        unfocusedBorderColor = GlassBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("new_project_name_input"),
                )
            }
            item {
                Text("Aspect Ratio Preset", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(AspectRatioPreset.entries) { item ->
                        FilterChip(
                            selected = preset == item,
                            onClick = { preset = item },
                            label = { Text("${item.ratioLabel} ${item.label}") },
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(preset.platformHint, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text("${preset.width} × ${preset.height} px", style = MaterialTheme.typography.labelSmall, color = NeonCyan)
                        }
                        Box(
                            modifier = Modifier
                                .height(46.dp)
                                .aspectRatio((preset.width.toFloat() / preset.height).coerceIn(0.55f, 1.8f))
                                .clip(RoundedCornerShape(6.dp))
                                .border(2.dp, ElectricViolet, RoundedCornerShape(6.dp))
                                .background(ElectricViolet.copy(alpha = 0.2f))
                        )
                    }
                }
            }
            item {
                Text("Timeline Frame Rate", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(24, 25, 30, 50, 60).forEach { candidate ->
                        FilterChip(
                            selected = fps == candidate,
                            onClick = { fps = candidate },
                            label = { Text("$candidate") },
                        )
                    }
                }
            }
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Include starter cinema clips", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text("Adds sample footage for instant grading & effects preview", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        }
                        Switch(checked = includeSamples, onCheckedChange = { includeSamples = it })
                    }
                }
            }
            item {
                GradientPrimaryButton(
                    text = "Create & Open Timeline",
                    onClick = { onCreate(name, preset, fps, includeSamples) },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "create_project_submit",
                )
            }
        }
    }
}

@Composable
fun MediaImportScreen(
    assets: List<MediaAsset>,
    onBack: () -> Unit,
    onImportUri: (android.net.Uri, MediaSourceType?) -> Unit,
    onAddSample: (String, String, MediaSourceType) -> Unit,
    onOpenEditor: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> uri?.let { onImportUri(it, MediaSourceType.VIDEO) } }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> uri?.let { onImportUri(it, MediaSourceType.IMAGE) } }

    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> uri?.let { onImportUri(it, MediaSourceType.AUDIO) } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        StudioTopBar(
            title = "Media Import",
            subtitle = "Zero-permission Photo Picker · Metadata extraction",
            onBack = onBack,
        )
        LazyColumn(
            modifier = Modifier.widthIn(max = 760.dp).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GlassCard(
                        modifier = Modifier.weight(1f).testTag("import_video_button"),
                        onClick = {
                            videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                        },
                        contentPadding = PaddingValues(14.dp),
                    ) {
                        Icon(Icons.Default.VideoLibrary, contentDescription = "Pick Video", tint = ElectricViolet)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Import Video", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Text("MP4 · MOV · WebM", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    }
                    GlassCard(
                        modifier = Modifier.weight(1f).testTag("import_photo_button"),
                        onClick = {
                            imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        contentPadding = PaddingValues(14.dp),
                    ) {
                        Icon(Icons.Default.Image, contentDescription = "Pick Photo", tint = NeonCyan)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Import Photo", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Text("JPG · PNG · WebP", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    }
                }
            }
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth().testTag("import_audio_button"),
                    onClick = { audioPicker.launch(arrayOf("audio/*")) },
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Default.AudioFile, contentDescription = "Pick Audio", tint = StatusWarning)
                        Column {
                            Text("Import Audio Track", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text("MP3 · WAV · AAC · M4A", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        }
                    }
                }
            }
            item {
                Text("Built-In Studio Footage", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                val samples = listOf(
                    Triple("img_sample_cinema", "Coastal Blue Hour", MediaSourceType.SAMPLE_ASSET),
                    Triple("img_sample_cyber", "Neon Alley Rain", MediaSourceType.SAMPLE_ASSET),
                    Triple("img_sample_portrait", "Creator Rim Portrait", MediaSourceType.SAMPLE_ASSET),
                    Triple("img_studio_hero", "Prism Waveform Loop", MediaSourceType.SAMPLE_ASSET),
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(samples) { (key, title, type) ->
                        Column(
                            modifier = Modifier
                                .width(132.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(1.dp, GlassBorder, RoundedCornerShape(14.dp))
                                .clickable { onAddSample(key, title, type) },
                        ) {
                            SampleDrawableImage(key, title, Modifier.fillMaxWidth().aspectRatio(4f / 3f))
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(title, style = MaterialTheme.typography.labelSmall, color = TextPrimary, maxLines = 1, modifier = Modifier.weight(1f))
                                Icon(Icons.Default.Add, contentDescription = "Add", tint = NeonCyan, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
            item {
                Text("Project Media Bin (${assets.size})", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
            }
            items(assets, key = { it.id }) { asset ->
                GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        SampleDrawableImage(
                            drawableKey = asset.fallbackDrawable,
                            contentDescription = asset.title,
                            modifier = Modifier.size(56.dp).clip(RoundedCornerShape(10.dp)),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(asset.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                "${asset.width}x${asset.height} · ${asset.fps} FPS · ${formatTimecode(asset.durationMs, asset.fps)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonCyan,
                            )
                            Text(
                                "${asset.mimeType} · ${MediaMetadataEngine.formatFileSize(asset.fileSizeBytes)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted,
                            )
                        }
                        if (asset.isMissing) {
                            Icon(Icons.Default.WarningAmber, contentDescription = "Missing file", tint = StatusWarning)
                        }
                    }
                }
            }
            item {
                GradientPrimaryButton(
                    text = "Back to Timeline",
                    onClick = onOpenEditor,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
fun ProjectsScreen(
    projects: List<VideoProject>,
    onBack: () -> Unit,
    onOpen: (VideoProject) -> Unit,
    onDuplicate: (VideoProject) -> Unit,
    onDelete: (String) -> Unit,
    onNewProject: () -> Unit,
    onExportJson: (VideoProject) -> Unit,
) {
    BackHandler(onBack = onBack)
    var query by remember { mutableStateOf("") }
    val filtered = remember(projects, query) {
        if (query.isBlank()) projects else projects.filter { it.name.contains(query, ignoreCase = true) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        StudioTopBar(
            title = "Projects",
            subtitle = "${projects.size} saved offline in Room DB",
            onBack = onBack,
            actions = {
                IconButton(onClick = onNewProject, modifier = Modifier.testTag("projects_new_button")) {
                    Icon(Icons.Default.Add, contentDescription = "New Project", tint = NeonCyan)
                }
            },
        )
        LazyColumn(
            modifier = Modifier.widthIn(max = 760.dp).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search projects...") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonCyan,
                        unfocusedBorderColor = GlassBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            items(filtered, key = { it.id }) { proj ->
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onOpen(proj) },
                    contentPadding = PaddingValues(12.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        SampleDrawableImage(
                            drawableKey = proj.primaryDrawable,
                            contentDescription = proj.name,
                            modifier = Modifier.size(64.dp).clip(RoundedCornerShape(12.dp)),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(proj.name, style = MaterialTheme.typography.titleMedium, color = TextPrimary, maxLines = 1)
                            Text(
                                "${proj.aspectPreset.ratioLabel} · ${proj.fps} FPS · ${formatTimecode(proj.totalDurationMs, proj.fps)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonCyan,
                            )
                            Text(
                                "${proj.totalClipCount} clips · ${proj.effects.size} FX · v${proj.schemaVersion}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                        IconButton(onClick = { onExportJson(proj) }) {
                            Icon(Icons.Default.Download, contentDescription = "Export JSON", tint = NeonCyan, modifier = Modifier.size(20.dp))
                        }
                        IconButton(onClick = { onDuplicate(proj) }) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Duplicate", tint = TextMuted, modifier = Modifier.size(20.dp))
                        }
                        IconButton(onClick = { onDelete(proj.id) }) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = StatusError, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }
    }
}
