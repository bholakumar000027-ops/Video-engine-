package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.components.BrandApertureLogo
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.SampleDrawableImage
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.StudioBg
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val scale = remember { Animatable(0.75f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        scale.animateTo(1f, tween(650, easing = FastOutSlowInEasing))
        alpha.animateTo(1f, tween(450))
        delay(850L)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(ElectricViolet.copy(alpha = 0.28f), ObsidianBg),
                    radius = 900f,
                )
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .scale(scale.value)
                .alpha(alpha.value.coerceAtLeast(0.25f))
                .padding(horizontal = 32.dp),
        ) {
            BrandApertureLogo(size = 86.dp)
            Spacer(modifier = Modifier.height(22.dp))
            Text(
                text = "VIDEO ENGINE AI",
                style = MaterialTheme.typography.displaySmall,
                color = TextPrimary,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "PRO CINEMA · MULTI-TRACK · MEDIA3",
                style = MaterialTheme.typography.labelSmall,
                color = NeonCyan,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(36.dp))
            LinearProgressIndicator(
                modifier = Modifier
                    .widthIn(max = 220.dp)
                    .fillMaxWidth()
                    .height(3.dp)
                    .clip(CircleShape),
                color = NeonCyan,
                trackColor = StudioBg,
            )
        }
    }
}

private data class OnboardingPage(
    val title: String,
    val subtitle: String,
    val badge: String,
    val drawableKey: String,
)

@Composable
fun OnboardingScreen(onComplete: () -> Unit) {
    val pages = remember {
        listOf(
            OnboardingPage(
                title = "Frame-Accurate\nMulti-Track Editing",
                subtitle = "Cut, split, trim, speed-ramp, mask, and layer videos, overlays, audio waveforms, and titles offline.",
                badge = "TIMELINE ENGINE",
                drawableKey = "img_studio_hero",
            ),
            OnboardingPage(
                title = "Real-Time FX &\nCinema Color Grading",
                subtitle = "Apply 10-band color grading, film LUTs, neon glow, glitch, VHS, light leaks, and before/after split.",
                badge = "GPU COLOR LAB",
                drawableKey = "img_sample_cinema",
            ),
            OnboardingPage(
                title = "Export & Voice-Over\nRight On Device",
                subtitle = "Hardware-aware Media3 Transformer export, voice-over recording with live meter, and Room auto-save.",
                badge = "EXPORT STUDIO",
                drawableKey = "img_sample_cyber",
            ),
        )
    }

    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                BrandApertureLogo(size = 30.dp)
                Text("VIDEO ENGINE AI", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
            }
            TextButton(
                onClick = onComplete,
                modifier = Modifier.testTag("onboarding_skip_button"),
            ) {
                Text("Skip", color = TextMuted)
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 560.dp)
                .fillMaxWidth(),
        ) { idx ->
            val page = pages[idx]
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 16.dp),
                verticalArrangement = Arrangement.Center,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(4f / 3f)
                        .clip(RoundedCornerShape(24.dp)),
                ) {
                    SampleDrawableImage(
                        drawableKey = page.drawableKey,
                        contentDescription = page.title,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, ObsidianBg.copy(alpha = 0.72f))
                                )
                            )
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(ElectricViolet.copy(alpha = 0.85f))
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                    ) {
                        Text(page.badge, style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                    }
                }
                Spacer(modifier = Modifier.height(28.dp))
                Text(
                    text = page.title,
                    style = MaterialTheme.typography.displaySmall,
                    color = TextPrimary,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = page.subtitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextMuted,
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(vertical = 18.dp),
        ) {
            repeat(pages.size) { i ->
                val active = pagerState.currentPage == i
                Box(
                    modifier = Modifier
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(if (active) NeonCyan else TextMuted.copy(alpha = 0.35f))
                        .padding(horizontal = if (active) 14.dp else 4.dp)
                )
            }
        }

        GradientPrimaryButton(
            text = if (pagerState.currentPage == pages.lastIndex) "Open Studio" else "Next",
            onClick = {
                if (pagerState.currentPage == pages.lastIndex) {
                    onComplete()
                } else {
                    scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                }
            },
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth(),
            testTag = "onboarding_next_button",
        )
        Spacer(modifier = Modifier.height(12.dp))
    }
}
