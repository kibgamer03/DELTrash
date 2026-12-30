@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class
)

package com.example.deltrash

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/** Плашка-предупреждение с плавным появлением: список под ней сдвигается без скачка. */
@Composable
fun Banner(
    visible: Boolean,
    icon: ImageVector,
    title: String,
    text: String?,
    container: Color,
    action: String,
    onAction: () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = expandVertically(tween(250)) + fadeIn(tween(200, delayMillis = 50)),
        exit = shrinkVertically(tween(200)) + fadeOut(tween(100))
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            shape = MaterialTheme.shapes.large,
            color = container
        ) {
            Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Icon(icon, contentDescription = null)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(title, style = MaterialTheme.typography.titleSmall)
                    if (text != null) Text(text, style = MaterialTheme.typography.bodySmall)
                    FilledTonalButton(
                        onClick = onAction,
                        modifier = Modifier.padding(top = 4.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                    ) { Text(action) }
                }
            }
        }
    }
}

@Composable
fun SearchField(query: String, onQueryChange: (String) -> Unit) {
    TextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text(L("Поиск приложений", "Search apps", "Ilovalarni qidirish")) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Default.Close, contentDescription = L("Очистить", "Clear", "Tozalash"))
                }
            }
        },
        singleLine = true,
        shape = CircleShape,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        )
    )
}

@Composable
fun FilterRow(removed: Boolean, system: Boolean, onRemoved: () -> Unit, onSystem: () -> Unit, favorites: Boolean, onFavorites: () -> Unit, sort: Int, onSort: (Int) -> Unit, onProfiles: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        CheckChip(removed, L("Удалённые", "Removed", "O‘chirilgan"), onRemoved)
        CheckChip(system, L("Системные", "System", "Tizim"), onSystem)
        CheckChip(favorites, L("Избранные", "Favorites", "Sevimlilar"), onFavorites)
        SortChip(sort, onSort)
        AssistChip(onClick = onProfiles, shape = CircleShape, label = { Text(L("Профили", "Profiles", "Profillar")) })
    }
}

@Composable
private fun CheckChip(selected: Boolean, label: String, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        modifier = Modifier.animateContentSize(tween(200)),
        shape = CircleShape,
        label = { Text(label) },
        leadingIcon = if (selected) ({
            Icon(Icons.Default.Check, null, Modifier.size(FilterChipDefaults.IconSize))
        }) else null
    )
}

/** Фиксированная минимальная высота: смена «загрузка → счётчик» не двигает список. */
@Composable
fun StatusLine(busy: Boolean, count: Int, selectedPackages: State<Set<String>>) {
    Box(Modifier.fillMaxWidth().heightIn(min = 32.dp), contentAlignment = Alignment.CenterStart) {
        Crossfade(targetState = busy, animationSpec = tween(180), label = "status-line") { loading ->
            if (loading) LinearWavyProgressIndicator(Modifier.fillMaxWidth())
            else Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (count == 0) ""
                    else L("Приложений", "Apps", "Ilovalar") + ": $count. " +
                        L("Нажмите для подробностей", "Tap for details", "Batafsil uchun bosing"),
                    Modifier.weight(1f),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                SelectionCount(selectedPackages)
            }
        }
    }
}

// Счётчик и кнопка читают выбор сами: отметка приложения не перезапускает весь экран.
@Composable
private fun SelectionCount(selectedPackages: State<Set<String>>) {
    val count = selectedPackages.value.size
    if (count > 0) {
        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
            Text(
                "$count",
                Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

/**
 * Строка списка изолирована от общего состояния выбора.
 * derivedStateOf уведомляет строку только тогда, когда изменился её собственный selected.
 * Цвет читается в фазе рисования, поэтому анимация выделения не перекомпонует строку.
 */
@Composable
fun AppRow(
    app: App,
    shape: Shape,
    selectedPackages: State<Set<String>>,
    favoritePackages: State<Set<String>>,
    guardedPackages: State<Set<String>>,
    safe: Boolean,
    recommendedTab: Boolean,
    databaseUnavailable: Boolean,
    onToggleSelection: (String, Boolean) -> Unit,
    onOpenApp: (App) -> Unit,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit
) {
    val selected by remember(app.pkg, selectedPackages) {
        derivedStateOf { app.pkg in selectedPackages.value }
    }
    val favorite by remember(app.pkg, favoritePackages) {
        derivedStateOf { app.pkg in favoritePackages.value }
    }
    val guarded by remember(app.pkg, guardedPackages) {
        derivedStateOf { app.pkg in guardedPackages.value }
    }
    val background = animateColorAsState(
        if (selected) MaterialTheme.colorScheme.secondaryContainer
        else MaterialTheme.colorScheme.surfaceContainerLow,
        animationSpec = tween(180),
        label = "app-row-color"
    )
    ListItem(
        modifier = modifier
            .clip(shape)
            .drawBehind { drawRect(background.value) }
            .clickable { onOpenApp(app) },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        leadingContent = icon,
        headlineContent = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(app.name, Modifier.weight(1f, fill = false), style = MaterialTheme.typography.titleMedium,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (guarded) Icon(Icons.Default.Lock, L("Защищено от удаления", "Protected from removal", "O‘chirishdan himoyalangan"),
                    Modifier.padding(start = 4.dp).size(16.dp), tint = MaterialTheme.colorScheme.tertiary)
                if (favorite) Icon(Icons.Default.Star, L("Избранные", "Favorites", "Sevimlilar"),
                    Modifier.padding(start = 4.dp).size(16.dp), tint = MaterialTheme.colorScheme.primary)
            }
        },
        supportingContent = {
            Text(app.pkg, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodySmall)
        },
        trailingContent = {
            if (recommendedTab && app.removed) Text(L("Удалено", "Removed", "O‘chirildi"),
                style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            else if (safe) Checkbox(selected, { on -> onToggleSelection(app.pkg, on) })
            else Surface(shape = CircleShape, color = MaterialTheme.colorScheme.errorContainer) {
                Text(
                    if (databaseUnavailable) L("Нет базы", "No database", "Baza yo‘q")
                    else L("Важное", "Critical", "Muhim"),
                    Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    )
}

/** Кнопка действия всплывает поверх списка и не меняет его размер. */
@Composable
fun ActionBar(
    selectedPackages: State<Set<String>>,
    restore: Boolean,
    ready: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val count = selectedPackages.value.size
    // Во время исчезновения показываем прежнее число, а не «(0)».
    val lastCount = remember { intArrayOf(0) }
    if (count > 0) lastCount[0] = count
    AnimatedVisibility(
        visible = count > 0,
        modifier = modifier,
        enter = slideInVertically(tween(260)) { it } + fadeIn(tween(180)),
        exit = slideOutVertically(tween(200)) { it } + fadeOut(tween(150))
    ) {
        Button(
            onClick = onClick,
            shapes = ButtonDefaults.shapes(),
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp).heightIn(min = 56.dp),
            enabled = ready && count > 0,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (restore) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                contentColor = if (restore) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onError,
                disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest
            )
        ) {
            Icon(if (restore) Icons.Default.Refresh else Icons.Default.Delete, contentDescription = null)
            Spacer(Modifier.width(10.dp))
            Text(
                (if (restore) L("Восстановить", "Restore", "Tiklash")
                else L("Удалить", "Delete", "O‘chirish")) + " (${lastCount[0]})"
            )
        }
    }
}

@Composable
private fun SortChip(sort: Int, onSort: (Int) -> Unit) {
    var open by remember { mutableStateOf(false) }
    val names = listOf(
        L("По названию", "By name", "Nomi bo‘yicha"),
        L("По размеру", "By size", "Hajmi bo‘yicha"),
        L("По дате установки", "By install date", "O‘rnatilgan sana bo‘yicha")
    )
    Box {
        AssistChip(onClick = { open = true }, shape = CircleShape,
            label = { Text(L("Сортировка", "Sort", "Saralash") + ": " + names[sort]) })
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            names.forEachIndexed { i, name ->
                DropdownMenuItem(text = { Text(name) }, onClick = { open = false; onSort(i) })
            }
        }
    }
}
