package com.example.deltrash

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

private val StepLine = Regex("^(\\d+)[.)、．]\\s*(.+)$")

@Composable
fun HelpScreen() {
    val text = L("DELTrash удаляет приложения через Shizuku без root.\n\n1. Установите Shizuku.\n2. Настройки → О телефоне → 7 раз нажмите на номер сборки (версию ОС).\n3. «Для разработчиков» → включите «Отладка по USB» и «Отладка по Wi‑Fi» (Android 11+). На Xiaomi также «Отладка по USB (настройки безопасности)».\n4. В Shizuku нажмите «Сопряжение» и введите код из настроек отладки по Wi‑Fi.\n5. Нажмите «Запустить» и разрешите доступ DELTrash. После перезагрузки запустите снова.",
        "DELTrash removes apps through Shizuku, no root needed.\n\n1. Install Shizuku.\n2. Settings → About phone → tap the build number (OS version) 7 times.\n3. Developer options → enable USB debugging and Wireless debugging (Android 11+). On Xiaomi also USB debugging (Security settings).\n4. In Shizuku tap Pairing and enter the code from Wireless debugging.\n5. Tap Start and allow DELTrash. Start it again after a reboot.",
        "DELTrash ilovalarni Shizuku orqali root’siz o‘chiradi.\n\n1. Shizuku’ni o‘rnating.\n2. Sozlamalar → Telefon haqida → yig‘ma raqamini (OT versiyasini) 7 marta bosing.\n3. Dasturchi sozlamalarida USB va Wi‑Fi orqali nosozliklarni tuzatishni yoqing (Android 11+). Xiaomi’da xavfsizlik sozlamalari bandini ham yoqing.\n4. Shizuku’da juftlashni bosib, kodni kiriting.\n5. Ishga tushiring va DELTrash’ga ruxsat bering. Qayta yoqilgach, yana ishga tushiring.")
    // Строки с номером показываются карточками шагов, остальные (в т. ч. после перевода) — обычным текстом.
    val lines = remember(text) {
        text.lines().filter { it.isNotBlank() }.map { it to StepLine.find(it.trim()) }
    }
    val stepCount = lines.count { it.second != null }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(GroupGap)
    ) {
        var step = 0
        lines.forEach { (line, match) ->
            if (match == null) {
                Text(line, Modifier.padding(horizontal = 8.dp, vertical = 12.dp), style = MaterialTheme.typography.bodyLarge)
            } else {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = groupedShape(step++, stepCount),
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                            Box(Modifier.size(32.dp), contentAlignment = Alignment.Center) {
                                Text(match.groupValues[1], style = MaterialTheme.typography.labelLarge)
                            }
                        }
                        Text(match.groupValues[2], Modifier.weight(1f).padding(top = 4.dp),
                            style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}
