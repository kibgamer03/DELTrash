package com.example.deltrash

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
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
    onFavorite: () -> Unit,
    canDelete: Boolean,
    ready: Boolean,
    onDelete: () -> Unit,
    canRestore: Boolean,
    onRestore: () -> Unit,
    onClose: () -> Unit,
    guarded: Boolean,
    onGuard: () -> Unit
) {
    Column(
        Modifier.fillMaxWidth().closeOnSwipeDown(onClose).verticalScroll(rememberScrollState()).padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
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
            val text = localDescription
                ?: described
                ?: if (databaseMissing) L("Загружаю описание… Если текст не появится, проверьте интернет и откройте карточку снова.", "Loading description… If nothing appears, check your connection and reopen.", "Tavsif yuklanmoqda… Chiqmasa, internetni tekshirib, qayta oching.")
                else L("В базе нет этого пакета. Поищите его в интернете.", "This package is not in the database. Search the web.", "Bu paket bazada yo‘q. Internetdan qidiring.")
            var expanded by remember(app.pkg) { mutableStateOf(false) }
            var long by remember(app.pkg, text) { mutableStateOf(false) }
            Column(Modifier.animateContentSize(tween(220)).padding(16.dp)) {
                Text(
                    text,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = if (expanded) Int.MAX_VALUE else 4,
                    overflow = TextOverflow.Ellipsis,
                    onTextLayout = { if (!expanded) long = it.hasVisualOverflow }
                )
                if (long) TextButton({ expanded = !expanded }, Modifier.align(Alignment.End)) {
                    Text(if (expanded) L("Свернуть", "Collapse", "Yig‘ish")
                        else L("Показать полностью", "Show more", "To‘liq ko‘rsatish"))
                }
            }
        }
        if (failed) TextButton({ attempt++ }) {
            Text(L("Перевод не удался, показан английский.", "Translation failed, showing English.", "Tarjima qilinmadi, inglizcha ko‘rsatildi.") +
                " " + L("Повторить", "Retry", "Qayta urinish"))
        }
        AppInfoBlock(app)
        AiSection(app, entry?.optString("description")?.ifBlank { null })
        FavoriteButton(favorite, onFavorite)
        Row(Modifier.appear(2), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(L("Защищено от удаления", "Protected from removal", "O‘chirishdan himoyalangan"))
                Text(L("Спросит дополнительное подтверждение", "Asks for an extra confirmation", "Qo‘shimcha tasdiq so‘raydi"),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(checked = guarded, onCheckedChange = { onGuard() })
        }
        FilledTonalButton(onSearch, Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
            Icon(Icons.Default.Search, null)
            Spacer(Modifier.width(8.dp))
            Text(L("Найти в интернете", "Search the web", "Internetdan qidirish"))
        }
        if (app.removed) {
            Button(onRestore, Modifier.fillMaxWidth().heightIn(min = 48.dp), enabled = canRestore && ready) {
                Icon(Icons.Default.Refresh, null)
                Spacer(Modifier.width(8.dp))
                Text(if (canRestore) L("Восстановить приложение", "Restore app", "Ilovani tiklash")
                    else L("Невозможно восстановить", "Cannot restore", "Tiklab bo‘lmaydi"))
            }
            if (canRestore && !ready) Text(L("Запустите Shizuku (см. «Помощь»)", "Start Shizuku (see Help)", "Shizuku’ni ishga tushiring («Yordam»)"),
                style = MaterialTheme.typography.bodySmall)
        }
        if (canDelete) {
            Button(
                onDelete, Modifier.fillMaxWidth().heightIn(min = 48.dp), enabled = ready,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                )
            ) {
                Icon(Icons.Default.Delete, null)
                Spacer(Modifier.width(8.dp))
                Text(L("Удалить приложение", "Delete app", "Ilovani o‘chirish"))
            }
            if (!ready) Text(L("Для удаления запустите Shizuku.", "Start Shizuku to delete apps.", "O‘chirish uchun Shizuku’ni ishga tushiring."),
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** В избранном фон и надпись меняются цветами. */
@Composable
private fun FavoriteButton(favorite: Boolean, onClick: () -> Unit) {
    val accent = MaterialTheme.colorScheme.primary
    val surface = MaterialTheme.colorScheme.surfaceContainerLow
    val container by animateColorAsState(if (favorite) accent else surface, tween(260), label = "favorite-container")
    val content by animateColorAsState(if (favorite) surface else accent, tween(260), label = "favorite-content")
    val source = remember { MutableInteractionSource() }
    Button(
        onClick, Modifier.fillMaxWidth().heightIn(min = 48.dp).pressScale(source),
        colors = ButtonDefaults.buttonColors(containerColor = container, contentColor = content),
        border = BorderStroke(1.dp, accent),
        interactionSource = source
    ) {
        AnimatedContent(
            targetState = favorite,
            transitionSpec = { fadeIn(tween(200, delayMillis = 60)) togetherWith fadeOut(tween(80)) },
            label = "favorite-text"
        ) { added ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Star, null)
                Spacer(Modifier.width(8.dp))
                Text(if (added) L("Убрать из избранного", "Remove from favorites", "Sevimlilardan olib tashlash")
                    else L("В избранное", "Add to favorites", "Sevimlilarga qo‘shish"))
            }
        }
    }
}
