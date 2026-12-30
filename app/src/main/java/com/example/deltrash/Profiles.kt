package com.example.deltrash

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject

/** Профиль — только список пакетов. Сам по себе он ничего не удаляет. */
data class Profile(val name: String, val packages: Set<String>)

fun parseProfiles(text: String?): List<Profile> = runCatching {
    val array = JSONArray(text ?: "[]")
    (0 until array.length()).map { i ->
        val o = array.getJSONObject(i)
        val packages = o.getJSONArray("packages")
        Profile(o.getString("name"), (0 until packages.length()).mapTo(LinkedHashSet()) { packages.getString(it) })
    }
}.getOrDefault(emptyList())

fun profilesJson(profiles: List<Profile>): String {
    val array = JSONArray()
    profiles.forEach { array.put(JSONObject().put("name", it.name).put("packages", JSONArray(it.packages.toList()))) }
    return array.toString()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfilesSheet(
    profiles: List<Profile>,
    picked: Set<String>,
    appNames: Map<String, String>,
    onChange: (List<Profile>) -> Unit,
    onSelect: (Profile) -> Unit,
    onDismiss: () -> Unit
) {
    var expanded by remember { mutableIntStateOf(-1) }
    // null — диалог закрыт, -1 — новый профиль, иначе номер переименуемого.
    var editing by remember { mutableStateOf<Int?>(null) }
    var deleting by remember { mutableStateOf<Int?>(null) }
    fun replace(index: Int, profile: Profile) = onChange(profiles.mapIndexed { i, old -> if (i == index) profile else old })

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(
            Modifier.fillMaxWidth().closeOnSwipeDown(onDismiss).verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(L("Профили очистки", "Cleanup profiles", "Tozalash profillari"), style = MaterialTheme.typography.headlineSmall)
            Text(L("Это списки приложений. Без подтверждения ничего не удаляется.",
                "These are app lists. Nothing is removed without confirmation.",
                "Bular ilovalar ro‘yxati. Tasdiqlamasdan hech narsa o‘chirilmaydi."),
                style = MaterialTheme.typography.bodySmall)
            Button({ editing = -1 }, Modifier.fillMaxWidth()) {
                Text(L("Новый профиль", "New profile", "Yangi profil") + if (picked.isNotEmpty()) " (${picked.size})" else "")
            }
            if (profiles.isEmpty()) Text(L("Профилей пока нет. Отметьте приложения в списке и создайте первый.",
                "No profiles yet. Select apps in the list and create one.",
                "Hali profil yo‘q. Ro‘yxatdan ilovalarni belgilab, profil yarating."))
            profiles.forEachIndexed { index, profile ->
                Surface(
                    modifier = Modifier.fillMaxWidth().appear(index.coerceAtMost(6)),
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Column(Modifier.animateContentSize()) {
                        Text(
                            "${profile.name} · ${profile.packages.size}",
                            Modifier.fillMaxWidth().clickable { expanded = if (expanded == index) -1 else index }.padding(16.dp),
                            style = MaterialTheme.typography.titleMedium
                        )
                        if (expanded == index) Column(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)) {
                            profile.packages.forEach { pkg ->
                                Row {
                                    Column(Modifier.weight(1f).padding(vertical = 6.dp)) {
                                        Text(appNames[pkg] ?: pkg)
                                        Text(pkg, style = MaterialTheme.typography.bodySmall)
                                    }
                                    TextButton({ replace(index, profile.copy(packages = profile.packages - pkg)) }) {
                                        Text(L("Убрать", "Remove", "Olib tashlash"))
                                    }
                                }
                            }
                            FilledTonalButton({ onSelect(profile) }, Modifier.fillMaxWidth(), enabled = profile.packages.isNotEmpty()) {
                                Text(L("Выделить в списке", "Select in list", "Ro‘yxatda belgilash"))
                            }
                            if (picked.isNotEmpty()) FilledTonalButton(
                                { replace(index, profile.copy(packages = profile.packages + picked)) }, Modifier.fillMaxWidth()
                            ) { Text(L("Добавить выбранные", "Add selected", "Tanlanganlarni qo‘shish") + " (${picked.size})") }
                            Row {
                                TextButton({ editing = index }) { Text(L("Переименовать", "Rename", "Nomini o‘zgartirish")) }
                                TextButton({ deleting = index }) { Text(L("Удалить профиль", "Delete profile", "Profilni o‘chirish")) }
                            }
                        }
                    }
                }
            }
        }
    }

    editing?.let { index ->
        var name by remember(index) { mutableStateOf(profiles.getOrNull(index)?.name.orEmpty()) }
        AlertDialog(
            onDismissRequest = { editing = null },
            title = { Text(L("Название профиля", "Profile name", "Profil nomi")) },
            text = { OutlinedTextField(name, { name = it.take(40) }, singleLine = true) },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (index < 0) onChange(profiles + Profile(name.trim(), picked))
                        else profiles.getOrNull(index)?.let { replace(index, it.copy(name = name.trim())) }
                        editing = null
                    },
                    enabled = name.isNotBlank()
                ) { Text("OK") }
            },
            dismissButton = { TextButton({ editing = null }) { Text(L("Отмена", "Cancel", "Bekor qilish")) } }
        )
    }
    deleting?.let { index ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text(L("Удалить профиль?", "Delete profile?", "Profil o‘chirilsinmi?")) },
            text = { Text(L("Приложения на телефоне останутся.", "Apps stay on your phone.", "Ilovalar telefonda qoladi.")) },
            confirmButton = {
                TextButton({
                    onChange(profiles.filterIndexed { i, _ -> i != index })
                    deleting = null
                    expanded = -1
                }) { Text(L("Да", "Yes", "Ha")) }
            },
            dismissButton = { TextButton({ deleting = null }) { Text(L("Отмена", "Cancel", "Bekor qilish")) } }
        )
    }
}
