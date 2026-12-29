package com.example.deltrash

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.json.JSONObject

/** Содержимое нижней панели с описанием приложения. */
@Composable
fun AppDetails(
    app: App,
    entry: JSONObject?,
    databaseMissing: Boolean,
    localDescription: String?,
    safe: Boolean,
    recommended: Boolean,
    translate: suspend (String, String) -> String?,
    onSearch: () -> Unit,
    icon: @Composable () -> Unit,
    favorite: Boolean,
    onFavorite: () -> Unit
) {
    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        icon()
        Text(app.name, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
        Text(app.pkg, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

        val (label, color) = when {
            !safe && databaseMissing -> L("Удаление закрыто, пока не загружена база", "Removal blocked until the database loads", "Baza yuklanmaguncha o‘chirish yopiq") to MaterialTheme.colorScheme.errorContainer
            !safe -> L("Важное: удаление запрещено", "Critical: removal blocked", "Muhim: o‘chirish taqiqlangan") to MaterialTheme.colorScheme.errorContainer
            recommended || entry?.optString("removal") == "Recommended" -> L("Обычно можно удалить", "Usually safe to remove", "Odatda o‘chirsa bo‘ladi") to MaterialTheme.colorScheme.primaryContainer
            entry != null -> L("Осторожно: что-то может перестать работать", "Caution: something may stop working", "Ehtiyot bo‘ling: nimadir ishlamay qolishi mumkin") to MaterialTheme.colorScheme.tertiaryContainer
            else -> L("Не проверено: будьте осторожны", "Unverified: be careful", "Tekshirilmagan: ehtiyot bo‘ling") to MaterialTheme.colorScheme.surfaceContainerHighest
        }
        Surface(shape = CircleShape, color = color) {
            Text(label, Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
        }

        val original = entry?.optString("description")?.trim()?.ifEmpty { null }
        var attempt by remember { mutableIntStateOf(0) }
        var failed by remember { mutableStateOf(false) }
        val described by produceState(original, original, lang, attempt, autoTranslate) {
            failed = false
            value = original
            if (original != null && lang != "en" && autoTranslate) {
                value = L("Перевожу…", "Translating…", "Tarjima qilinmoqda…")
                val result = translate(original, lang)
                failed = result == null
                value = result ?: original
            }
        }
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerHigh
        ) {
            Text(
                localDescription
                    ?: described
                    ?: if (databaseMissing) L("Загружаю описание… Если текст не появится, проверьте интернет и откройте карточку снова.", "Loading description… If nothing appears, check your connection and reopen.", "Tavsif yuklanmoqda… Chiqmasa, internetni tekshirib, qayta oching.")
                    else L("В базе нет этого пакета. Поищите его в интернете.", "This package is not in the database. Search the web.", "Bu paket bazada yo‘q. Internetdan qidiring."),
                Modifier.animateContentSize(tween(220)).padding(16.dp),
                style = MaterialTheme.typography.bodyMedium
            )
        }
        if (failed) TextButton({ attempt++ }) {
            Text(L("Перевод не удался, показан английский.", "Translation failed, showing English.", "Tarjima qilinmadi, inglizcha ko‘rsatildi.") +
                " " + L("Повторить", "Retry", "Qayta urinish"))
        }
        OutlinedButton(onFavorite, Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
            Icon(Icons.Default.Star, null)
            Spacer(Modifier.width(8.dp))
            Text(if (favorite) L("Убрать из избранного", "Remove from favorites", "Sevimlilardan olib tashlash")
                else L("В избранное", "Add to favorites", "Sevimlilarga qo‘shish"))
        }
        FilledTonalButton(onSearch, Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
            Icon(Icons.Default.Search, null)
            Spacer(Modifier.width(8.dp))
            Text(L("Найти в интернете", "Search the web", "Internetdan qidirish"))
        }
    }
}
