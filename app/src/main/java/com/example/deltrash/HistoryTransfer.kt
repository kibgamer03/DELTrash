package com.example.deltrash

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val MaxImportChars = 1_000_000

/** Кнопки экспорта и импорта. Файл выбирает пользователь, разрешения не нужны. */
@Composable
fun HistoryTransfer(history: List<HistoryItem>, onImport: suspend (List<HistoryItem>) -> Boolean) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var pending by remember { mutableStateOf<List<HistoryItem>?>(null) }
    fun toast(text: String) = Toast.makeText(context, text, Toast.LENGTH_LONG).show()

    val export = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri: Uri? ->
        if (uri != null) scope.launch {
            val saved = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openOutputStream(uri, "wt")!!.bufferedWriter().use { it.write(historyJson(history)) }
                }.isSuccess
            }
            toast(if (saved) L("История сохранена", "History saved", "Tarix saqlandi")
                else L("Не удалось сохранить файл", "Could not save the file", "Faylni saqlab bo‘lmadi"))
        }
    }
    val open = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) scope.launch {
            // Читаем не больше лимита, чтобы случайный большой файл не занял всю память.
            val text = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openInputStream(uri)!!.bufferedReader().use { reader ->
                        val result = StringBuilder()
                        val buffer = CharArray(8192)
                        while (result.length <= MaxImportChars) {
                            val read = reader.read(buffer)
                            if (read < 0) break
                            result.append(buffer, 0, read)
                        }
                        result.toString()
                    }
                }.getOrNull()
            }
            val items = text?.takeIf { it.length <= MaxImportChars }?.let { parseHistory(it) }
            when {
                text == null -> toast(L("Не удалось прочитать файл", "Could not read the file", "Faylni o‘qib bo‘lmadi"))
                items == null -> toast(L("Это не файл истории DELTrash", "This is not a DELTrash history file", "Bu DELTrash tarix fayli emas"))
                else -> pending = items
            }
        }
    }

    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilledTonalButton({
            if (history.isEmpty()) toast(L("История пока пуста", "No history yet", "Tarix hozircha bo‘sh"))
            else export.launch("deltrash-history.json")
        }, Modifier.weight(1f)) {
            Text(L("Экспорт", "Export", "Eksport"))
        }
        // Не все файловые менеджеры правильно помечают тип JSON, поэтому принимаем любой и проверяем содержимое.
        FilledTonalButton({ open.launch(arrayOf("*/*")) }, Modifier.weight(1f)) {
            Text(L("Импорт", "Import", "Import"))
        }
    }

    pending?.let { items ->
        val fresh = newEntries(history, items).size
        AlertDialog(
            onDismissRequest = { pending = null },
            title = { Text(L("Импортировать историю?", "Import history?", "Tarix import qilinsinmi?")) },
            text = {
                Text(L("Новых записей", "New entries", "Yangi yozuvlar") + ": $fresh\n" +
                    L("Дубликатов пропущено", "Duplicates skipped", "O‘tkazib yuborilgan takrorlar") + ": ${items.size - fresh}" +
                    if (history.size + fresh > HistoryLimit) "\n" + L("Останутся только 200 самых новых записей.",
                        "Only the newest 200 entries are kept.", "Faqat eng yangi 200 ta yozuv qoladi.") else "")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        pending = null
                        scope.launch {
                            toast(if (onImport(items)) L("История импортирована", "History imported", "Tarix import qilindi")
                                else L("Не удалось сохранить файл", "Could not save the file", "Faylni saqlab bo‘lmadi"))
                        }
                    },
                    enabled = fresh > 0
                ) { Text(L("Импорт", "Import", "Import")) }
            },
            dismissButton = { TextButton({ pending = null }) { Text(L("Отмена", "Cancel", "Bekor qilish")) } }
        )
    }
}
