package com.example.deltrash

import androidx.compose.animation.ContentTransform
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
