@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.deltrash

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import java.text.DateFormat
import java.util.Date

@Composable
private fun PackageRow(
    index: Int,
    count: Int,
    name: String,
    detail: String,
    icon: @Composable () -> Unit,
    onClick: (() -> Unit)? = null,
    trailing: @Composable () -> Unit = {}
) {
    val content: @Composable () -> Unit = {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            icon()
            Column(Modifier.weight(1f)) {
                Text(name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(detail, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 3, overflow = TextOverflow.Ellipsis)
            }
            trailing()
        }
    }
    val shape = groupedShape(index, count)
    val color = MaterialTheme.colorScheme.surfaceContainerHighest
    if (onClick == null) Surface(modifier = Modifier.fillMaxWidth(), shape = shape, color = color, content = content)
    else Surface(onClick = onClick, modifier = Modifier.fillMaxWidth(), shape = shape, color = color, content = content)
}

@Composable
fun ConfirmDialog(
    apps: List<App>,
    restore: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    icon: @Composable (String) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(if (restore) Icons.Default.Refresh else Icons.Default.Delete, null) },
        title = {
            Text((if (restore) L("Восстановить?", "Restore?", "Tiklansinmi?")
                else L("Удалить?", "Delete?", "O‘chirilsinmi?")) + " (${apps.size})")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (!restore && apps.any { !it.system }) Text(
                    L("Обычные приложения восстановить отсюда не получится.", "User apps cannot be restored from here.", "Oddiy ilovalarni bu yerdan tiklab bo‘lmaydi."),
                    color = MaterialTheme.colorScheme.error
                )
                LazyColumn(Modifier.heightIn(max = 320.dp), verticalArrangement = Arrangement.spacedBy(GroupGap)) {
                    itemsIndexed(apps, key = { _, app -> app.pkg }) { index, app ->
                        PackageRow(index, apps.size, app.name, app.pkg, { icon(app.pkg) })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = apps.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (restore) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                    contentColor = if (restore) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onError
                )
            ) { Text(L("Да", "Yes", "Ha")) }
        },
        dismissButton = { TextButton(onDismiss) { Text(L("Отмена", "Cancel", "Bekor qilish")) } }
    )
}

@Composable
fun RiskDialog(apps: List<App>, guarded: Set<String>, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.Warning, null) },
        title = { Text(L("Проверьте внимательно", "Check carefully", "Diqqat bilan tekshiring")) },
        text = {
            Column(Modifier.heightIn(max = 320.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(L("Удаление может нарушить работу телефона. Продолжить?",
                    "Removing these may break phone features. Continue?",
                    "O‘chirish telefon funksiyalarini buzishi mumkin. Davom etilsinmi?"))
                apps.forEach {
                    Column {
                        Text(it.name, style = MaterialTheme.typography.titleSmall)
                        Text(if (it.pkg in guarded) L("Защищено вами", "Protected by you", "Siz himoyalagansiz")
                            else L("Системное приложение, безопасность не проверена", "System app not verified as safe",
                                "Tizim ilovasi, xavfsizligi tekshirilmagan"), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        },
        confirmButton = { TextButton(onConfirm) { Text(L("Всё равно удалить", "Delete anyway", "Baribir o‘chirish")) } },
        dismissButton = { TextButton(onDismiss) { Text(L("Отмена", "Cancel", "Bekor qilish")) } }
    )
}

@Composable
fun ResultSheet(results: List<OpResult>, restore: Boolean, onDismiss: () -> Unit, icon: @Composable (String) -> Unit) {
    val failed = results.count { !it.ok }
    // Сначала ошибки: они требуют внимания.
    val sorted = remember(results) { results.sortedBy { it.ok } }
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Surface(shape = MaterialTheme.shapes.extraLarge,
                color = if (failed == 0) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer) {
                Icon(if (failed == 0) Icons.Default.Check else Icons.Default.Warning, null, Modifier.padding(20.dp).size(36.dp))
            }
            Text(
                if (failed == 0) L("Всё готово", "All done", "Hammasi tayyor")
                else L("Выполнено с ошибками", "Finished with errors", "Xatolar bilan yakunlandi"),
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                (if (restore) L("Восстановлено", "Restored", "Tiklandi") else L("Удалено", "Removed", "O‘chirildi")) +
                    ": ${results.size - failed}" +
                    if (failed > 0) " · " + L("Не удалось", "Failed", "Bajarilmadi") + ": $failed" else "",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            LazyColumn(Modifier.weight(1f, fill = false), verticalArrangement = Arrangement.spacedBy(GroupGap)) {
                itemsIndexed(sorted, key = { _, r -> r.app.pkg }) { index, result ->
                    PackageRow(
                        index, sorted.size, result.app.name,
                        if (result.ok) result.app.pkg else result.message.ifEmpty { result.app.pkg },
                        { icon(result.app.pkg) },
                        trailing = {
                            Icon(if (result.ok) Icons.Default.Check else Icons.Default.Close, null,
                                tint = if (result.ok) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
                        }
                    )
                }
            }
            Button(onDismiss, Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text(L("Готово", "Done", "Tayyor")) }
        }
    }
}

@Composable
fun HistoryPage(
    history: List<HistoryItem>,
    removedPackages: Set<String>,
    onOpen: (HistoryItem) -> Unit,
    icon: @Composable (String) -> Unit,
    onImport: suspend (List<HistoryItem>) -> Boolean
) {
    var searching by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    val shown = remember(history, query) {
        val q = query.trim()
        if (q.isEmpty()) history
        else history.filter { it.name.contains(q, ignoreCase = true) || it.pkg.contains(q, ignoreCase = true) }
    }
    Column(Modifier.fillMaxSize()) {
        FilledTonalIconButton(
            onClick = { searching = !searching; if (!searching) query = "" },
            modifier = Modifier.align(Alignment.End)
        ) {
            Icon(if (searching) Icons.Default.Close else Icons.Default.Search, L("Поиск", "Search", "Qidirish"))
        }
        AnimatedVisibility(searching) { SearchField(query) { query = it } }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            if (shown.isEmpty()) Text(
                if (history.isEmpty()) L("История пока пуста", "No history yet", "Tarix hozircha bo‘sh")
                else L("Ничего не найдено", "Nothing found", "Hech narsa topilmadi"),
                Modifier.align(Alignment.TopCenter).padding(top = 48.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            else HistoryList(shown, removedPackages, onOpen, icon)
        }
        HistoryTransfer(history, onImport)
    }
}

@Composable
private fun HistoryList(
    history: List<HistoryItem>,
    removedPackages: Set<String>,
    onOpen: (HistoryItem) -> Unit,
    icon: @Composable (String) -> Unit
) {
    val format = remember { DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT) }
    LazyColumn(
        Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(GroupGap),
        contentPadding = PaddingValues(top = 4.dp, bottom = 8.dp)
    ) {
        itemsIndexed(history) { index, item ->
            val action = if (item.restored) L("Восстановлено", "Restored", "Tiklandi") else L("Удалено", "Removed", "O‘chirildi")
            val hint = if (!item.restored && !item.system && item.pkg !in removedPackages)
                "\n" + L("Нельзя восстановить", "Cannot be restored", "Tiklab bo‘lmaydi") else ""
            PackageRow(
                index, history.size, item.name,
                action + " · " + format.format(Date(item.time)) + hint,
                { icon(item.pkg) },
                onClick = { onOpen(item) }
            )
        }
    }
}
