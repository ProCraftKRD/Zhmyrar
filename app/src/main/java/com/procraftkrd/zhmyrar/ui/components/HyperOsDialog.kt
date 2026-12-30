package com.procraftkrd.zhmyrar.ui.components

import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.procraftkrd.zhmyrar.ui.theme.LocalSemanticColors
import kotlinx.coroutines.CancellationException
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.SmoothRoundedCornerShape

/**
 * Reliable, glitch-free Xiaomi HyperOS-styled floating dialog backed by Compose's native [Dialog]
 * with full Android 14/15 predictive back animation (live scale, slide, and scrim fade) plus
 * smooth spring entrance.
 */
@Composable
fun HyperOsDialog(
    title: String,
    summary: String? = null,
    onDismissRequest: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    val isDark = LocalSemanticColors.current.isDark
    val scrimBaseAlpha = if (isDark) 0.68f else 0.36f
    val surfaceColor = if (isDark) Color(0xFF1F1F1F) else Color.White

    // Smooth entrance (0f -> 1f) and predictive back progress (0f -> 1f)
    val enterProgress = remember { Animatable(0f) }
    val backProgress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        enterProgress.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = 0.84f, stiffness = 460f)
        )
    }

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        PredictiveBackHandler(enabled = true) { progressFlow ->
            try {
                progressFlow.collect { event ->
                    backProgress.snapTo(event.progress)
                }
                val remaining = (1f - backProgress.value).coerceIn(0f, 1f)
                backProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = (remaining * 190f).toInt().coerceIn(75, 190),
                        easing = FastOutSlowInEasing
                    )
                )
                onDismissRequest()
            } catch (_: CancellationException) {
                backProgress.animateTo(0f, spring(dampingRatio = 0.80f, stiffness = 500f))
            }
        }

        val ep = enterProgress.value
        val bp = backProgress.value
        val scrimAlpha = scrimBaseAlpha * ep * (1f - bp)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = scrimAlpha.coerceIn(0f, 1f)))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismissRequest
                )
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .graphicsLayer {
                        val enterScale = 0.94f + (0.06f * ep)
                        val backScale = 1f - (0.05f * bp)
                        scaleX = enterScale * backScale
                        scaleY = enterScale * backScale

                        val enterY = (1f - ep) * 44.dp.toPx()
                        val backY = bp * 110.dp.toPx()
                        translationY = enterY + backY

                        alpha = (ep * (1f - (bp * bp))).coerceIn(0f, 1f)
                    }
                    .clip(SmoothRoundedCornerShape(28.dp))
                    .background(surfaceColor)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {} // Consume taps inside dialog card
                    )
                    .padding(horizontal = 20.dp, vertical = 22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = title,
                    style = MiuixTheme.textStyles.title3,
                    fontWeight = FontWeight.Bold,
                    color = MiuixTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                if (!summary.isNullOrBlank()) {
                    Text(
                        text = summary,
                        style = MiuixTheme.textStyles.body1,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                content()
            }
        }
    }
}
