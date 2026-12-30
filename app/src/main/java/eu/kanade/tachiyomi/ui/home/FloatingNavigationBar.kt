package eu.kanade.tachiyomi.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.fastForEachIndexed
import eu.kanade.presentation.util.Tab
import tachiyomi.presentation.core.theme.LocalExpressivePalette

val FloatingNavDockHeight = 60.dp
val FloatingNavBottomMargin = 14.dp
val FloatingNavContentPadding = FloatingNavDockHeight + FloatingNavBottomMargin + 20.dp

private val FloatingNavItemHeight = 50.dp
private val FloatingNavOuterPadding = 5.dp
private const val ACTIVE_WEIGHT_BONUS = 1.2f
private val NavEase = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

@Composable
fun FloatingNavigationBar(
    tabs: List<Tab>,
    currentTab: cafe.adriel.voyager.navigator.tab.Tab,
    visible: Boolean,
    badgeProvider: @Composable (Tab) -> (@Composable () -> Unit)?,
    onSelect: (Tab) -> Unit,
    onReselect: (Tab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val selectedIndex = tabs.indexOfFirst { it::class == currentTab::class }.coerceAtLeast(0)
    val haptic = LocalHapticFeedback.current
    val palette = LocalExpressivePalette.current

    AnimatedVisibility(
        visible = visible,
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, bottom = FloatingNavBottomMargin, top = 8.dp),
        enter = slideInVertically(
            animationSpec = tween(durationMillis = 240, easing = NavEase),
            initialOffsetY = { it },
        ) + fadeIn(animationSpec = tween(durationMillis = 190)),
        exit = slideOutVertically(
            animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
            targetOffsetY = { it },
        ) + fadeOut(animationSpec = tween(durationMillis = 150)),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = CircleShape,
            color = palette.navDock,
            tonalElevation = 0.dp,
            shadowElevation = if (palette.isDark) 12.dp else 8.dp,
            border = BorderStroke(
                width = 1.dp,
                color = palette.navDockBorder,
            ),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(FloatingNavDockHeight)
                    .padding(FloatingNavOuterPadding),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                tabs.fastForEachIndexed { index, tab ->
                    val isSelected = index == selectedIndex
                    val progress by animateFloatAsState(
                        targetValue = if (isSelected) 1f else 0f,
                        animationSpec = tween(durationMillis = 260, easing = NavEase),
                        label = "navTabProgress",
                    )
                    val pillColor by animateColorAsState(
                        targetValue = if (isSelected) palette.navDockPill else Color.Transparent,
                        animationSpec = tween(durationMillis = 220, easing = NavEase),
                        label = "navPillColor",
                    )
                    val contentTint by animateColorAsState(
                        targetValue = if (isSelected) {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        animationSpec = tween(durationMillis = 220, easing = NavEase),
                        label = "navContentTint",
                    )
                    val badge = badgeProvider(tab)
                    val interactionSource = remember(tab) { MutableInteractionSource() }

                    // Constant-sum weighted slot prevents sibling jitter; drawBehind skips background recomposition
                    Box(
                        modifier = Modifier
                            .weight(1f + progress * ACTIVE_WEIGHT_BONUS)
                            .height(FloatingNavItemHeight)
                            .clip(CircleShape)
                            .drawBehind { drawRect(color = pillColor) }
                            .semantics { this.selected = isSelected }
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null,
                                role = Role.Tab,
                                onClick = {
                                    if (!isSelected) {
                                        onSelect(tab)
                                    } else {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onReselect(tab)
                                    }
                                },
                            )
                            .padding(horizontal = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            BadgedBox(badge = { badge?.invoke() }) {
                                tab.options.icon?.let { painter ->
                                    Icon(
                                        painter = painter,
                                        contentDescription = if (progress > 0.05f) null else tab.options.title,
                                        tint = contentTint,
                                        modifier = Modifier.size(23.dp),
                                    )
                                }
                            }

                            if (progress > 0.05f) {
                                val labelAlpha = ((progress - 0.22f) / 0.63f).coerceIn(0f, 1f)
                                Spacer(Modifier.width((6f * progress).dp))
                                Text(
                                    text = tab.options.title,
                                    color = contentTint,
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.5.sp),
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Clip,
                                    modifier = Modifier.graphicsLayer { alpha = labelAlpha },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
