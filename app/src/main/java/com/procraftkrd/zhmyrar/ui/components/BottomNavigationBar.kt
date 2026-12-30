package com.procraftkrd.zhmyrar.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.procraftkrd.zhmyrar.ui.i18n.LocalAppStrings
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.HorizontalDivider
import top.yukonga.miuix.kmp.utils.SmoothRoundedCornerShape

enum class AppTab(val index: Int) {
    CALCULATOR(0),
    MATERIALS(1),
    HISTORY(2),
    SETTINGS(3)
}

/**
 * Authentic HyperOS bottom navigation bar supporting continuous active-tab glow interpolation
 * synced 1:1 with the predictive back gesture progress (0f = currentTab, 1f = targetTab).
 */
@Composable
fun BottomNavigationBar(
    currentTab: AppTab,
    onTabSelected: (AppTab) -> Unit,
    transitionTargetTab: AppTab? = null,
    transitionProgress: Float = 0f,
    snapActiveState: Boolean = false,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val items = remember(strings) {
        listOf(
            Triple(AppTab.CALCULATOR, strings.tabCalculator, Icons.Rounded.Calculate),
            Triple(AppTab.MATERIALS, strings.tabMaterials, Icons.Rounded.Inventory2),
            Triple(AppTab.HISTORY, strings.tabHistory, Icons.Rounded.History),
            Triple(AppTab.SETTINGS, strings.tabSettings, Icons.Rounded.Settings)
        )
    }

    val activeColor = MiuixTheme.colorScheme.onSurface
    val inactiveColor = MiuixTheme.colorScheme.onSurfaceVariantActions
    val pillAccent = MiuixTheme.colorScheme.primary
    val clampedProgress = transitionProgress.coerceIn(0f, 1f)
    val isPredictiveActive = transitionTargetTab != null &&
        transitionTargetTab != currentTab &&
        clampedProgress > 0f

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MiuixTheme.colorScheme.surfaceContainer)
    ) {
        HorizontalDivider(
            thickness = 0.5.dp,
            color = MiuixTheme.colorScheme.dividerLine
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(64.dp)
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { (tab, label, icon) ->
                val targetAmount = when {
                    isPredictiveActive && tab == currentTab -> 1f - clampedProgress
                    isPredictiveActive && tab == transitionTargetTab -> clampedProgress
                    isPredictiveActive -> 0f
                    tab == currentTab -> 1f
                    else -> 0f
                }

                // Drive directly during predictive gesture for 1:1 finger tracking;
                // snap instantaneously when a predictive-back commit completes (already at 1f/0f)
                // so the glow never replays a second animation after release.
                val animatedNormal by animateFloatAsState(
                    targetValue = if (tab == currentTab) 1f else 0f,
                    animationSpec = if (snapActiveState || isPredictiveActive) {
                        snap()
                    } else {
                        tween(durationMillis = 190, easing = FastOutSlowInEasing)
                    },
                    label = "navTabGlow_${tab.index}"
                )
                val activeAmount = when {
                    isPredictiveActive -> targetAmount
                    snapActiveState -> if (tab == currentTab) 1f else 0f
                    else -> animatedNormal
                }
                val tint = lerp(inactiveColor, activeColor, activeAmount)
                val glowBgAlpha = 0.14f * activeAmount

                val interactionSource = remember { MutableInteractionSource() }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = { onTabSelected(tab) }
                        )
                        .padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(48.dp)
                            .height(28.dp)
                            .clip(SmoothRoundedCornerShape(14.dp))
                            .background(pillAccent.copy(alpha = glowBgAlpha)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = tint,
                            modifier = Modifier
                                .size(22.dp)
                                .graphicsLayer {
                                    val s = 0.94f + (0.08f * activeAmount)
                                    scaleX = s
                                    scaleY = s
                                }
                        )
                    }
                    Text(
                        text = label,
                        style = MiuixTheme.textStyles.footnote2,
                        fontWeight = if (activeAmount > 0.5f) FontWeight.SemiBold else FontWeight.Normal,
                        color = tint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
