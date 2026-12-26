package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.model.ColorGradeState
import com.example.model.LutPreset
import com.example.model.VideoProject
import com.example.ui.components.GlassCard
import com.example.ui.components.StudioPreviewStage
import com.example.ui.components.StudioTopBar
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

@Composable
fun ColorGradingScreen(
    project: VideoProject,
    playheadMs: Long,
    onBack: () -> Unit,
    onUpdateGrade: ((ColorGradeState) -> ColorGradeState) -> Unit,
    onApplyLut: (LutPreset) -> Unit,
    onReset: () -> Unit,
) {
    BackHandler(onBack = onBack)
    var showBefore by remember { mutableStateOf(false) }
    var splitWipe by remember { mutableFloatStateOf(0f) }
    val g = project.colorGrade

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        StudioTopBar(
            title = "Color Grading",
            subtitle = "LUT: ${g.lutPreset.label} · Live GPU ColorMatrix",
            onBack = onBack,
            actions = {
                IconButton(onClick = {
                    showBefore = !showBefore
                    if (showBefore) splitWipe = 0f
                }) {
                    Icon(
                        Icons.Default.Compare,
                        contentDescription = "Before/After comparison",
                        tint = if (showBefore || splitWipe > 0.05f) NeonCyan else TextPrimary,
                    )
                }
                IconButton(onClick = {
                    splitWipe = 0f
                    showBefore = false
                    onReset()
                }) {
                    Icon(Icons.Default.Refresh, contentDescription = "Reset grading", tint = TextPrimary)
                }
            },
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .padding(vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            StudioPreviewStage(
                project = project,
                playheadMs = playheadMs,
                isPlaying = false,
                showBeforeOriginal = showBefore,
                beforeSplitFraction = splitWipe,
            )
        }
        LazyColumn(
            modifier = Modifier.widthIn(max = 760.dp).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Before / After Split Wipe", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        Text(if (splitWipe <= 0.01f) "Full Graded" else "${(splitWipe * 100).toInt()}% Raw", style = MaterialTheme.typography.labelSmall, color = NeonCyan)
                    }
                    Slider(
                        value = splitWipe,
                        onValueChange = {
                            showBefore = false
                            splitWipe = it
                        },
                        valueRange = 0f..1f,
                        colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = ElectricViolet),
                    )
                }
            }
            item {
                Text("Cinematic LUT Presets", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(LutPreset.entries) { lut ->
                        FilterChip(
                            selected = g.lutPreset == lut,
                            onClick = { onApplyLut(lut) },
                            label = { Text(lut.label) },
                        )
                    }
                }
            }
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Light & Tone", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    LabeledSlider("Exposure", g.exposure, -1f..1f) { v -> onUpdateGrade { it.copy(exposure = v) } }
                    LabeledSlider("Brightness", g.brightness, -0.5f..0.5f) { v -> onUpdateGrade { it.copy(brightness = v) } }
                    LabeledSlider("Contrast", g.contrast, 0.5f..1.8f) { v -> onUpdateGrade { it.copy(contrast = v) } }
                    LabeledSlider("Highlights", g.highlights, -1f..1f) { v -> onUpdateGrade { it.copy(highlights = v) } }
                    LabeledSlider("Shadows", g.shadows, -1f..1f) { v -> onUpdateGrade { it.copy(shadows = v) } }
                    LabeledSlider("Whites", g.whites, -1f..1f) { v -> onUpdateGrade { it.copy(whites = v) } }
                    LabeledSlider("Blacks", g.blacks, -1f..1f) { v -> onUpdateGrade { it.copy(blacks = v) } }
                }
            }
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Color & Balance", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    LabeledSlider("Saturation", g.saturation, 0f..2f) { v -> onUpdateGrade { it.copy(saturation = v) } }
                    LabeledSlider("Temperature", g.temperature, -1f..1f) { v -> onUpdateGrade { it.copy(temperature = v) } }
                    LabeledSlider("Tint", g.tint, -1f..1f) { v -> onUpdateGrade { it.copy(tint = v) } }
                }
            }
        }
    }
}
