package com.example.deltrash

import androidx.compose.animation.*
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/** Сводка над списком. Прячется во время поиска, чтобы не занимать место. */
@Composable
fun StatsRow(visible: Boolean, apps: List<App>, favorites: State<Set<String>>) {
    val installed = remember(apps) { apps.count { !it.removed } }
    val system = remember(apps) { apps.count { !it.removed && it.system } }
    AnimatedVisibility(
        visible = visible && apps.isNotEmpty(),
        enter = expandVertically(tween(250)) + fadeIn(tween(200)),
        exit = shrinkVertically(tween(200)) + fadeOut(tween(100))
    ) {
        Row(Modifier.fillMaxWidth().padding(bottom = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val colors = MaterialTheme.colorScheme
            StatTile(installed, L("Установлено", "Installed", "O‘rnatilgan"), colors.primaryContainer)
            StatTile(system, L("Системные", "System", "Tizim"), colors.secondaryContainer)
            StatTile(apps.size - installed, L("Удалённые", "Removed", "O‘chirilgan"), colors.surfaceContainerHigh)
            StatTile(favorites.value.size, L("Избранные", "Favorites", "Sevimlilar"), colors.tertiaryContainer)
        }
    }
}

@Composable
private fun RowScope.StatTile(count: Int, label: String, color: androidx.compose.ui.graphics.Color) {
    val shown by animateIntAsState(count, tween(500), label = "stat")
    Surface(modifier = Modifier.weight(1f), shape = MaterialTheme.shapes.medium, color = color) {
        Column(Modifier.padding(vertical = 10.dp, horizontal = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(shown.toString(), style = MaterialTheme.typography.titleLarge)
            Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
