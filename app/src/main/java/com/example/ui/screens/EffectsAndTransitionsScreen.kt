package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.EffectCategory
import com.example.model.EffectPreset
import com.example.model.TransitionType
import com.example.model.VideoProject
import com.example.ui.components.AiSampleNoticeBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.StudioPreviewStage
import com.example.ui.components.StudioTopBar
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.StatusError
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

@Composable
fun EffectsStudioScreen(
    project: VideoProject,
    playheadMs: Long,
    isAiBusy: Boolean,
    aiOutputText: String?,
    onBack: () -> Unit,
    onApplyEffect: (EffectPreset, Float) -> Unit,
    onUpdateIntensity: (String, Float) -> Unit,
    onToggleEffect: (String) -> Unit,
    onRemoveEffect: (String) -> Unit,
    onRunAiRecommend: () -> Unit,
    onRunAiAutoEdit: () -> Unit,
    onClearAiOutput: () -> Unit,
) {
    BackHandler(onBack = onBack)
    var selectedCategory by remember { mutableStateOf(EffectCategory.VISUAL) }
    val presets = remember(selectedCategory) { EffectPreset.entries.filter { it.category == selectedCategory } }
    val activePresetNames = remember(project.effects) {
        project.effects.filter { it.enabled }.map { it.presetName }.toSet()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        StudioTopBar(
            title = "AI & Effects Studio",
            subtitle = "${project.effects.size} active effect layers",
            onBack = onBack,
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .padding(vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            StudioPreviewStage(project = project, playheadMs = playheadMs, isPlaying = true)
        }
        LazyColumn(
            modifier = Modifier.widthIn(max = 760.dp).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { AiSampleNoticeBanner() }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GradientPrimaryButton(
                        text = "AI Suggest FX",
                        onClick = onRunAiRecommend,
                        enabled = !isAiBusy,
                        icon = { Icon(Icons.Default.AutoAwesome, null, tint = TextPrimary, modifier = Modifier.size(18.dp)) },
                        modifier = Modifier.weight(1f),
                        testTag = "ai_suggest_fx_button",
                    )
                    OutlinedButton(
                        onClick = onRunAiAutoEdit,
                        enabled = !isAiBusy,
                        modifier = Modifier.weight(1f).height(50.dp),
                    ) {
                        Text("Auto-Edit Plan", color = NeonCyan)
                    }
                }
            }
            if (isAiBusy) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = NeonCyan, strokeWidth = 2.dp)
                        Text("Generating sample preview...", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    }
                }
            }
            if (!aiOutputText.isNullOrBlank()) {
                item {
                    GlassCard(borderColor = NeonCyan.copy(alpha = 0.5f)) {
                        Text(aiOutputText, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Dismiss",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonCyan,
                            modifier = Modifier.clickable { onClearAiOutput() }.padding(4.dp),
                        )
                    }
                }
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(EffectCategory.entries) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat.label) },
                        )
                    }
                }
            }
            items(presets, key = { it.name }) { preset ->
                val isActive = preset.name in activePresetNames
                GlassCard(
                    modifier = Modifier.fillMaxWidth().testTag("fx_${preset.name.lowercase()}"),
                    borderColor = if (isActive) NeonCyan else GlassBorder,
                    onClick = { onApplyEffect(preset, 0.65f) },
                    contentPadding = PaddingValues(14.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(preset.label, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text(preset.description, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                            if (preset.requiresCloudAi) {
                                Text("Sample preview · Firebase AI Logic required for live segmentation", style = MaterialTheme.typography.labelSmall, color = ElectricViolet)
                            }
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isActive) NeonCyan.copy(alpha = 0.25f) else ElectricViolet.copy(alpha = 0.25f))
                                .border(1.dp, if (isActive) NeonCyan else ElectricViolet, RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                if (isActive) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(12.dp))
                                }
                                Text(if (isActive) "Active" else "Apply", style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                            }
                        }
                    }
                }
            }
            if (project.effects.isNotEmpty()) {
                item {
                    Text("Applied Stack (${project.effects.size})", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                }
                items(project.effects, key = { it.id }) { fx ->
                    GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text(fx.preset.label, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Switch(checked = fx.enabled, onCheckedChange = { onToggleEffect(fx.id) })
                                IconButton(onClick = { onRemoveEffect(fx.id) }) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Remove", tint = StatusError)
                                }
                            }
                        }
                        Text("Intensity ${(fx.intensity * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = NeonCyan)
                        Slider(
                            value = fx.intensity,
                            onValueChange = { onUpdateIntensity(fx.id, it) },
                            colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = ElectricViolet),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TransitionsLibraryScreen(
    project: VideoProject,
    playheadMs: Long,
    onBack: () -> Unit,
    onApplyTransition: (TransitionType, Long) -> Unit,
) {
    BackHandler(onBack = onBack)
    var durationMs by remember { mutableLongStateOf(550L) }
    var selected by remember { mutableStateOf(TransitionType.DISSOLVE) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        StudioTopBar(
            title = "Transitions Library",
            subtitle = "Live preview: ${selected.label} · ${"%.2f".format(durationMs / 1000f)}s",
            onBack = onBack,
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(186.dp)
                .padding(vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            StudioPreviewStage(
                project = project,
                playheadMs = playheadMs,
                isPlaying = false,
                forcedTransitionPreview = selected,
            )
        }
        LazyColumn(
            modifier = Modifier.widthIn(max = 760.dp).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Transition Duration · ${"%.2f".format(durationMs / 1000f)}s", style = MaterialTheme.typography.titleSmall, color = NeonCyan)
                    Slider(
                        value = durationMs.toFloat(),
                        onValueChange = { durationMs = it.toLong() },
                        valueRange = 150f..2000f,
                        colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = ElectricViolet),
                    )
                    GradientPrimaryButton(
                        text = "Apply ${selected.label} to Clip",
                        onClick = { onApplyTransition(selected, durationMs) },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "apply_transition_button",
                    )
                }
            }
            items(TransitionType.entries.chunked(2)) { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    row.forEach { t ->
                        val active = t == selected
                        GlassCard(
                            modifier = Modifier.weight(1f),
                            borderColor = if (active) NeonCyan else GlassBorder,
                            onClick = {
                                selected = t
                                onApplyTransition(t, durationMs)
                            },
                            contentPadding = PaddingValues(14.dp),
                        ) {
                            Text(t.category.uppercase(), style = MaterialTheme.typography.labelSmall, color = ElectricViolet)
                            Spacer(Modifier.height(4.dp))
                            Text(t.label, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        }
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}
