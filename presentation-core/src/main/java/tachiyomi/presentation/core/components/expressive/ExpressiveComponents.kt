package tachiyomi.presentation.core.components.expressive

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import tachiyomi.presentation.core.theme.LocalExpressivePalette

object ExpressiveMotion {
    val SpringFloat = spring<Float>(
        dampingRatio = 0.88f,
        stiffness = Spring.StiffnessMedium,
    )
    val SpringDp = spring<Dp>(
        dampingRatio = 0.88f,
        stiffness = Spring.StiffnessMedium,
    )
    val ExpressiveEase = CubicBezierEasing(0.2f, 0f, 0f, 1f)
}

val ExpressiveGroupOuterRadius = 22.dp
val ExpressiveGroupInnerRadius = 6.dp
val ExpressiveGroupGap = 3.dp
val ExpressiveTextFieldShape = RoundedCornerShape(16.dp)

@Composable
fun expressiveTextFieldColors(): TextFieldColors {
    val palette = LocalExpressivePalette.current
    return OutlinedTextFieldDefaults.colors(
        focusedContainerColor = palette.iconButton,
        unfocusedContainerColor = palette.iconButton,
        disabledContainerColor = palette.surfaceHover,
        errorContainerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f),
        focusedBorderColor = palette.primaryAccent,
        unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
        errorBorderColor = MaterialTheme.colorScheme.error,
        cursorColor = palette.primaryAccent,
        focusedLabelColor = palette.primaryAccent,
        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

val AsymCardShapeA = RoundedCornerShape(topStart = 32.dp, topEnd = 16.dp, bottomEnd = 32.dp, bottomStart = 16.dp)
val AsymCardShapeB = RoundedCornerShape(topStart = 16.dp, topEnd = 32.dp, bottomEnd = 16.dp, bottomStart = 32.dp)

fun expressiveGroupItemShape(index: Int, count: Int): RoundedCornerShape {
    return when {
        count <= 1 -> RoundedCornerShape(ExpressiveGroupOuterRadius)
        index == 0 -> RoundedCornerShape(
            topStart = ExpressiveGroupOuterRadius,
            topEnd = ExpressiveGroupOuterRadius,
            bottomStart = ExpressiveGroupInnerRadius,
            bottomEnd = ExpressiveGroupInnerRadius,
        )
        index == count - 1 -> RoundedCornerShape(
            topStart = ExpressiveGroupInnerRadius,
            topEnd = ExpressiveGroupInnerRadius,
            bottomStart = ExpressiveGroupOuterRadius,
            bottomEnd = ExpressiveGroupOuterRadius,
        )
        else -> RoundedCornerShape(ExpressiveGroupInnerRadius)
    }
}

fun Modifier.expressivePress(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.96f,
): Modifier = composed {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = ExpressiveMotion.SpringFloat,
        label = "expressivePressScale",
    )
    graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

@Composable
fun ExpressiveCircleButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    containerColor: Color = LocalExpressivePalette.current.iconButton,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    enabled: Boolean = true,
    contentDescription: String? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val bg by animateColorAsState(
        targetValue = containerColor,
        animationSpec = tween(220),
        label = "circleBtnBg",
    )
    val fg by animateColorAsState(
        targetValue = contentColor,
        animationSpec = tween(220),
        label = "circleBtnFg",
    )

    Surface(
        modifier = modifier
            .size(size)
            .graphicsLayer { alpha = if (enabled) 1f else 0.38f }
            .then(
                if (enabled) {
                    Modifier.expressivePress(interactionSource, pressedScale = 0.90f)
                } else {
                    Modifier
                },
            )
            .then(
                if (contentDescription != null) {
                    Modifier.semantics { this.contentDescription = contentDescription }
                } else {
                    Modifier
                },
            ),
        shape = CircleShape,
        color = bg,
        contentColor = fg,
    ) {
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    enabled = enabled,
                    role = Role.Button,
                    onClick = onClick,
                ),
            contentAlignment = Alignment.Center,
            content = content,
        )
    }
}

@Composable
fun ExpressiveHeader(
    title: String,
    modifier: Modifier = Modifier,
    applyStatusBarPadding: Boolean = false,
    backgroundColor: Color = Color.Transparent,
    leading: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(if (backgroundColor != Color.Transparent) Modifier.background(backgroundColor) else Modifier)
            .then(if (applyStatusBarPadding) Modifier.statusBarsPadding() else Modifier)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            leading?.invoke()
            Text(
                text = title,
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            content = actions,
        )
    }
}

@Composable
fun ExpressiveIconAvatar(
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    circle: Boolean = false,
    contentColor: Color = LocalExpressivePalette.current.onAccent,
    content: @Composable BoxScope.() -> Unit,
) {
    val shape = if (circle) CircleShape else RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(color),
        contentAlignment = Alignment.Center,
    ) {
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.compose.material3.LocalContentColor provides contentColor,
        ) {
            content()
        }
    }
}

@Composable
fun ExpressiveLetterAvatar(
    letter: String,
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 46.dp,
    circle: Boolean = false,
    contentColor: Color = LocalExpressivePalette.current.onAccent,
) {
    ExpressiveIconAvatar(
        color = color,
        modifier = modifier,
        size = size,
        circle = circle,
        contentColor = contentColor,
    ) {
        Text(
            text = letter.take(1).uppercase(),
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            color = contentColor,
        )
    }
}

@Composable
fun ExpressiveGroupItem(
    index: Int,
    count: Int,
    modifier: Modifier = Modifier,
    containerColor: Color = LocalExpressivePalette.current.surface,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val shape = expressiveGroupItemShape(index, count)
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier.expressivePress(interactionSource, pressedScale = 0.98f)
                } else {
                    Modifier
                },
            ),
        shape = shape,
        color = containerColor,
    ) {
        Box(
            modifier = Modifier
                .then(
                    if (onClick != null) {
                        Modifier.clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = onClick,
                        )
                    } else {
                        Modifier
                    },
                ),
            content = content,
        )
    }
}

/**
 * Thick M3 Expressive toggle switch matching the reference redesign (56x32dp, growing thumb + check).
 */
@Composable
fun ExpressiveSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val palette = LocalExpressivePalette.current
    val trackColor by animateColorAsState(
        targetValue = if (checked) palette.primaryAccent else palette.iconButton,
        animationSpec = tween(220, easing = ExpressiveMotion.ExpressiveEase),
        label = "switchTrack",
    )
    val borderColor by animateColorAsState(
        targetValue = if (checked) palette.primaryAccent else MaterialTheme.colorScheme.outline,
        animationSpec = tween(220, easing = ExpressiveMotion.ExpressiveEase),
        label = "switchBorder",
    )
    val thumbColor by animateColorAsState(
        targetValue = if (checked) palette.onPrimaryAccent else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.62f),
        animationSpec = tween(220),
        label = "switchThumb",
    )
    val thumbSize by animateDpAsState(
        targetValue = if (checked) 24.dp else 18.dp,
        animationSpec = ExpressiveMotion.SpringDp,
        label = "switchThumbSize",
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 26.dp else 6.dp,
        animationSpec = ExpressiveMotion.SpringDp,
        label = "switchThumbOffset",
    )
    val checkAlpha by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = tween(if (checked) 180 else 90),
        label = "switchCheckAlpha",
    )

    Box(
        modifier = modifier
            .size(width = 56.dp, height = 32.dp)
            .graphicsLayer { alpha = if (enabled) 1f else 0.38f }
            .clip(CircleShape)
            .background(trackColor)
            .border(width = 2.dp, color = borderColor, shape = CircleShape)
            .toggleable(
                value = checked,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = enabled,
                role = Role.Switch,
                onValueChange = onCheckedChange,
            ),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(thumbSize)
                .clip(CircleShape)
                .background(thumbColor),
            contentAlignment = Alignment.Center,
        ) {
            if (checkAlpha > 0.01f) {
                val iconColor = palette.primaryAccent
                Canvas(
                    modifier = Modifier
                        .size(12.dp)
                        .graphicsLayer { alpha = checkAlpha },
                ) {
                    val path = androidx.compose.ui.graphics.Path().apply {
                        moveTo(size.width * 0.16f, size.height * 0.52f)
                        lineTo(size.width * 0.42f, size.height * 0.78f)
                        lineTo(size.width * 0.86f, size.height * 0.24f)
                    }
                    drawPath(
                        path = path,
                        color = iconColor,
                        style = Stroke(
                            width = 2.2.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round,
                        ),
                    )
                }
            }
        }
    }
}

/**
 * Capsule segmented tab bar with smooth spring-sliding pill indicator.
 */
@Composable
fun ExpressiveSegmentedTabs(
    tabs: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalExpressivePalette.current
    val density = LocalDensity.current
    val itemBounds = remember { mutableStateMapOf<Int, Pair<Float, Float>>() }
    val indicatorOffset = remember { Animatable(0f) }
    val indicatorWidth = remember { Animatable(0f) }
    var snapped by remember { mutableStateOf(false) }

    val target = itemBounds[selectedIndex]
    LaunchedEffect(selectedIndex, target) {
        val (x, w) = target ?: return@LaunchedEffect
        if (!snapped || indicatorWidth.value <= 0f) {
            indicatorOffset.snapTo(x)
            indicatorWidth.snapTo(w)
            snapped = true
        } else {
            launch { indicatorOffset.animateTo(x, ExpressiveMotion.SpringFloat) }
            launch { indicatorWidth.animateTo(w, ExpressiveMotion.SpringFloat) }
        }
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = CircleShape,
        color = palette.surface,
    ) {
        Box(modifier = Modifier.padding(4.dp)) {
            if (indicatorWidth.value > 0f) {
                Box(
                    modifier = Modifier
                        .graphicsLayer { translationX = indicatorOffset.value }
                        .width(with(density) { indicatorWidth.value.toDp() })
                        .height(42.dp)
                        .clip(CircleShape)
                        .background(palette.primaryAccent),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                tabs.forEachIndexed { index, title ->
                    val active = index == selectedIndex
                    val textColor by animateColorAsState(
                        targetValue = if (active) {
                            palette.onPrimaryAccent
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        animationSpec = tween(220),
                        label = "segTabColor",
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .onGloballyPositioned { coords ->
                                itemBounds[index] = coords.positionInParent().x to coords.size.width.toFloat()
                            }
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                role = Role.Tab,
                                onClick = { onSelect(index) },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
                            color = textColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ExpressiveSectionColumn(
    modifier: Modifier = Modifier,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(ExpressiveGroupGap),
        content = content,
    )
}

@Composable
fun ExpressiveChevron(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
    size: Dp = 18.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val path = androidx.compose.ui.graphics.Path().apply {
            moveTo(this@Canvas.size.width * 0.36f, this@Canvas.size.height * 0.22f)
            lineTo(this@Canvas.size.width * 0.68f, this@Canvas.size.height * 0.50f)
            lineTo(this@Canvas.size.width * 0.36f, this@Canvas.size.height * 0.78f)
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(
                width = 2.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            ),
        )
    }
}
