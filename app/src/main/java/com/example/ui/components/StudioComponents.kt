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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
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
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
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
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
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
import com.example.model.TransitionType
import com.example.model.VideoProject
import com.example.ui.theme.CardSurface
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SpaceGroteskFontFamily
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
    onTitleClick: (() -> Unit)? = null,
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
        Column(
            modifier = Modifier
                .weight(1f)
                .then(if (onTitleClick != null) Modifier.clickable(onClick = onTitleClick) else Modifier),
        ) {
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

private val DiamondShape = GenericShape { size, _ ->
    moveTo(size.width / 2f, 0f)
    lineTo(size.width, size.height / 2f)
    lineTo(size.width / 2f, size.height)
    lineTo(0f, size.height / 2f)
    close()
}

private class FractionWidthShape(private val fraction: Float) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        return Outline.Rectangle(Rect(0f, 0f, size.width * fraction.coerceIn(0f, 1f), size.height))
    }
}

/**
 * Live aspect-locked CapCut-style video preview stage.
 * Renders real ExoPlayer for imported device video URIs OR bundled studio media
 * with GPU ColorMatrix grading, Before/After split wipe, live clip transitions,
 * keyframe Ken Burns zoom, PiP Overlay track (V2), Mask shapes, Chroma badge,
 * animated FX overlays, and animated text/subtitle layers.
 */
@Composable
fun StudioPreviewStage(
    project: VideoProject,
    playheadMs: Long,
    isPlaying: Boolean,
    showBeforeOriginal: Boolean = false,
    beforeSplitFraction: Float = 0f,
    forcedTransitionPreview: TransitionType? = null,
    modifier: Modifier = Modifier,
) {
    val activeTrack = project.tracks.firstOrNull { it.type == TrackType.VIDEO && it.visible }
    val activeClip: TimelineClip? = remember(activeTrack, playheadMs) {
        activeTrack?.clips?.sortedBy { it.startMs }?.firstOrNull {
            playheadMs in it.startMs..(it.startMs + it.effectiveDurationMs)
        } ?: activeTrack?.clips?.sortedBy { it.startMs }?.firstOrNull()
    }
    val overlayTrack = project.tracks.firstOrNull { it.type == TrackType.OVERLAY && it.visible }
    val activeOverlay: TimelineClip? = remember(overlayTrack, playheadMs) {
        overlayTrack?.clips?.firstOrNull { playheadMs in it.startMs..(it.startMs + it.effectiveDurationMs) }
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
        animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing), RepeatMode.Restart),
        label = "fx_phase",
    )

    // Real clip progress & transition animation factor (0 = start of clip, 1 = transition complete)
    val clipProgress = remember(activeClip, playheadMs) {
        if (activeClip == null) 0f
        else ((playheadMs - activeClip.startMs).toFloat() / activeClip.effectiveDurationMs.coerceAtLeast(1L)).coerceIn(0f, 1f)
    }
    val transitionType = forcedTransitionPreview ?: activeClip?.transitionIn ?: TransitionType.NONE
    val tProgress = remember(activeClip, playheadMs, forcedTransitionPreview, animPhase) {
        if (forcedTransitionPreview != null) {
            (animPhase * 1.4f).coerceIn(0f, 1f)
        } else if (activeClip == null || transitionType == TransitionType.NONE) {
            1f
        } else {
            val elapsed = (playheadMs - activeClip.startMs).coerceAtLeast(0L)
            (elapsed.toFloat() / activeClip.transitionDurationMs.coerceAtLeast(150L)).coerceIn(0f, 1f)
        }
    }

    val maskShape: Shape = when (activeClip?.maskShape) {
        MaskShape.CIRCLE -> CircleShape
        MaskShape.ROUNDED -> RoundedCornerShape(32.dp)
        MaskShape.DIAMOND -> DiamondShape
        MaskShape.SPLIT -> FractionWidthShape(0.65f)
        else -> RoundedCornerShape(16.dp)
    }

    val hasSoftBlurFx = activeEffects.any { it.preset == EffectPreset.BLUR && it.intensity > 0.1f }
    val blurAmount = if (hasSoftBlurFx) {
        (activeEffects.first { it.preset == EffectPreset.BLUR }.intensity * 8f).dp
    } else if (transitionType == TransitionType.BLUR && tProgress < 1f) {
        ((1f - tProgress) * 14f).dp
    } else 0.dp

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
            val keyframeZoom = if (activeClip != null) {
                1f + (activeClip.keyframeZoomEnd - 1f) * clipProgress
            } else 1f

            val clipTransformMod = Modifier
                .fillMaxSize()
                .clip(maskShape)
                .then(if (blurAmount > 0.dp) Modifier.blur(blurAmount) else Modifier)
                .graphicsLayer {
                    val baseScale = (activeClip?.scale ?: 1f) * keyframeZoom
                    val transInv = (1f - tProgress).coerceIn(0f, 1f)
                    val extraScale = when (transitionType) {
                        TransitionType.ZOOM -> 1f + transInv * 0.45f
                        TransitionType.PULL -> 1f - transInv * 0.25f
                        else -> 1f
                    }
                    scaleX = baseScale * extraScale * (if (activeClip?.flipH == true) -1f else 1f)
                    scaleY = baseScale * extraScale * (if (activeClip?.flipV == true) -1f else 1f)
                    rotationZ = (activeClip?.rotationDeg ?: 0f) + when (transitionType) {
                        TransitionType.SPIN -> transInv * 120f
                        else -> 0f
                    }
                    rotationY = when (transitionType) {
                        TransitionType.CUBE_3D -> transInv * 75f
                        else -> 0f
                    }
                    translationX = (activeClip?.panX ?: 0f) * size.width * 0.25f + when (transitionType) {
                        TransitionType.SLIDE, TransitionType.PUSH -> transInv * size.width * 0.65f
                        TransitionType.SWIPE, TransitionType.WHIP_PAN -> -transInv * size.width * 0.7f
                        else -> 0f
                    }
                    translationY = (activeClip?.panY ?: 0f) * size.height * 0.25f
                    val transAlpha = when (transitionType) {
                        TransitionType.FADE, TransitionType.DISSOLVE -> tProgress.coerceIn(0.05f, 1f)
                        else -> 1f
                    }
                    alpha = (activeClip?.opacity ?: 1f) * transAlpha
                }

            // Main Video / Image Layer (Graded)
            RenderClipMedia(
                clip = activeClip,
                colorFilter = colorMatrix,
                isPlaying = isPlaying,
                playheadMs = playheadMs,
                muted = activeTrack?.muted == true,
                modifier = clipTransformMod,
            )

            // CapCut Before/After Split Wipe (when beforeSplitFraction > 0f)
            if (beforeSplitFraction > 0.01f && !showBeforeOriginal) {
                Box(modifier = Modifier.fillMaxSize().clip(FractionWidthShape(beforeSplitFraction))) {
                    RenderClipMedia(
                        clip = activeClip,
                        colorFilter = null,
                        isPlaying = false,
                        playheadMs = playheadMs,
                        muted = true,
                        modifier = clipTransformMod,
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth()
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val x = size.width * beforeSplitFraction.coerceIn(0.05f, 0.95f)
                        drawLine(NeonCyan, Offset(x, 0f), Offset(x, size.height), strokeWidth = 4f)
                        drawCircle(NeonCyan, radius = 14f, center = Offset(x, size.height / 2f))
                    }
                }
            }

            // Flash / Glitch / RGB Transition flash overlay during transition start
            if (tProgress < 0.98f && transitionType != TransitionType.NONE) {
                val inv = 1f - tProgress
                when (transitionType) {
                    TransitionType.FLASH -> Box(Modifier.fillMaxSize().background(Color.White.copy(alpha = inv * 0.85f)))
                    TransitionType.GLITCH, TransitionType.RGB_SPLIT -> {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            for (i in 0..5) {
                                val y = ((i * 0.17f + tProgress) % 1f) * size.height
                                drawRect(
                                    color = (if (i % 2 == 0) NeonCyan else Color(0xFFFF2E63)).copy(alpha = inv * 0.45f),
                                    topLeft = Offset(0f, y),
                                    size = Size(size.width, 14f),
                                    blendMode = BlendMode.Screen,
                                )
                            }
                        }
                    }
                    else -> {}
                }
            }

            // Live animated GPU-style FX Canvas overlay
            if (!showBeforeOriginal && activeEffects.isNotEmpty()) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    activeEffects.forEach { fx ->
                        val k = fx.intensity.coerceIn(0f, 1f)
                        when (fx.preset) {
                            EffectPreset.NEON_GLOW, EffectPreset.AI_ENHANCE, EffectPreset.FACE_GLOW -> {
                                drawRect(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            ElectricViolet.copy(alpha = 0.24f * k),
                                            NeonCyan.copy(alpha = 0.16f * k),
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
                                            .copy(alpha = 0.28f * k),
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
                                        color = Color.Black.copy(alpha = 0.26f * k),
                                        start = Offset(0f, y),
                                        end = Offset(size.width, y),
                                        strokeWidth = 2f,
                                    )
                                    y += lineStep
                                }
                            }
                            EffectPreset.FILM_GRAIN -> {
                                for (i in 0 until 48) {
                                    val fxX = ((i * 73f + animPhase * 310f) % 100f) / 100f * size.width
                                    val fxY = ((i * 41f + animPhase * 210f) % 100f) / 100f * size.height
                                    drawCircle(
                                        color = Color.White.copy(alpha = 0.22f * k),
                                        radius = 1.6f,
                                        center = Offset(fxX, fxY),
                                    )
                                }
                            }
                            EffectPreset.PIXELATE -> {
                                val cell = (16f + k * 24f)
                                var px = 0f
                                while (px < size.width) {
                                    var py = 0f
                                    while (py < size.height) {
                                        drawRect(
                                            color = Color.White.copy(alpha = 0.05f * k),
                                            topLeft = Offset(px, py),
                                            size = Size(cell - 2f, cell - 2f),
                                            style = Stroke(width = 1f),
                                        )
                                        py += cell
                                    }
                                    px += cell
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
                                    color = NeonCyan.copy(alpha = 0.38f * k),
                                    style = Stroke(width = 3f, cap = StrokeCap.Round),
                                )
                            }
                            EffectPreset.PARTICLES -> {
                                for (i in 0 until 20) {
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
                                        listOf(Color.Transparent, ElectricViolet.copy(alpha = 0.14f * k))
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Picture-in-Picture Overlay Track (V2)
            if (activeOverlay != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 34.dp, end = 10.dp)
                        .size(width = 82.dp, height = 108.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(2.dp, NeonCyan, RoundedCornerShape(12.dp)),
                ) {
                    SampleDrawableImage(
                        drawableKey = activeOverlay.fallbackDrawable,
                        contentDescription = activeOverlay.title,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Text(
                        "PiP",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextPrimary,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(4.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color.Black.copy(alpha = 0.65f))
                            .padding(horizontal = 4.dp, vertical = 1.dp),
                    )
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

            // Active text / subtitle overlays with real animations & fonts
            activeTexts.forEach { layer ->
                val textAge = ((playheadMs - layer.startMs).toFloat() / 650f).coerceIn(0f, 1f)
                val fontFam = when (layer.fontName) {
                    "JetBrains Mono" -> JetBrainsMonoFontFamily
                    "Inter" -> InterFontFamily
                    else -> SpaceGroteskFontFamily
                }
                val displayedText = if (layer.animation == TextAnimation.TYPEWRITER) {
                    val count = (layer.text.length * textAge).toInt().coerceAtLeast(1)
                    layer.text.take(count)
                } else layer.text
                val textAlpha = when (layer.animation) {
                    TextAnimation.FADE_IN -> textAge
                    TextAnimation.NEON_PULSE -> 0.78f + 0.22f * cos(animPhase * 2f * PI).toFloat()
                    else -> 1f
                }
                val textScale = if (layer.animation == TextAnimation.POP_SCALE) (0.7f + 0.3f * textAge) else 1f
                val textOffsetY = if (layer.animation == TextAnimation.SLIDE_UP) ((1f - textAge) * 18f).dp else 0.dp

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    contentAlignment = when {
                        layer.posY < 0.35f -> Alignment.TopCenter
                        layer.posY > 0.65f -> Alignment.BottomCenter
                        else -> Alignment.Center
                    },
                ) {
                    Text(
                        text = displayedText,
                        fontFamily = fontFam,
                        color = Color(layer.colorHex),
                        fontSize = (layer.fontSizeSp * 0.72f).coerceIn(11f, 24f).sp,
                        fontWeight = if (layer.isSubtitle) FontWeight.Medium else FontWeight.Bold,
                        letterSpacing = layer.letterSpacing.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .offset(y = textOffsetY)
                            .graphicsLayer {
                                scaleX = textScale
                                scaleY = textScale
                            }
                            .alpha(textAlpha)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (layer.isSubtitle) Color.Black.copy(alpha = 0.72f)
                                else Color.Transparent
                            )
                            .padding(horizontal = 10.dp, vertical = if (layer.isSubtitle) 4.dp else 0.dp),
                    )
                }
            }

            // Corner HUD badges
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
                    text = if (showBeforeOriginal) "BEFORE · RAW"
                    else if (activeClip?.reversed == true) "REV · ${project.aspectPreset.ratioLabel}"
                    else "${project.aspectPreset.ratioLabel} · ${project.fps} FPS",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextPrimary,
                )
            }

            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (activeClip?.chromaKeyEnabled == true) {
                    Text(
                        "KEY",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextPrimary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF10B981).copy(alpha = 0.8f))
                            .padding(horizontal = 6.dp, vertical = 3.dp),
                    )
                }
                if (activeEffects.isNotEmpty() && !showBeforeOriginal) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(ElectricViolet.copy(alpha = 0.78f))
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = TextPrimary,
                            modifier = Modifier.size(12.dp),
                        )
                        Text("${activeEffects.size} FX", style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                    }
                }
            }
        }
    }
}

@Composable
private fun RenderClipMedia(
    clip: TimelineClip?,
    colorFilter: ColorFilter?,
    isPlaying: Boolean,
    playheadMs: Long,
    muted: Boolean,
    modifier: Modifier,
) {
    if (clip != null && clip.uriString.isNotBlank() && clip.sourceType == MediaSourceType.VIDEO) {
        RealVideoPlayerBox(
            uriString = clip.uriString,
            isPlaying = isPlaying,
            playheadMs = (playheadMs - clip.startMs + clip.trimStartMs).coerceAtLeast(0L),
            speed = clip.speed,
            muted = muted || clip.volume <= 0.01f,
            volume = clip.volume,
            modifier = modifier,
        )
    } else if (clip != null && clip.uriString.isNotBlank() && clip.sourceType == MediaSourceType.IMAGE) {
        AsyncImage(
            model = Uri.parse(clip.uriString),
            contentDescription = clip.title,
            colorFilter = colorFilter,
            contentScale = ContentScale.Crop,
            modifier = modifier,
        )
    } else {
        SampleDrawableImage(
            drawableKey = clip?.fallbackDrawable ?: "img_sample_cinema",
            contentDescription = clip?.title ?: "Preview frame",
            colorFilter = colorFilter,
            modifier = modifier,
        )
    }
}

@Composable
private fun RealVideoPlayerBox(
    uriString: String,
    isPlaying: Boolean,
    playheadMs: Long,
    speed: Float,
    muted: Boolean,
    volume: Float,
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
    LaunchedEffect(isPlaying, muted, volume, speed) {
        player.volume = if (muted) 0f else volume.coerceIn(0f, 1f)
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
