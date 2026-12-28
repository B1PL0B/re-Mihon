package eu.kanade.presentation.util

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.core.screen.ScreenKey
import cafe.adriel.voyager.core.screen.uniqueScreenKey
import cafe.adriel.voyager.core.stack.StackEvent
import cafe.adriel.voyager.navigator.Navigator
import cafe.adriel.voyager.transitions.ScreenTransitionContent
import tachiyomi.presentation.core.theme.LocalExpressivePalette

/**
 * For invoking back press to the parent activity
 */
val LocalBackPress: ProvidableCompositionLocal<(() -> Unit)?> = staticCompositionLocalOf { null }

interface Tab : cafe.adriel.voyager.navigator.tab.Tab {
    suspend fun onReselect(navigator: Navigator) {}
}

abstract class Screen : Screen {

    override val key: ScreenKey = uniqueScreenKey
}

interface AssistContentScreen {
    fun onProvideAssistUrl(): String?
}

private val ScreenEase = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

@Composable
fun DefaultNavigatorScreenTransition(
    navigator: Navigator,
    modifier: Modifier = Modifier,
) {
    val bgColor = LocalExpressivePalette.current.bg
    ScreenTransition(
        navigator = navigator,
        transition = {
            val forward = navigator.lastEvent != StackEvent.Pop
            if (forward) {
                (
                    slideInHorizontally(
                        animationSpec = tween(durationMillis = 220, easing = ScreenEase),
                        initialOffsetX = { (it * 0.14f).toInt() },
                    ) + fadeIn(animationSpec = tween(durationMillis = 180, easing = ScreenEase))
                    ) togetherWith (
                    slideOutHorizontally(
                        animationSpec = tween(durationMillis = 220, easing = ScreenEase),
                        targetOffsetX = { -(it * 0.06f).toInt() },
                    ) + fadeOut(animationSpec = tween(durationMillis = 140))
                    )
            } else {
                (
                    slideInHorizontally(
                        animationSpec = tween(durationMillis = 220, easing = ScreenEase),
                        initialOffsetX = { -(it * 0.06f).toInt() },
                    ) + fadeIn(animationSpec = tween(durationMillis = 180, easing = ScreenEase))
                    ) togetherWith (
                    slideOutHorizontally(
                        animationSpec = tween(durationMillis = 200, easing = ScreenEase),
                        targetOffsetX = { (it * 0.14f).toInt() },
                    ) + fadeOut(animationSpec = tween(durationMillis = 140))
                    )
            }
        },
        modifier = modifier.background(bgColor),
    )
}

@Composable
fun ScreenTransition(
    navigator: Navigator,
    transition: AnimatedContentTransitionScope<Screen>.() -> ContentTransform,
    modifier: Modifier = Modifier,
    content: ScreenTransitionContent = { it.Content() },
) {
    AnimatedContent(
        targetState = navigator.lastItem,
        transitionSpec = transition,
        modifier = modifier,
        label = "transition",
    ) { screen ->
        navigator.saveableState("transition", screen) {
            content(screen)
        }
    }

    BackHandler(enabled = navigator.canPop, onBack = navigator::pop)
}
