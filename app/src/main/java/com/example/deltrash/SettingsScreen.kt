package com.example.deltrash

import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

/** Заголовок в верхней панели для внутренней страницы настроек. */
fun settingsTitle(page: String): String? = when (page) {
    "language" -> L("Язык приложения", "App language", "Ilova tili")
    "appearance" -> L("Внешний вид", "Appearance", "Tashqi ko‘rinish")
    "faq" -> "FAQ"
    "history" -> L("История", "History", "Tarix")
    "about" -> L("О DELTrash", "About DELTrash", "DELTrash haqida")
    "ai" -> "DELTrash AI"
    else -> null
}

@Composable
fun SettingsScreen(
    page: String,
    appVersion: String,
    onPageChange: (String) -> Unit,
    onLanguage: (String) -> Unit,
    onAppearance: (String) -> Unit,
    onPalette: (Boolean, Int) -> Unit,
    history: List<HistoryItem>,
    removedPackages: Set<String>,
    onOpenHistory: (HistoryItem) -> Unit,
    icon: @Composable (String) -> Unit,
    onImport: suspend (List<HistoryItem>) -> Boolean
) {
    var expandedFaq by rememberSaveable { mutableIntStateOf(-1) }
    // У каждой страницы своя прокрутка: переход не дёргает высоту и положение содержимого.
    val pages = rememberSaveableStateHolder()
    AnimatedContent(
        targetState = page,
        modifier = Modifier.fillMaxSize(),
        transitionSpec = { sharedAxis(forward = targetState != "home") },
        label = "settings-page"
    ) { current ->
        pages.SaveableStateProvider(current) {
            // История длинная, поэтому у неё свой ленивый список.
            if (current == "history") HistoryPage(history, removedPackages, onOpenHistory, icon, onImport)
            else Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(GroupGap)
            ) {
                when (current) {
                    "home" -> HomePage(onPageChange)
                    "ai" -> AiSettingsPage()
                    "language" -> LanguagePage(onLanguage)
                    "appearance" -> AppearancePage(onAppearance, onPalette)
                    "faq" -> FaqPage(expandedFaq) { expandedFaq = if (expandedFaq == it) -1 else it }
                    "about" -> AboutPage(appVersion)
                }
            }
        }
    }
}

@Composable
private fun HomePage(open: (String) -> Unit) {
    SectionLabel(L("Персонализация", "Personalization", "Shaxsiylashtirish"))
    SettingsEntry(Icons.Default.Place, L("Язык", "Language", "Til"),
        languages.firstOrNull { it.first == lang }?.second ?: lang,
        groupedShape(0, 2)) { open("language") }
    SettingsEntry(Icons.Default.Face, L("Внешний вид", "Appearance", "Tashqi ko‘rinish"),
        L("Тема и динамические цвета", "Theme and dynamic colors", "Mavzu va dinamik ranglar"),
        groupedShape(1, 2)) { open("appearance") }
    SettingsEntry(Icons.Default.Build, "DELTrash AI",
        L("Ключ и модель Gemini", "Gemini key and model", "Gemini kaliti va modeli"),
        groupedShape(0, 1)) { open("ai") }
    SectionLabel(L("Информация", "Information", "Ma’lumot"))
    SettingsEntry(Icons.Default.DateRange, L("История", "History", "Tarix"),
        L("Что и когда удаляли", "What was removed and when", "Nima va qachon o‘chirilgan"),
        groupedShape(0, 3)) { open("history") }
    SettingsEntry(Icons.Default.Star, "FAQ",
        L("Ответы на частые вопросы", "Frequently asked questions", "Ko‘p beriladigan savollar"),
        groupedShape(1, 3)) { open("faq") }
    SettingsEntry(Icons.Default.Info, L("О DELTrash", "About DELTrash", "DELTrash haqida"),
        L("Информация о приложении", "App information", "Ilova haqida ma’lumot"),
        groupedShape(2, 3)) { open("about") }
}

@Composable
private fun PageHint(text: String) {
    Text(text, Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun LanguagePage(onLanguage: (String) -> Unit) {
    PageHint(L("Выберите язык интерфейса DELTrash.", "Choose the DELTrash interface language.", "DELTrash interfeysi tilini tanlang."))
    Surface(Modifier.fillMaxWidth(), shape = groupedShape(0, 1), color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Row(Modifier.toggleable(value = autoTranslate, role = Role.Switch) { autoTranslate = it }.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f).padding(end = 12.dp)) {
                Text(L("Автоматический перевод", "Automatic translation", "Avtomatik tarjima"), style = MaterialTheme.typography.titleSmall)
                Text(L("Текст отправляется в Google Translate или MyMemory", "Text is sent to Google Translate or MyMemory", "Matn Google Translate yoki MyMemory’ga yuboriladi"),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(checked = autoTranslate, onCheckedChange = null)
        }
    }
    // Место под индикатор занято всегда, чтобы список языков не прыгал.
    Box(Modifier.fillMaxWidth().height(12.dp)) {
        if (autoTranslate && lang !in listOf("ru", "en", "uz") && pack.isEmpty()) {
            LinearProgressIndicator(Modifier.fillMaxWidth())
        }
    }
    languages.forEachIndexed { index, (code, name) ->
        SelectRow(lang == code, name, null, groupedShape(index, languages.size)) { onLanguage(code) }
    }
}

@Composable
private fun AppearancePage(onAppearance: (String) -> Unit, onPalette: (Boolean, Int) -> Unit) {
    PageHint(L("Настройте оформление приложения.", "Customize the app's look and feel.", "Ilova ko‘rinishini sozlang."))
    SectionLabel(L("ТЕМА", "THEME", "MAVZU"))
    val themes = listOf(
        Triple("system", L("Как в системе", "System default", "Tizim kabi"), L("Следовать настройкам Android", "Follow Android settings", "Android sozlamalariga amal qilish")),
        Triple("light", L("Светлая", "Light", "Yorug‘"), L("Всегда светлая тема", "Always use light theme", "Doim yorug‘ mavzu")),
        Triple("dark", L("Тёмная", "Dark", "Qorong‘i"), L("Всегда тёмная тема", "Always use dark theme", "Doim qorong‘i mavzu"))
    )
    themes.forEachIndexed { index, (value, title, subtitle) ->
        SelectRow(appearanceMode == value, title, subtitle, groupedShape(index, themes.size)) { onAppearance(value) }
    }
    SectionLabel(L("ЦВЕТА", "COLORS", "RANGLAR"))
    ColorPicker(onPalette)
}

@Composable
private fun FaqPage(expanded: Int, onToggle: (Int) -> Unit) {
    PageHint(L("Короткие ответы о работе DELTrash.", "Quick answers about DELTrash.", "DELTrash haqida qisqa javoblar."))
    val questions = listOf(
        L("Нужен ли Root?", "Do I need root access?", "Root kerakmi?") to
            L("Нет. DELTrash использует Shizuku для выполнения команд с привилегиями оболочки Android. Root не требуется.", "No. DELTrash uses Shizuku to run commands with Android shell privileges. Root is not required.", "Yo‘q. DELTrash Android shell huquqlari bilan buyruqlarni bajarish uchun Shizuku’dan foydalanadi. Root kerak emas."),
        L("Зачем нужен Shizuku?", "Why is Shizuku required?", "Shizuku nima uchun kerak?") to
            L("Shizuku предоставляет DELTrash доступ к системным операциям. Запустите Shizuku и выдайте приложению разрешение.", "Shizuku provides DELTrash access to system operations. Start Shizuku and grant permission to the app.", "Shizuku DELTrash’ga tizim amallariga kirish imkonini beradi. Shizuku’ni ishga tushiring va ilovaga ruxsat bering."),
        L("Почему не отображается описание приложения?", "Why is an app description missing?", "Nega ilova tavsifi ko‘rinmayapti?") to
            L("Описания загружаются из базы Universal Android Debloater. Проверьте подключение к интернету и попробуйте открыть карточку ещё раз.", "Descriptions come from the Universal Android Debloater database. Check your internet connection and open the app details again.", "Tavsiflar Universal Android Debloater bazasidan olinadi. Internetni tekshiring va ilova tafsilotlarini qayta oching."),
        L("Можно ли восстановить удалённое приложение?", "Can I restore a removed app?", "O‘chirilgan ilovani tiklash mumkinmi?") to
            L("DELTrash может восстановить системные пакеты, удалённые для текущего пользователя. Обычные пользовательские приложения таким способом восстановить нельзя.", "DELTrash can restore system packages uninstalled for the current user. Regular user apps cannot be restored this way.", "DELTrash joriy foydalanuvchi uchun o‘chirilgan tizim paketlarini tiklay oladi. Oddiy foydalanuvchi ilovalarini bu usulda tiklab bo‘lmaydi."),
        L("Почему Shizuku нужно запускать после перезагрузки?", "Why must Shizuku be started after reboot?", "Nega qayta yuklangandan keyin Shizuku’ni ishga tushirish kerak?") to
            L("После перезагрузки Android беспроводная отладка и служба Shizuku могут остановиться. Запустите Shizuku снова и повторно откройте DELTrash.", "After reboot, Android wireless debugging and the Shizuku service may stop. Start Shizuku again and reopen DELTrash.", "Qayta yuklangandan so‘ng Android simsiz nosozliklarni tuzatish va Shizuku xizmati to‘xtashi mumkin. Shizuku’ni qayta ishga tushiring va DELTrash’ni oching."),
        L("Что отправляется в интернет?", "What is sent over the internet?", "Internetga nima yuboriladi?") to
            L("База описаний один раз скачивается с GitHub. Если включить автоперевод, тексты уходят в Google Translate или MyMemory. DELTrash AI отправляет в Google Gemini данные открытого приложения и ваши вопросы. Эти сервисы видят и ваш IP-адрес.", "The description database is downloaded once from GitHub. With automatic translation on, texts go to Google Translate or MyMemory. DELTrash AI sends data about the opened app and your questions to Google Gemini. These services also see your IP address.", "Tavsiflar bazasi GitHub’dan bir marta yuklanadi. Avtotarjima yoqilsa, matnlar Google Translate yoki MyMemory’ga yuboriladi. DELTrash AI ochilgan ilova ma’lumotlari va savollaringizni Google Gemini’ga yuboradi. Bu xizmatlar IP-manzilingizni ham ko‘radi."),
        L("Как отключить передачу данных?", "How do I stop data being sent?", "Ma’lumot yuborilishini qanday o‘chiraman?") to
            L("Автоперевод выключается в настройках языка, по умолчанию он выключен. ИИ выключается в настройках DELTrash AI. Загрузку базы можно запретить только ограничив приложению доступ в интернет средствами телефона.", "Turn off automatic translation in the language settings; it is off by default. Turn off AI in the DELTrash AI settings. The database download can only be stopped by blocking the app’s internet access in your phone settings.", "Avtotarjima til sozlamalarida o‘chiriladi, u odatda o‘chiq. AI DELTrash AI sozlamalarida o‘chiriladi. Baza yuklanishini faqat telefon sozlamalarida ilovaga internetni taqiqlab to‘xtatish mumkin."),
        L("Что шифруется?", "What is encrypted?", "Nima shifrlanadi?") to
            L("Запросы идут по HTTPS. API-ключ Gemini зашифрован через Android Keystore. История, избранное, профили, ответы ИИ и экспортированные файлы отдельно не шифруются.", "Requests use HTTPS. The Gemini API key is encrypted with Android Keystore. History, favorites, profiles, AI answers and exported files are not separately encrypted.", "So‘rovlar HTTPS orqali yuboriladi. Gemini API kaliti Android Keystore bilan shifrlanadi. Tarix, sevimlilar, profillar, AI javoblari va eksport fayllari alohida shifrlanmaydi."),
        L("Удалятся ли данные приложения?", "Is app data lost on removal?", "O‘chirishda ilova ma’lumotlari yo‘qoladimi?") to
            L("Да. Восстановление возвращает системное приложение, но не его прежние данные.", "Yes. Restoring brings back a system app, not its old data.", "Ha. Tiklash tizim ilovasini qaytaradi, lekin eski ma’lumotlarini emas."),
        L("Что такое профиль очистки?", "What is a cleanup profile?", "Tozalash profili nima?") to
            L("Сохранённый список приложений. Он только отмечает их, удаление вы подтверждаете сами.", "A saved list of apps. It only selects them; you confirm any removal yourself.", "Saqlangan ilovalar ro‘yxati. U faqat belgilaydi, o‘chirishni o‘zingiz tasdiqlaysiz.")
    )
    questions.forEachIndexed { index, (question, answer) ->
        val open = expanded == index
        val turn = animateFloatAsState(if (open) 180f else 0f, tween(220), label = "faq-arrow")
        Surface(
            onClick = { onToggle(index) },
            modifier = Modifier.fillMaxWidth(),
            shape = groupedShape(index, questions.size),
            color = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Column(Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(question, Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
                    Icon(Icons.Default.KeyboardArrowDown, null,
                        Modifier.graphicsLayer { rotationZ = turn.value },
                        tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                AnimatedVisibility(
                    visible = open,
                    enter = expandVertically(tween(240)) + fadeIn(tween(180, delayMillis = 60)),
                    exit = shrinkVertically(tween(200)) + fadeOut(tween(100))
                ) {
                    Text(answer, Modifier.padding(top = 8.dp), style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun AboutPage(appVersion: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.secondaryContainer
    ) {
        Column(Modifier.fillMaxWidth().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Default.Delete, null, Modifier.size(48.dp))
            Text("DELTrash", style = MaterialTheme.typography.headlineMedium)
            Text("v$appVersion", style = MaterialTheme.typography.labelLarge)
        }
    }
    SectionLabel(L("О приложении", "About the app", "Ilova haqida"))
    PageHint(
        L("DELTrash помогает управлять предустановленными и системными приложениями Android через Shizuku без Root. Перед удалением проверяйте назначение каждого пакета: удаление системных компонентов может повлиять на работу устройства.",
            "DELTrash helps manage preinstalled and system Android apps through Shizuku without root. Check what each package does before removing it: removing system components may affect your device.",
            "DELTrash oldindan o‘rnatilgan va tizim Android ilovalarini Shizuku orqali rootsiz boshqarishga yordam beradi. O‘chirishdan oldin har bir paket vazifasini tekshiring: tizim komponentlarini o‘chirish qurilmaga ta’sir qilishi mumkin.")
    )
    SettingsEntry(Icons.Default.Info, L("Версия", "Version", "Versiya"), appVersion, groupedShape(0, 1))
}
