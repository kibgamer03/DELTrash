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

class HelpTopic(
    val titleRu: String, val titleEn: String, val titleUz: String,
    val bodyRu: String, val bodyEn: String, val bodyUz: String
)

val helpExtra = listOf(
    HelpTopic("Shizuku не подключается", "Shizuku does not connect", "Shizuku ulanmayapti",
        "Откройте Shizuku и проверьте, что служба запущена. Затем разрешите доступ для DELTrash. После перезагрузки телефона службу нужно запустить снова.",
        "Open Shizuku and check that the service is running. Then allow access for DELTrash. After a phone reboot, start the service again.",
        "Shizuku’ni ochib, xizmat ishlayotganini tekshiring. So‘ng DELTrash’ga ruxsat bering. Telefon qayta yoqilgach, xizmatni yana ishga tushiring."),
    HelpTopic("Что можно удалять", "What is safe to remove", "Nimani o‘chirsa bo‘ladi",
        "Читайте описание и метку в карточке приложения. Если приложение не проверено, поищите информацию о нём. Удаляйте по одному и проверяйте телефон.",
        "Read the description and the label on the app card. If an app is unverified, look it up. Remove one at a time and check your phone.",
        "Ilova kartasidagi tavsif va belgini o‘qing. Ilova tekshirilmagan bo‘lsa, u haqida qidiring. Bittadan o‘chirib, telefonni tekshiring."),
    HelpTopic("Восстановление", "Restoring apps", "Ilovalarni tiklash",
        "Удалённое системное приложение можно восстановить из его карточки или из истории. Удалённые пользовательские приложения нужно устанавливать заново.",
        "A removed system app can be restored from its card or from history. Removed user apps must be installed again.",
        "O‘chirilgan tizim ilovasini kartasidan yoki tarixdan tiklash mumkin. Foydalanuvchi ilovalarini qayta o‘rnatish kerak."),
    HelpTopic("Избранное и поиск", "Favorites and search", "Sevimlilar va qidiruv",
        "Добавляйте приложения в избранное из карточки. Список можно искать по названию или имени пакета и сортировать.",
        "Add apps to favorites from their card. You can search the list by name or package name and sort it.",
        "Ilovalarni kartasidan sevimlilarga qo‘shing. Ro‘yxatdan nom yoki paket nomi bo‘yicha qidirish va saralash mumkin."),
    HelpTopic("История", "History", "Tarix",
        "Историю можно сохранить в файл и загрузить обратно. Импорт меняет только журнал и ничего не удаляет и не восстанавливает.",
        "History can be saved to a file and loaded back. Import only changes the log and never removes or restores anything.",
        "Tarixni faylga saqlab, qayta yuklash mumkin. Import faqat jurnalni o‘zgartiradi, hech narsani o‘chirmaydi va tiklamaydi."),
    HelpTopic("DELTrash AI", "DELTrash AI", "DELTrash AI", "Необязательный помощник объясняет приложение и его разрешения. Добавьте свой ключ Gemini в настройках, выберите модель и нажмите кнопку DELTrash AI в карточке. Он ничего не удаляет и может ошибаться. Не пишите личную информацию.", "An optional assistant that explains an app and its permissions. Add your own Gemini key in settings, choose a model and tap DELTrash AI on an app card. It removes nothing and can be wrong. Do not type personal information.", "Ixtiyoriy yordamchi ilova va uning ruxsatlarini tushuntiradi. Sozlamalarda Gemini kalitingizni qo‘shing, model tanlang va ilova kartasida DELTrash AI tugmasini bosing. U hech narsani o‘chirmaydi va xato qilishi mumkin. Shaxsiy ma’lumot yozmang.")
)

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
        Spacer(Modifier.height(12.dp))
        helpExtra.forEachIndexed { index, topic ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = groupedShape(index, helpExtra.size),
                color = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(L(topic.titleRu, topic.titleEn, topic.titleUz), style = MaterialTheme.typography.titleMedium)
                    Text(L(topic.bodyRu, topic.bodyEn, topic.bodyUz), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}
