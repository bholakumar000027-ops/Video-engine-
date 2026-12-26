package com.example.ui.components

import android.net.Uri
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.example.engine.MediaMetadataEngine
import com.example.engine.buildGradingColorMatrix
import com.example.model.EffectPreset
import com.example.model.MaskShape
import com.example.model.MediaSourceType
import com.example.model.TextAnimation
import com.example.model.TimelineClip
import com.example.model.TrackType
import com.example.model.VideoProject
import com.example.ui.theme.CardSurface
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StudioBg
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 18.dp,
    borderColor: Color = GlassBorder,
    containerColor: Color = CardSurface.copy(alpha = 0.92f),
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        modifier = modifier
            .clip(shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = shape,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

@Composable
fun GradientPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: @Composable (() -> Unit)? = null,
    testTag: String = "gradient_primary_button",
) {
    val brush = if (enabled) {
        Brush.horizontalGradient(listOf(ElectricViolet, NeonCyan))
    } else {
        Brush.horizontalGradient(listOf(Color(0xFF34344C), Color(0xFF28283B)))
    }
    Box(
        modifier = modifier
            .height(50.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(brush)
            .then(if (enabled) Modifier.clickable(onClick = onClick) else Modifier)
            .testTag(testTag)
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            icon?.invoke()
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = if (enabled) TextPrimary else TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun StudioTopBar(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    actions: @Composable () -> Unit = {},
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(StudioBg.copy(alpha = 0.94f))
            .statusBarsPadding()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("topbar_back_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = TextPrimary,
                )
            }
        } else {
            Spacer(modifier = Modifier.width(8.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        actions()
    }
}

@Composable
fun SampleDrawableImage(
    drawableKey: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    colorFilter: ColorFilter? = null,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val resId = remember(drawableKey) { MediaMetadataEngine.resolveDrawableRes(drawableKey) }
    val previewPainter = if (LocalInspectionMode.current) painterResource(resId) else null
    AsyncImage(
        model = resId,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        colorFilter = colorFilter,
        contentScale = contentScale,
        modifier = modifier,
    )
}

@Composable
fun AiSampleNoticeBanner(
    text: String = "Sample AI preview · Connect Firebase AI Logic for live cloud Gemini AI",
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(StatusWarning.copy(alpha = 0.14f))
            .border(1.dp, StatusWarning.copy(alpha = 0.38f), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = Icons.Default.Info,
            contentDescription = "Notice",
            tint = StatusWarning,
            modifier = Modifier.size(18.dp),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = TextPrimary.copy(alpha = 0.92f),
        )
    }
}

@Composable
fun BrandApertureLogo(modifier: Modifier = Modifier, size: Dp = 44.dp) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.28f))
            .background(
                Brush.linearGradient(listOf(ElectricViolet.copy(alpha = 0.25f), NeonCyan.copy(alpha = 0.2f)))
            )
            .border(
                1.dp,
                Brush.linearGradient(listOf(ElectricViolet, NeonCyan)),
                RoundedCornerShape(size * 0.28f),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(size * 0.6f)) {
            val w = this.size.width
            val h = this.size.height
            drawCircle(
                brush = Brush.sweepGradient(listOf(ElectricViolet, NeonCyan, ElectricViolet)),
                radius = w * 0.44f,
                style = Stroke(width = w * 0.09f),
            )
            val play = Path().apply {
                moveTo(w * 0.38f, h * 0.26f)
                lineTo(w * 0.76f, h * 0.5f)
                lineTo(w * 0.38f, h * 0.74f)
                close()
            }
            drawPath(
                path = play,
                brush = Brush.linearGradient(listOf(ElectricViolet, NeonCyan)),
            )
        }
    }
}

/**
 * Live aspect-locked video preview stage.
 * Renders real ExoPlayer for imported device video URIs, OR bundled studio media
 * with real GPU ColorMatrix color grading, animated visual FX Canvas overlays,
 * clip transforms, masking, and active text/subtitle layers.
 */
@Composable
fun StudioPreviewStage(
    project: VideoProject,
    playheadMs: Long,
    isPlaying: Boolean,
    showBeforeOriginal: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val activeTrack = project.tracks.firstOrNull { it.type == TrackType.VIDEO && it.visible }
    val activeClip: TimelineClip? = remember(activeTrack, playheadMs) {
        activeTrack?.clips?.firstOrNull { playheadMs in it.startMs..(it.startMs + it.effectiveDurationMs) }
            ?: activeTrack?.clips?.firstOrNull()
    }
    val activeEffects = remember(project.effects, playheadMs) {
        project.effects.filter { it.enabled && playheadMs in it.startMs..(it.startMs + it.durationMs) }
    }
    val activeTexts = remember(project.textLayers, playheadMs) {
        project.textLayers.filter { playheadMs in it.startMs..(it.startMs + it.durationMs) }
    }

    val colorMatrix = remember(project.colorGrade, showBeforeOriginal) {
        if (showBeforeOriginal) null else ColorFilter.colorMatrix(buildGradingColorMatrix(project.colorGrade))
    }

    val ratio = (project.canvasWidth.toFloat() / project.canvasHeight.coerceAtLeast(1).toFloat())
        .coerceIn(0.5f, 2.2f)

    val infinite = rememberInfiniteTransition(label = "fx_anim")
    val animPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "fx_phase",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .aspectRatio(ratio)
                .clip(RoundedCornerShape(16.dp))
                .background(ObsidianBg)
                .border(1.dp, GlassBorder, RoundedCornerShape(16.dp)),
        ) {
            val clipModifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val s = activeClip?.scale ?: 1f
                    scaleX = s * (if (activeClip?.flipH == true) -1f else 1f)
                    scaleY = s * (if (activeClip?.flipV == true) -1f else 1f)
                    rotationZ = activeClip?.rotationDeg ?: 0f
                    translationX = (activeClip?.panX ?: 0f) * size.width * 0.25f
                    translationY = (activeClip?.panY ?: 0f) * size.height * 0.25f
                    alpha = activeClip?.opacity ?: 1f
                }

            if (activeClip != null && activeClip.uriString.isNotBlank() && activeClip.sourceType == MediaSourceType.VIDEO) {
                RealVideoPlayerBox(
                    uriString = activeClip.uriString,
                    isPlaying = isPlaying,
                    playheadMs = (playheadMs - activeClip.startMs + activeClip.trimStartMs).coerceAtLeast(0L),
                    speed = activeClip.speed,
                    muted = activeTrack?.muted == true,
                    modifier = clipModifier,
                )
            } else if (activeClip != null && activeClip.uriString.isNotBlank() && activeClip.sourceType == MediaSourceType.IMAGE) {
                AsyncImage(
                    model = Uri.parse(activeClip.uriString),
                    contentDescription = activeClip.title,
                    colorFilter = colorMatrix,
                    contentScale = ContentScale.Crop,
                    modifier = clipModifier,
                )
            } else {
                SampleDrawableImage(
                    drawableKey = activeClip?.fallbackDrawable ?: "img_sample_cinema",
                    contentDescription = activeClip?.title ?: "Preview frame",
                    colorFilter = colorMatrix,
                    modifier = clipModifier,
                )
            }

            // Live animated GPU-style FX Canvas overlay
            if (!showBeforeOriginal && activeEffects.isNotEmpty()) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    activeEffects.forEach { fx ->
                        val k = fx.intensity.coerceIn(0f, 1f)
                        when (fx.preset) {
                            EffectPreset.NEON_GLOW, EffectPreset.AI_ENHANCE -> {
                                drawRect(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            ElectricViolet.copy(alpha = 0.22f * k),
                                            NeonCyan.copy(alpha = 0.14f * k),
                                            Color.Transparent,
                                        ),
                                        center = Offset(size.width * (0.3f + 0.4f * animPhase), size.height * 0.45f),
                                        radius = size.maxDimension * 0.72f,
                                    ),
                                    blendMode = BlendMode.Screen,
                                )
                            }
                            EffectPreset.LIGHT_LEAKS, EffectPreset.LENS_FLARE -> {
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            Color(0xFFFFB56B).copy(alpha = 0.42f * k),
                                            Color(0xFFFF5E7E).copy(alpha = 0.18f * k),
                                            Color.Transparent,
                                        ),
                                        center = Offset(size.width * (0.15f + animPhase * 0.7f), size.height * 0.22f),
                                        radius = size.width * 0.55f,
                                    ),
                                    blendMode = BlendMode.Screen,
                                )
                            }
                            EffectPreset.GLITCH, EffectPreset.RGB_SPLIT, EffectPreset.CHROMATIC -> {
                                val bands = (3 + (k * 5).toInt())
                                for (i in 0 until bands) {
                                    val y = ((i * 0.19f + animPhase) % 1f) * size.height
                                    val h = 4f + k * 14f
                                    drawRect(
                                        color = (if (i % 2 == 0) NeonCyan else Color(0xFFFF3366))
                                            .copy(alpha = 0.25f * k),
                                        topLeft = Offset(0f, y),
                                        size = Size(size.width, h),
                                        blendMode = BlendMode.Screen,
                                    )
                                }
                            }
                            EffectPreset.VHS -> {
                                val lineStep = 14f
                                var y = (animPhase * lineStep)
                                while (y < size.height) {
                                    drawLine(
                                        color = Color.Black.copy(alpha = 0.24f * k),
                                        start = Offset(0f, y),
                                        end = Offset(size.width, y),
                                        strokeWidth = 2f,
                                    )
                                    y += lineStep
                                }
                            }
                            EffectPreset.FILM_GRAIN -> {
                                val dots = 42
                                for (i in 0 until dots) {
                                    val fxX = ((i * 73f + animPhase * 310f) % 100f) / 100f * size.width
                                    val fxY = ((i * 41f + animPhase * 210f) % 100f) / 100f * size.height
                                    drawCircle(
                                        color = Color.White.copy(alpha = 0.2f * k),
                                        radius = 1.6f,
                                        center = Offset(fxX, fxY),
                                    )
                                }
                            }
                            EffectPreset.LIQUID_RIPPLE, EffectPreset.WAVE_DISTORT, EffectPreset.FACE_RIPPLE, EffectPreset.BODY_WAVE -> {
                                val wavePath = Path()
                                val amp = 10f + k * 18f
                                val baseY = size.height * (0.25f + 0.5f * animPhase)
                                wavePath.moveTo(0f, baseY)
                                var x = 0f
                                while (x <= size.width) {
                                    val angle = (x / size.width * 4f * PI + animPhase * 2f * PI)
                                    wavePath.lineTo(x, baseY + sin(angle).toFloat() * amp)
                                    x += 18f
                                }
                                drawPath(
                                    path = wavePath,
                                    color = NeonCyan.copy(alpha = 0.35f * k),
                                    style = Stroke(width = 3f, cap = StrokeCap.Round),
                                )
                            }
                            EffectPreset.PARTICLES -> {
                                for (i in 0 until 18) {
                                    val px = ((i * 0.137f + sin(animPhase * 2f * PI + i).toFloat() * 0.04f + 1f) % 1f) * size.width
                                    val py = ((1f - (animPhase + i * 0.09f) % 1f)) * size.height
                                    drawCircle(
                                        color = (if (i % 2 == 0) ElectricViolet else NeonCyan).copy(alpha = 0.55f * k),
                                        radius = 2f + (i % 3) * 1.5f,
                                        center = Offset(px, py),
                                    )
                                }
                            }
                            EffectPreset.FACE_FRAME, EffectPreset.BODY_OUTLINE -> {
                                val boxW = size.width * 0.42f
                                val boxH = size.height * 0.52f
                                drawRoundRect(
                                    color = NeonCyan.copy(alpha = 0.72f * k),
                                    topLeft = Offset((size.width - boxW) / 2f, (size.height - boxH) / 2f),
                                    size = Size(boxW, boxH),
                                    cornerRadius = CornerRadius(18f, 18f),
                                    style = Stroke(width = 3f),
                                )
                            }
                            else -> {
                                drawRect(
                                    brush = Brush.verticalGradient(
                                        listOf(
                                            Color.Transparent,
                                            ElectricViolet.copy(alpha = 0.14f * k),
                                        )
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Mask cinema bars
            if (activeClip?.maskShape == MaskShape.CINEMA_BARS) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(Modifier.fillMaxWidth().weight(0.14f).background(Color.Black))
                    Spacer(Modifier.weight(0.72f))
                    Box(Modifier.fillMaxWidth().weight(0.14f).background(Color.Black))
                }
            }

            // Active text / subtitle overlays
            activeTexts.forEach { layer ->
                val pulse = if (layer.animation == TextAnimation.NEON_PULSE) {
                    0.82f + 0.18f * cos(animPhase * 2f * PI).toFloat()
                } else 1f
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    contentAlignment = if (layer.posY > 0.7f) Alignment.BottomCenter else Alignment.Center,
                ) {
                    Text(
                        text = layer.text,
                        color = Color(layer.colorHex),
                        fontSize = (layer.fontSizeSp * 0.72f).coerceIn(11f, 24f).sp,
                        fontWeight = if (layer.isSubtitle) FontWeight.Medium else FontWeight.Bold,
                        letterSpacing = layer.letterSpacing.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .alpha(pulse)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (layer.isSubtitle) Color.Black.copy(alpha = 0.65f)
                                else Color.Transparent
                            )
                            .padding(horizontal = 10.dp, vertical = if (layer.isSubtitle) 4.dp else 0.dp),
                    )
                }
            }

            // Corner HUD badge
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.Black.copy(alpha = 0.62f))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(if (showBeforeOriginal) StatusWarning else NeonCyan)
                )
                Text(
                    text = if (showBeforeOriginal) "BEFORE · RAW" else "${project.aspectPreset.ratioLabel} · ${project.fps} FPS",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextPrimary,
                )
            }

            if (activeEffects.isNotEmpty() && !showBeforeOriginal) {
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(ElectricViolet.copy(alpha = 0.75f))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = TextPrimary,
                        modifier = Modifier.size(12.dp),
                    )
                    Text(
                        text = "${activeEffects.size} FX",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextPrimary,
                    )
                }
            }
        }
    }
}

@Composable
private fun RealVideoPlayerBox(
    uriString: String,
    isPlaying: Boolean,
    playheadMs: Long,
    speed: Float,
    muted: Boolean,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val player = remember(uriString) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(Uri.parse(uriString)))
            repeatMode = ExoPlayer.REPEAT_MODE_ALL
            prepare()
        }
    }
    LaunchedEffect(isPlaying, muted, speed) {
        player.volume = if (muted) 0f else 1f
        player.setPlaybackSpeed(speed.coerceIn(0.25f, 4f))
        player.playWhenReady = isPlaying
    }
    LaunchedEffect(playheadMs) {
        if (!isPlaying && kotlin.math.abs(player.currentPosition - playheadMs) > 200L) {
            player.seekTo(playheadMs)
        }
    }
    DisposableEffect(player) {
        onDispose { player.release() }
    }
    AndroidView(
        factory = { ctx ->
            PlayerView(ctx).apply {
                useController = false
                this.player = player
            }
        },
        update = { it.player = player },
        modifier = modifier,
    )
}
