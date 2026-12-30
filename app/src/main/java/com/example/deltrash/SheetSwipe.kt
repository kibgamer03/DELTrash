package com.example.deltrash

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp

/**
 * Свайп вниз, когда прокручивать уже нечего, закрывает панель после отпускания пальца.
 * Панель не тянется за пальцем во время прокрутки, поэтому не дёргается.
 */
@Composable
fun Modifier.closeOnSwipeDown(onClose: () -> Unit): Modifier {
    val close by rememberUpdatedState(onClose)
    val threshold = with(LocalDensity.current) { 80.dp.toPx() }
    val connection = remember(threshold) {
        object : NestedScrollConnection {
            private var pulled = 0f
            private var scrolled = false

            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (source == NestedScrollSource.UserInput) {
                    // Если тем же жестом листали содержимое, панель не закрываем.
                    if (consumed.y != 0f) scrolled = true
                    pulled = (pulled + available.y).coerceAtLeast(0f)
                }
                return available
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                val shouldClose = !scrolled && pulled > threshold
                pulled = 0f
                scrolled = false
                if (shouldClose) close()
                return Velocity.Zero
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity) = available
        }
    }
    return nestedScroll(connection)
}
