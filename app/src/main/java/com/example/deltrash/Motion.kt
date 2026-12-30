package com.example.deltrash

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith

// Единые переходы приложения: старое содержимое гаснет первым, поэтому экраны не накладываются.

/** Разовое мягкое появление блока; order задаёт небольшую очередь. */
@Composable
fun Modifier.appear(order: Int = 0): Modifier {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        progress.animateTo(1f, tween(260, delayMillis = order * 45, easing = FastOutSlowInEasing))
    }
    val shift = with(LocalDensity.current) { 16.dp.toPx() }
    return graphicsLayer {
        alpha = progress.value
        translationY = (1f - progress.value) * shift
    }
}

/** Переход между вкладками. */
fun fadeThrough(): ContentTransform =
    (fadeIn(tween(210, delayMillis = 70, easing = LinearOutSlowInEasing)) +
        scaleIn(tween(210, delayMillis = 70, easing = LinearOutSlowInEasing), initialScale = 0.98f)) togetherWith
        fadeOut(tween(70))

/** Открытие и закрытие внутренней страницы. */
fun sharedAxis(forward: Boolean): ContentTransform {
    val direction = if (forward) 1 else -1
    return (slideInHorizontally(tween(300, easing = FastOutSlowInEasing)) { direction * it / 8 } +
        fadeIn(tween(210, delayMillis = 70))) togetherWith
        (slideOutHorizontally(tween(300, easing = FastOutSlowInEasing)) { -direction * it / 8 } +
            fadeOut(tween(70)))
}
