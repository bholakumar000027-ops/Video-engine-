package com.example.ui.screens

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MovieCreation
import androidx.compose.material.icons.filled.Output
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Title
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AspectRatioPreset
import com.example.model.VideoProject
import com.example.model.formatTimecode
import com.example.ui.components.BrandApertureLogo
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.SampleDrawableImage
import com.example.ui.theme.CardSurface
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.StudioBg
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TrackEffectColor
import com.example.ui.theme.TrackTextColor
import com.example.viewmodel.AppScreen

@Composable
fun HomeDashboardScreen(
    projects: List<VideoProject>,
    onNavigate: (AppScreen) -> Unit,
    onOpenProject: (VideoProject) -> Unit,
    onQuickCreate: (AspectRatioPreset) -> Unit,
) {
    Scaffold(
        containerColor = ObsidianBg,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onNavigate(AppScreen.NewProject) },
                containerColor = ElectricViolet,
                contentColor = TextPrimary,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .navigationBarsPadding()
                    .testTag("home_new_project_fab"),
            ) {
                Icon(Icons.Default.Add, contentDescription = "New Project")
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(listOf(StudioBg, ObsidianBg, ObsidianBg))
                )
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxSize()
                    .statusBarsPadding(),
                contentPadding = PaddingValues(bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                // Header
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        BrandApertureLogo(size = 40.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "VIDEO ENGINE AI",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary,
                            )
                            Text(
                                text = "LOCAL STUDIO · READY",
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonCyan,
                            )
                        }
                        IconButton(
                            onClick = { onNavigate(AppScreen.AccountCloud) },
                            modifier = Modifier.testTag("home_account_button"),
                        ) {
                            Icon(
                                Icons.Default.CloudOff,
                                contentDescription = "Account & Cloud Sync Status",
                                tint = TextMuted,
                            )
                        }
                        IconButton(
                            onClick = { onNavigate(AppScreen.Settings) },
                            modifier = Modifier.testTag("home_settings_button"),
                        ) {
                            Icon(
                                Icons.Default.Settings,
                                contentDescription = "Settings",
                                tint = TextPrimary,
                            )
                        }
                    }
                }

                // Hero Studio Banner
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .aspectRatio(16f / 9f)
                            .clip(RoundedCornerShape(24.dp))
                            .border(1.dp, GlassBorder, RoundedCornerShape(24.dp))
                            .clickable { onNavigate(AppScreen.NewProject) }
                            .testTag("home_hero_card"),
                    ) {
                        SampleDrawableImage(
                            drawableKey = "img_studio_hero",
                            contentDescription = "Video Engine AI Studio",
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(ObsidianBg.copy(alpha = 0.88f), ObsidianBg.copy(alpha = 0.25f))
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(ElectricViolet.copy(alpha = 0.28f))
                                    .border(1.dp, ElectricViolet.copy(alpha = 0.6f), RoundedCornerShape(50))
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Box(Modifier.size(6.dp).clip(CircleShape).background(NeonCyan))
                                Text("HYBRID ENGINE v1.0", style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                            }
                            Column {
                                Text(
                                    text = "Cut like cinema.\nRender anywhere.",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = TextPrimary,
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                GradientPrimaryButton(
                                    text = "New Project",
                                    onClick = { onNavigate(AppScreen.NewProject) },
                                    icon = {
                                        Icon(
                                            Icons.Default.Add,
                                            contentDescription = null,
                                            tint = TextPrimary,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    },
                                    modifier = Modifier.widthIn(min = 160.dp),
                                    testTag = "home_create_button",
                                )
                            }
                        }
                    }
                }

                // Aspect Presets
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Start by Format",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            items(AspectRatioPreset.entries.take(5)) { preset ->
                                GlassCard(
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                                    onClick = { onQuickCreate(preset) },
                                    modifier = Modifier.testTag("preset_${preset.name.lowercase()}"),
                                ) {
                                    Text(preset.ratioLabel, style = MaterialTheme.typography.titleLarge, color = NeonCyan)
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(preset.label, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                }
                            }
                        }
                    }
                }

                // Studio Quick Tools Grid
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text("Studio Modules", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            QuickToolTile(
                                title = "AI Effects",
                                subtitle = "FX & Transitions",
                                icon = Icons.Default.AutoAwesome,
                                accent = ElectricViolet,
                                modifier = Modifier.weight(1f),
                                onClick = { onNavigate(AppScreen.EffectsStudio) },
                            )
                            QuickToolTile(
                                title = "Color Lab",
                                subtitle = "LUTs & 10-Band",
                                icon = Icons.Default.ColorLens,
                                accent = NeonCyan,
                                modifier = Modifier.weight(1f),
                                onClick = { onNavigate(AppScreen.ColorGrading) },
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            QuickToolTile(
                                title = "Audio Lab",
                                subtitle = "Voice-Over & EQ",
                                icon = Icons.Default.GraphicEq,
                                accent = TrackEffectColor,
                                modifier = Modifier.weight(1f),
                                onClick = { onNavigate(AppScreen.AudioStudio) },
                            )
                            QuickToolTile(
                                title = "Text & Subs",
                                subtitle = "Captions & Titles",
                                icon = Icons.Default.Title,
                                accent = TrackTextColor,
                                modifier = Modifier.weight(1f),
                                onClick = { onNavigate(AppScreen.TextStudio) },
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            QuickToolTile(
                                title = "Import Media",
                                subtitle = "Photo Picker",
                                icon = Icons.Default.MovieCreation,
                                accent = Color(0xFF10B981),
                                modifier = Modifier.weight(1f),
                                onClick = { onNavigate(AppScreen.MediaImport) },
                            )
                            QuickToolTile(
                                title = "Export Hub",
                                subtitle = "Media3 MP4",
                                icon = Icons.Default.Output,
                                accent = Color(0xFF6366F1),
                                modifier = Modifier.weight(1f),
                                onClick = { onNavigate(AppScreen.ExportStudio) },
                            )
                        }
                    }
                }

                // Recent Projects
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Recent Projects", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onNavigate(AppScreen.Projects) }
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(Icons.Default.FolderOpen, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(16.dp))
                                Text("Manage (${projects.size})", style = MaterialTheme.typography.bodySmall, color = NeonCyan)
                            }
                        }

                        if (projects.isEmpty()) {
                            GlassCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                                Text("No saved projects yet. Tap New Project to start editing.", color = TextMuted)
                            }
                        } else {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                items(projects, key = { it.id }) { proj ->
                                    ProjectCarouselCard(
                                        project = proj,
                                        onClick = { onOpenProject(proj) },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickToolTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    GlassCard(
        modifier = modifier.testTag("tool_${title.lowercase().replace(" ", "_")}"),
        onClick = onClick,
        contentPadding = PaddingValues(14.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(22.dp))
            }
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall, color = TextPrimary, maxLines = 1)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextMuted, maxLines = 1)
            }
        }
    }
}

@Composable
private fun ProjectCarouselCard(
    project: VideoProject,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .width(190.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(CardSurface)
            .border(1.dp, GlassBorder, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("project_card_${project.id}"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 10f),
        ) {
            SampleDrawableImage(
                drawableKey = project.primaryDrawable,
                contentDescription = project.name,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(ObsidianBg.copy(alpha = 0.78f))
                    .padding(horizontal = 6.dp, vertical = 2.dp),
            ) {
                Text(
                    text = formatTimecode(project.totalDurationMs, project.fps),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextPrimary,
                )
            }
        }
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = project.name,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = "${project.aspectPreset.ratioLabel} · ${project.fps} FPS · ${project.totalClipCount} clips",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
            )
        }
    }
}
