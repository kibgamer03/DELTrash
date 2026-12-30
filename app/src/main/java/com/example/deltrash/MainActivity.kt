@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class
)

package com.example.deltrash

import android.content.*
import android.content.pm.*
import android.widget.Toast
import android.os.*
import android.net.Uri
import org.json.JSONObject
import java.io.File
import java.net.URL
import java.net.URLEncoder
import org.json.JSONArray
import android.graphics.Bitmap
import android.graphics.Canvas
import android.util.LruCache
import androidx.activity.*
import androidx.activity.compose.PredictiveBackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.outlined.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.*
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import rikka.shizuku.Shizuku

var lang by mutableStateOf("ru")
var autoTranslate by mutableStateOf(false)
var pack by mutableStateOf(mapOf<String, String>())
var appearanceMode by mutableStateOf("system")
var dynamicColorsEnabled by mutableStateOf(true)
var wallpaperStyle by mutableIntStateOf(0)
var basicColor by mutableIntStateOf(0)
fun L(ru: String, en: String, uz: String) = when (lang) { "ru" -> ru; "en" -> en; "uz" -> uz; else -> pack[en] ?: en }

val languages = listOf("ru" to "Русский", "en" to "English", "uz" to "O‘zbekcha", "kk" to "Қазақша",
    "ky" to "Кыргызча", "tg" to "Тоҷикӣ", "tk" to "Türkmençe", "az" to "Azərbaycanca", "tr" to "Türkçe",
    "uk" to "Українська", "de" to "Deutsch", "fr" to "Français", "es" to "Español", "pt" to "Português",
    "it" to "Italiano", "pl" to "Polski", "ar" to "العربية", "fa" to "فارسی", "hi" to "हिन्दी",
    "zh-CN" to "中文", "ja" to "日本語", "ko" to "한국어")

data class App(
    val pkg: String,
    val name: String,
    val removed: Boolean,
    val system: Boolean,
    val normalizedName: String = name.lowercase(),
    val normalizedPackage: String = pkg.lowercase(),
    val size: Long = 0,
    val installed: Long = 0
)

val tips get() = mapOf(
    "com.xiaomi.mipicks" to L("Магазин GetApps от Xiaomi, часто показывает рекламу", "Xiaomi GetApps store, often shows ads", "Xiaomi GetApps do‘koni, ko‘p reklama ko‘rsatadi"),
    "com.miui.hybrid" to L("Быстрые приложения Xiaomi", "Xiaomi quick apps", "Xiaomi tezkor ilovalari"),
    "com.miui.hybrid.accessory" to L("Дополнение к быстрым приложениям Xiaomi", "Add-on for Xiaomi quick apps", "Xiaomi tezkor ilovalariga qo‘shimcha"),
    "com.miui.yellowpage" to L("«Жёлтые страницы» Xiaomi", "Xiaomi Yellow Pages", "Xiaomi «Sariq sahifalar»"),
    "com.miui.bugreport" to L("Отправка отчётов об ошибках Xiaomi", "Xiaomi bug reporting", "Xiaomi xatolik hisobotlari"),
    "com.miui.msa.global" to L("Реклама в системе Xiaomi", "System ads on Xiaomi", "Xiaomi tizim reklamasi"),
    "com.miui.analytics" to L("Сбор статистики Xiaomi", "Xiaomi analytics", "Xiaomi statistika yig‘ishi"),
    "com.miui.analytics.go" to L("Сбор статистики Xiaomi", "Xiaomi analytics", "Xiaomi statistika yig‘ishi"),
    "com.facebook.appmanager" to L("Фоновое обновление приложений Facebook", "Background updater for Facebook apps", "Facebook ilovalarini fonda yangilash"),
    "com.facebook.services" to L("Фоновые службы Facebook", "Facebook background services", "Facebook fon xizmatlari"),
    "com.facebook.system" to L("Установщик Facebook", "Facebook installer", "Facebook o‘rnatuvchisi")
) + extraBloat.associate { it.pkg to L(it.ru, it.en, it.uz) }
// Описания пакетов, которые не входят в рекомендации
val info get() = mapOf(
    "com.android.systemui" to L("Шторка, панель состояния и навигация. Удалять нельзя.", "Status bar and navigation. Do not remove.", "Holat paneli va navigatsiya. O‘chirmang."),
    "com.android.settings" to L("Настройки телефона. Удалять нельзя.", "Phone settings. Do not remove.", "Telefon sozlamalari. O‘chirmang."),
    "com.miui.home" to L("Рабочий стол Xiaomi. Удалять нельзя.", "Xiaomi launcher. Do not remove.", "Xiaomi ish stoli. O‘chirmang."),
    "com.miui.securitycenter" to L("Приложение «Безопасность» Xiaomi. Без него система может не загрузиться.", "Xiaomi Security. The system may not boot without it.", "Xiaomi Xavfsizlik. Usiz tizim yuklanmasligi mumkin."),
    "com.google.android.gms" to L("Сервисы Google Play: уведомления, вход в аккаунт и многое другое.", "Google Play services: notifications, sign-in and more.", "Google Play xizmatlari: bildirishnomalar, hisobga kirish va boshqalar."),
    "com.android.vending" to L("Магазин Google Play.", "Google Play Store.", "Google Play do‘koni."),
    "com.google.android.youtube" to L("YouTube. Удалите, если не пользуетесь.", "YouTube. Remove if unused.", "YouTube. Ishlatmasangiz o‘chiring."),
    "com.google.android.apps.maps" to L("Google Карты. Без них может не работать навигация в других приложениях.", "Google Maps. Other apps may lose navigation without it.", "Google Xaritalar. Usiz boshqa ilovalarda navigatsiya ishlamasligi mumkin."),
    "com.miui.player" to L("Музыкальный плеер Xiaomi.", "Xiaomi music player.", "Xiaomi musiqa pleyeri."),
    "com.miui.videoplayer" to L("Видеоплеер Xiaomi.", "Xiaomi video player.", "Xiaomi video pleyeri.")
)
val locked = setOf("android", "com.android.systemui", "com.android.settings", "com.android.phone",
    "com.miui.home", "com.miui.securitycenter", "com.google.android.gms", "com.android.vending",
    "com.google.android.packageinstaller", "com.miui.packageinstaller",
    "com.google.android.permissioncontroller", "com.android.permissioncontroller",
    "com.google.android.webview")

class MainActivity : ComponentActivity() {
    // LRU-кэш ограничен объёмом bitmap-памяти: 1/8 heap, от 20 до 40 MiB.
    private val appIconCache = object : LruCache<String, Bitmap>(
        (Runtime.getRuntime().maxMemory() / 8)
            .coerceIn(20L * 1024 * 1024, 40L * 1024 * 1024).toInt()
    ) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
    }
    private val appIconLock = Any()
    // Иконки загружаются только для актуальных элементов списка.
    // При уходе строки с экрана ожидание семафора отменяется вместе с produceState,
    // поэтому быстрый fling не оставляет длинную очередь ненужных запросов.
    private val iconLoadSemaphore = Semaphore(3)

    private suspend fun loadCachedAppIcon(pkg: String): Bitmap? = withContext(Dispatchers.IO) {
        synchronized(appIconLock) {
            appIconCache.get(pkg)?.let { return@withContext it }
        }

        iconLoadSemaphore.withPermit {
            // Повторная проверка после получения разрешения исключает параллельную
            // повторную загрузку одного пакета без фоновых задач, переживающих строку.
            synchronized(appIconLock) {
                appIconCache.get(pkg)?.let { return@withPermit it }
            }

            val loaded = runCatching {
                val drawable = packageManager
                    .getApplicationInfo(pkg, PackageManager.MATCH_UNINSTALLED_PACKAGES)
                    .loadIcon(packageManager)
                Bitmap.createBitmap(144, 144, Bitmap.Config.ARGB_8888).also { bitmap ->
                    drawable.setBounds(0, 0, 144, 144)
                    drawable.draw(Canvas(bitmap))
                    // Заранее отправляет bitmap в GPU, не задерживая первый кадр строки.
                    bitmap.prepareToDraw()
                }
            }.getOrNull() ?: return@withPermit null

            synchronized(appIconLock) {
                appIconCache.get(pkg) ?: loaded.also { appIconCache.put(pkg, it) }
            }
        }
    }
    private var service by mutableStateOf<IUserService?>(null)
    private var needAccess by mutableStateOf(false)

    // База описаний Universal Android Debloater: скачивается один раз и хранится на телефоне
    private var db by mutableStateOf<JSONObject?>(null)

    private suspend fun loadDb() = withContext(Dispatchers.IO) {
        runCatching {
            val file = File(filesDir, "uad.json")
            val cached = runCatching { JSONObject(file.readText()) }.getOrNull()
            if (cached != null && cached.length() > 1000) cached else {
                val c = URL("https://raw.githubusercontent.com/Universal-Debloater-Alliance/" +
                    "universal-android-debloater-next-generation/main/resources/assets/uad_lists.json").openConnection()
                c.connectTimeout = 10000; c.readTimeout = 20000
                val text = c.getInputStream().bufferedReader().use { it.readText() }
                JSONObject(text).also { check(it.length() > 1000); file.writeText(text) }
            }
        }.getOrNull()
    }

    private val args by lazy {
        Shizuku.UserServiceArgs(ComponentName(this, UserService::class.java))
            .daemon(false).processNameSuffix("shell").version(1)
    }
    private val connection = object : ServiceConnection {
        override fun onServiceConnected(n: ComponentName, b: IBinder) { service = IUserService.Stub.asInterface(b) }
        override fun onServiceDisconnected(n: ComponentName) { service = null }
    }
    private val onBinder = Shizuku.OnBinderReceivedListener { connect() }
    private val onPermission = Shizuku.OnRequestPermissionResultListener { _, _ -> connect() }

    private fun connect() {
        if (!Shizuku.pingBinder()) return
        if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED)
            Shizuku.bindUserService(args, connection)
        else {
            needAccess = true
            Shizuku.requestPermission(1)
        }
    }

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        lang = getPreferences(MODE_PRIVATE).getString("lang", "ru")!!
        autoTranslate = getPreferences(MODE_PRIVATE).getBoolean("autoTranslate", false)
        appearanceMode = getPreferences(MODE_PRIVATE).getString("appearance_mode", "system") ?: "system"
        dynamicColorsEnabled = getPreferences(MODE_PRIVATE).getBoolean("dynamic_colors", true)
        wallpaperStyle = getPreferences(MODE_PRIVATE).getInt("wallpaper_style", 0)
        basicColor = getPreferences(MODE_PRIVATE).getInt("basic_color", 0)
        // Не форсируем частоту дисплея: Android/HyperOS самостоятельно выбирает
        // подходящий режим и управляет frame pacing и энергопотреблением.
        enableEdgeToEdge()
        Shizuku.addRequestPermissionResultListener(onPermission)
        Shizuku.addBinderReceivedListenerSticky(onBinder)
        setContent {
            val systemDark = isSystemInDarkTheme()
            val dark = when (appearanceMode) {
                "light" -> false
                "dark" -> true
                else -> systemDark
            }
            // Значки системных панелей следуют теме приложения, а не только теме телефона.
            DisposableEffect(dark) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(
                        android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT
                    ) { dark },
                    navigationBarStyle = SystemBarStyle.auto(
                        android.graphics.Color.argb(0xE6, 0xFF, 0xFF, 0xFF),
                        android.graphics.Color.argb(0x80, 0x1B, 0x1B, 0x1B)
                    ) { dark }
                )
                onDispose {}
            }
            LaunchedEffect(lang, autoTranslate) {
                getPreferences(MODE_PRIVATE).edit().putBoolean("autoTranslate", autoTranslate).apply()
                pack = emptyMap()
                if (lang !in listOf("ru", "en", "uz")) pack = loadPack(lang)
            }
            DelTrashTheme(dark, dynamicColorsEnabled, wallpaperStyle, basicColor) { Screen() }
        }
    }

    override fun onDestroy() {
        Shizuku.removeBinderReceivedListener(onBinder)
        Shizuku.removeRequestPermissionResultListener(onPermission)
        super.onDestroy()
    }

    private fun load(): List<App> {
        // Даты установки одним запросом, а не по запросу на каждое приложение.
        val dates = runCatching {
            packageManager.getInstalledPackages(PackageManager.MATCH_UNINSTALLED_PACKAGES)
                .associate { it.packageName to it.firstInstallTime }
        }.getOrDefault(emptyMap())
        return packageManager.getInstalledApplications(PackageManager.MATCH_UNINSTALLED_PACKAGES)
            .filter { it.packageName != packageName && it.packageName != "moe.shizuku.privileged.api" }
            .map { App(it.packageName, it.loadLabel(packageManager).toString(),
                it.flags and ApplicationInfo.FLAG_INSTALLED == 0,
                it.flags and ApplicationInfo.FLAG_SYSTEM != 0,
                size = apkSize(it), installed = dates[it.packageName] ?: 0) }
            .filter { it.system || !it.removed }
            .sortedBy { it.normalizedName }
    }

    // Один запрос к PackageManager вместо IPC при каждой перерисовке заголовка.
    private val appVersion: String by lazy {
        runCatching {
            packageManager.getPackageInfo(packageName, 0).versionName ?: "—"
        }.getOrDefault("—")
    }

    @Composable
    private fun Screen() {
        var tab by rememberSaveable { mutableIntStateOf(0) }
        var settingsPage by rememberSaveable { mutableStateOf("home") }
        var apps by remember { mutableStateOf(emptyList<App>()) }
        val pickedState = remember { mutableStateOf(setOf<String>()) }
        var picked by pickedState
        val hasPicked by remember { derivedStateOf { pickedState.value.isNotEmpty() } }
        val onToggleSelection: (String, Boolean) -> Unit = remember(pickedState) {
            { pkg, selected ->
                pickedState.value = if (selected) pickedState.value + pkg
                else pickedState.value - pkg
            }
        }
        var query by rememberSaveable { mutableStateOf("") }
        // Фильтр «Удалённые» вкладки приложений переживает переход на другие вкладки.
        var removedFilter by rememberSaveable { mutableStateOf(false) }
        var removedView by remember { mutableStateOf(removedFilter && tab == 0) }
        var confirm by remember { mutableStateOf(false) }
        // Выбор до удаления из карточки: при отмене возвращаем его.
        var pickedBefore by remember { mutableStateOf<Set<String>?>(null) }
        // Действие из карточки: true — восстановить, false — удалить, null — по фильтру списка.
        var sheetRestore by remember { mutableStateOf<Boolean?>(null) }
        // Второе подтверждение для защищённых и непроверенных системных приложений.
        var riskyAsk by remember { mutableStateOf(false) }
        val guardedState = remember {
            mutableStateOf(getPreferences(MODE_PRIVATE).getStringSet("guarded", null).orEmpty().toSet())
        }
        var profiles by remember {
            mutableStateOf(parseProfiles(getPreferences(MODE_PRIVATE).getString("profiles", null)))
        }
        var showProfiles by rememberSaveable { mutableStateOf(false) }
        fun cancelConfirm() {
            confirm = false
            riskyAsk = false
            sheetRestore = null
            pickedBefore?.let { picked = it }
            pickedBefore = null
        }
        var busy by remember { mutableStateOf(false) }
        var report by remember { mutableStateOf("") }
        val scope = rememberCoroutineScope()
        var showSystem by rememberSaveable { mutableStateOf(true) }
        var opened by remember { mutableStateOf<App?>(null) }
        // Избранное лежит рядом с остальными настройками и переживает перезапуск.
        val favoritesState = remember {
            mutableStateOf(getPreferences(MODE_PRIVATE).getStringSet("favorites", null).orEmpty().toSet())
        }
        var onlyFavorites by rememberSaveable { mutableStateOf(false) }
        var sort by rememberSaveable { mutableIntStateOf(0) }
        fun toggleFavorite(pkg: String) {
            val old = favoritesState.value
            val new = if (pkg in old) old - pkg else old + pkg
            favoritesState.value = new
            getPreferences(MODE_PRIVATE).edit().putStringSet("favorites", new).apply()
            // Скрытое фильтром приложение не должно оставаться выбранным.
            if (onlyFavorites && pkg !in new) picked = picked - pkg
        }
        val onOpenApp: (App) -> Unit = remember { { app -> opened = app } }
        var loading by remember { mutableStateOf(true) }
        // Плашки появляются только после того, как база и Shizuku успели ответить: без мигания на старте.
        var dbChecked by remember { mutableStateOf(false) }
        var serviceChecked by remember { mutableStateOf(false) }
        val appsListState = rememberLazyListState()
        val recommendedListState = rememberLazyListState()
        val tabStates = rememberSaveableStateHolder()
        val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(
            rememberTopAppBarState()
        )
        LaunchedEffect(Unit) { apps = withContext(Dispatchers.IO) { load() }; loading = false }
        LaunchedEffect(opened) { if (db == null) db = loadDb(); dbChecked = true }
        LaunchedEffect(Unit) { delay(700); serviceChecked = true }

        // Что подтвердили: нужно для экрана результата и истории.
        var chosen by remember { mutableStateOf(emptyList<App>()) }
        var chosenRestore by remember { mutableStateOf(false) }
        var results by remember { mutableStateOf<List<OpResult>?>(null) }
        var history by remember { mutableStateOf(emptyList<HistoryItem>()) }
        val historyFile = remember { File(filesDir, "history.json") }
        LaunchedEffect(Unit) { history = withContext(Dispatchers.IO) { readHistory(historyFile) } }
        LaunchedEffect(report, busy) {
            if (report.isEmpty()) { results = null; return@LaunchedEffect }
            if (busy || results != null) return@LaunchedEffect
            val parsed = parseResults(report, chosen, apps, chosenRestore)
            results = parsed
            val time = System.currentTimeMillis()
            val done = parsed.filter { it.ok }.map { HistoryItem(it.app.pkg, it.app.name, chosenRestore, it.app.system, time) }
            if (done.isNotEmpty()) history = withContext(Dispatchers.IO) { appendHistory(historyFile, done) }
        }

        fun selectTab(index: Int) {
            if (index == tab) {
                if (index == 3) settingsPage = "home"
                return
            }
            tab = index
            picked = emptySet()
            removedView = index == 0 && removedFilter
        }

        // «Назад»: окна → страница настроек → главная вкладка → выбор → поиск → фильтр → выход.
        val backProgress = remember { mutableFloatStateOf(0f) }
        var backFromLeft by remember { mutableStateOf(true) }
        fun goBack() {
            when {
                opened != null -> opened = null
                confirm -> cancelConfirm()
                report.isNotEmpty() -> report = ""
                tab == 3 && settingsPage != "home" -> settingsPage = "home"
                tab != 0 -> selectTab(0)
                picked.isNotEmpty() -> picked = emptySet()
                query.isNotEmpty() -> query = ""
                removedView -> { removedView = false; removedFilter = false }
                onlyFavorites -> onlyFavorites = false
            }
        }
        // Пока идёт жест, страница слегка отъезжает за пальцем. На главном экране анимацию даёт система.
        PredictiveBackHandler(
            enabled = opened != null || confirm || report.isNotEmpty() ||
                tab != 0 || hasPicked || query.isNotEmpty() || removedView || onlyFavorites
        ) { events ->
            fun settle() = scope.launch {
                animate(backProgress.floatValue, 0f, animationSpec = tween(220)) { value, _ -> backProgress.floatValue = value }
            }
            try {
                events.collect {
                    backFromLeft = it.swipeEdge == BackEventCompat.EDGE_LEFT
                    if (tab != 0) backProgress.floatValue = it.progress
                }
                goBack()
                settle()
            } catch (e: CancellationException) {
                settle()
                throw e
            }
        }

        fun run(restore: Boolean) = scope.launch {
            val s = service ?: return@launch
            busy = true
            val targets = apps.filter { it.pkg in picked && (restore || isSafe(it)) }.map { it.pkg }
            report = withContext(Dispatchers.IO) {
                targets.joinToString("\n") { pkg ->
                    val cmd = if (restore) arrayOf("cmd", "package", "install-existing", "--user", "0", pkg)
                              else arrayOf("pm", "uninstall", "--user", "0", pkg)
                    "$pkg: " + runCatching { s.exec(cmd) }.getOrElse { it.message ?: L("ошибка", "error", "xato") }
                }
            }
            apps = withContext(Dispatchers.IO) { load() }
            picked = emptySet(); busy = false
        }

        val tipDescriptions = remember(lang, pack) { tips }
        val infoDescriptions = remember(lang, pack) { info }
        val recommendedPackages = remember(tipDescriptions) { tipDescriptions.keys }

        val titles = remember(lang, pack) {
            listOf(L("Приложения", "Apps", "Ilovalar"), L("Рекомендации", "Recommended", "Tavsiyalar"), L("Помощь", "Help", "Yordam"), L("Настройки", "Settings", "Sozlamalar"))
        }
        val icons = remember {
            listOf(Icons.AutoMirrored.Outlined.List, Icons.Outlined.Star, Icons.Outlined.Info, Icons.Outlined.Settings)
        }
        val selectedIcons = remember {
            listOf(Icons.AutoMirrored.Filled.List, Icons.Filled.Star, Icons.Filled.Info, Icons.Filled.Settings)
        }
        Scaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            topBar = {
                val page = if (tab == 3) settingsPage else "home"
                LargeTopAppBar(
                    navigationIcon = { BackButton(page != "home") { settingsPage = "home" } },
                    title = {
                        Column {
                            AnimatedContent(
                                targetState = settingsTitle(page) ?: titles[tab],
                                transitionSpec = { fadeIn(tween(180, delayMillis = 70)) togetherWith fadeOut(tween(70)) },
                                label = "top-bar-title"
                            ) { title ->
                                Text(title, style = MaterialTheme.typography.headlineSmall,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Text(
                                "DELTrash · v$appVersion",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    colors = TopAppBarDefaults.largeTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        scrolledContainerColor = MaterialTheme.colorScheme.surface
                    ),
                    scrollBehavior = scrollBehavior
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    tonalElevation = 0.dp
                ) {
                    titles.forEachIndexed { i, t ->
                        NavigationBarItem(
                            selected = tab == i,
                            onClick = { selectTab(i) },
                            icon = { Icon(if (tab == i) selectedIcons[i] else icons[i], null) },
                            label = { Text(t, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                        )
                    }
                }
            }
        ) { pad ->
            AnimatedContent(
                targetState = tab,
                modifier = Modifier.padding(pad).fillMaxSize()
                    .graphicsLayer {
                        val progress = backProgress.floatValue
                        scaleX = 1f - 0.08f * progress
                        scaleY = 1f - 0.08f * progress
                        translationX = (if (backFromLeft) 1f else -1f) * 24.dp.toPx() * progress
                    }
                    .padding(horizontal = 16.dp),
                transitionSpec = { fadeThrough() },
                label = "tabs"
            ) { current ->
                tabStates.SaveableStateProvider(current) {
                    when (current) {
                        2 -> HelpScreen()
                        3 -> SettingsScreen(
                            page = settingsPage,
                            appVersion = appVersion,
                            onPageChange = { settingsPage = it },
                            onLanguage = ::saveLanguage,
                            onAppearance = ::saveAppearanceMode,
                            onPalette = ::savePalette,
                            history = history,
                            removedPackages = remember(apps) { apps.filter { it.removed }.mapTo(HashSet()) { it.pkg } },
                            onOpenHistory = { item ->
                                if (!loading) opened = apps.firstOrNull { it.pkg == item.pkg }
                                    ?: App(item.pkg, item.name, removed = true, system = item.system)
                            },
                            icon = { AppIcon(it, 40) },
                            onImport = { items ->
                                val merged = withContext(Dispatchers.IO) { mergeHistory(historyFile, items) }
                                if (merged != null) history = merged
                                merged != null
                            }
                        )
                        else -> Column(Modifier.fillMaxSize()) {
                            // Уходящая вкладка сохраняет свой фильтр, пока гаснет.
                            val held = remember { booleanArrayOf(removedView) }
                            if (current == tab) held[0] = removedView
                            val viewRemoved = held[0]

                            Banner(
                                visible = service == null && serviceChecked,
                                icon = Icons.Default.Warning,
                                title = L("Требуется Shizuku", "Shizuku required", "Shizuku kerak"),
                                text = L("Подключите службу, чтобы управлять приложениями.", "Connect the service to manage apps.", "Ilovalarni boshqarish uchun xizmatga ulaning."),
                                container = MaterialTheme.colorScheme.secondaryContainer,
                                action = if (needAccess) L("Дать доступ через Shizuku", "Grant Shizuku access", "Shizuku orqali ruxsat berish")
                                    else L("Запустите Shizuku (см. «Помощь»)", "Start Shizuku (see Help)", "Shizuku’ni ishga tushiring («Yordam»)"),
                                onAction = { if (Shizuku.pingBinder()) connect() else selectTab(2) }
                            )
                            Banner(
                                visible = db == null && dbChecked,
                                icon = Icons.Default.Info,
                                title = L("База безопасности не загружена", "Safety database not loaded", "Xavfsizlik bazasi yuklanmagan"),
                                text = null,
                                container = MaterialTheme.colorScheme.surfaceContainerHigh,
                                action = L("Повторить", "Retry", "Qayta urinish"),
                                onAction = { scope.launch { db = loadDb() } }
                            )

                            if (current == 0) {
                                StatsRow(query.isEmpty(), apps, favoritesState)
                                SearchField(query) { query = it }
                                FilterRow(
                                    removed = viewRemoved,
                                    system = showSystem,
                                    onRemoved = { removedView = !removedView; removedFilter = removedView; picked = emptySet() },
                                    onSystem = { showSystem = !showSystem; picked = emptySet() },
                                    favorites = onlyFavorites,
                                    onFavorites = { onlyFavorites = !onlyFavorites; picked = emptySet() },
                                    sort = sort,
                                    onSort = { sort = it; appsListState.requestScrollToItem(0) },
                                    onProfiles = { showProfiles = true }
                                )
                            }

                            val normalizedQuery = query.trim().lowercase()
                            // Набор читается только при включённом фильтре, чтобы звёздочка не перерисовывала список.
                            val favoriteFilter = if (current == 0 && onlyFavorites) favoritesState.value else null
                            val shown = remember(
                                favoriteFilter, sort,
                                apps, current, recommendedPackages, viewRemoved, showSystem, normalizedQuery
                            ) {
                                val filtered = apps.filter { app ->
                                    if (current == 1) app.pkg in recommendedPackages
                                    else app.removed == viewRemoved && (showSystem || !app.system) &&
                                        (favoriteFilter == null || app.pkg in favoriteFilter) &&
                                        (normalizedQuery.isEmpty() ||
                                            app.normalizedName.contains(normalizedQuery) ||
                                            app.normalizedPackage.contains(normalizedQuery))
                                }
                                // Список уже отсортирован по названию.
                                when {
                                    current != 0 || sort == 0 -> filtered
                                    sort == 1 -> filtered.sortedByDescending { it.size }
                                    else -> filtered.sortedByDescending { it.installed }
                                }
                            }
                            StatusLine(loading || busy, shown.size, pickedState)

                            Box(Modifier.weight(1f).fillMaxWidth()) {
                                LazyColumn(
                                    state = if (current == 1) recommendedListState else appsListState,
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.spacedBy(GroupGap),
                                    // Запас под всплывающую кнопку постоянный: список не меняет размер.
                                    contentPadding = PaddingValues(top = 4.dp, bottom = 96.dp)
                                ) {
                                    itemsIndexed(shown, key = { _, app -> app.pkg }, contentType = { _, _ -> "app-row" }) { index, app ->
                                        AppRow(
                                            app = app,
                                            shape = groupedShape(index, shown.size),
                                            selectedPackages = pickedState,
                                            favoritePackages = favoritesState,
                                            guardedPackages = guardedState,
                                            safe = viewRemoved || isSafe(app, recommendedPackages),
                                            recommendedTab = current == 1,
                                            databaseUnavailable = db == null,
                                            onToggleSelection = onToggleSelection,
                                            onOpenApp = onOpenApp,
                                            modifier = Modifier.animateItem(fadeInSpec = null, fadeOutSpec = null),
                                            icon = { AppIcon(app.pkg) }
                                        )
                                    }
                                }
                                if (!loading && !busy && shown.isEmpty()) {
                                    Text(
                                        L("Здесь пока пусто", "Nothing here yet", "Hozircha bo‘sh"),
                                        Modifier.align(Alignment.TopCenter).padding(top = 48.dp),
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                }
                                ActionBar(
                                    selectedPackages = pickedState,
                                    restore = viewRemoved,
                                    ready = service != null && !busy,
                                    onClick = { confirm = true },
                                    modifier = Modifier.align(Alignment.BottomCenter)
                                )
                            }
                        }
                    }
                }
            }
        }

        opened?.let { app ->
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = { opened = null },
                sheetState = sheetState
            ) {
                AppDetails(
                    app = app,
                    entry = db?.optJSONObject(app.pkg),
                    databaseMissing = db == null,
                    localDescription = tipDescriptions[app.pkg] ?: infoDescriptions[app.pkg],
                    safe = isSafe(app),
                    recommended = app.pkg in recommendedPackages,
                    translate = ::translate,
                    onSearch = {
                        runCatching { startActivity(Intent(Intent.ACTION_VIEW,
                            Uri.parse("https://www.google.com/search?q=" + app.pkg))) }
                    },
                    icon = { AppIcon(app.pkg, 72) },
                    onClose = {
                        scope.launch { sheetState.hide() }.invokeOnCompletion {
                            if (!sheetState.isVisible) opened = null
                        }
                    },
                    guarded = app.pkg in guardedState.value,
                    onGuard = {
                        val new = if (app.pkg in guardedState.value) guardedState.value - app.pkg
                            else guardedState.value + app.pkg
                        guardedState.value = new
                        getPreferences(MODE_PRIVATE).edit().putStringSet("guarded", new).apply()
                    },
                    favorite = app.pkg in favoritesState.value,
                    onFavorite = { toggleFavorite(app.pkg) },
                    // Тот же диалог подтверждения и тот же run(), что и у массового удаления.
                    canDelete = !app.removed && isSafe(app),
                    canRestore = app.removed && app.system && apps.any { it.pkg == app.pkg },
                    ready = service != null && !busy,
                    onRestore = {
                        pickedBefore = picked
                        picked = setOf(app.pkg)
                        sheetRestore = true
                        opened = null
                        confirm = true
                    },
                    onDelete = {
                        sheetRestore = false
                        pickedBefore = picked
                        picked = setOf(app.pkg)
                        opened = null
                        confirm = true
                    }
                )
            }
        }
        if (confirm) {
            // Тот же отбор, что и в run(): показываем ровно то, что будет обработано.
            val restoring = sheetRestore ?: removedView
            val list = apps.filter { it.pkg in picked && (restoring || isSafe(it)) }
            val risky = if (restoring) emptyList() else list.filter {
                it.pkg in guardedState.value || (it.system && it.pkg !in recommendedPackages &&
                    db?.optJSONObject(it.pkg)?.optString("removal") != "Recommended")
            }
            val proceed = {
                    riskyAsk = false
                    confirm = false
                    pickedBefore = null
                    chosen = list
                    chosenRestore = restoring
                    sheetRestore = null
                    run(restoring)
                    Unit
            }
            if (riskyAsk && risky.isNotEmpty()) RiskDialog(risky, guardedState.value, proceed, { cancelConfirm() })
            else ConfirmDialog(
                apps = list,
                restore = restoring,
                onConfirm = { if (risky.isEmpty()) proceed() else riskyAsk = true },
                onDismiss = { cancelConfirm() },
                icon = { AppIcon(it, 36) }
            )
        }
        if (showProfiles) ProfilesSheet(
            profiles = profiles,
            picked = picked,
            appNames = remember(apps) { apps.associate { it.pkg to it.name } },
            onChange = {
                profiles = it
                getPreferences(MODE_PRIVATE).edit().putString("profiles", profilesJson(it)).apply()
            },
            onSelect = { profile ->
                // Только отмечаем: удаление пользователь запускает сам и подтверждает.
                val found = apps.filter { it.pkg in profile.packages && !it.removed && isSafe(it) }
                showProfiles = false
                selectTab(0)
                removedView = false
                removedFilter = false
                showSystem = true
                onlyFavorites = false
                query = ""
                picked = found.mapTo(HashSet()) { it.pkg }
                Toast.makeText(this, L("Выбрано", "Selected", "Tanlandi") + ": ${found.size} / ${profile.packages.size}",
                    Toast.LENGTH_LONG).show()
            },
            onDismiss = { showProfiles = false }
        )
        results?.let { list ->
            ResultSheet(list, chosenRestore, onDismiss = { report = ""; results = null }, icon = { AppIcon(it, 36) })
        }
    }

    private fun saveLanguage(code: String) {
        lang = code
        getPreferences(MODE_PRIVATE).edit().putString("lang", code).apply()
    }

    private fun saveAppearanceMode(value: String) {
        appearanceMode = value
        getPreferences(MODE_PRIVATE).edit().putString("appearance_mode", value).apply()
    }

    private fun savePalette(dynamic: Boolean, index: Int) {
        dynamicColorsEnabled = dynamic
        if (dynamic) wallpaperStyle = index else basicColor = index
        getPreferences(MODE_PRIVATE).edit()
            .putBoolean("dynamic_colors", dynamic)
            .putInt("wallpaper_style", wallpaperStyle)
            .putInt("basic_color", basicColor)
            .apply()
    }

    @Composable
    private fun BackButton(visible: Boolean, onClick: () -> Unit) {
        AnimatedVisibility(
            visible = visible,
            enter = expandHorizontally(tween(220)) + fadeIn(tween(180)),
            exit = shrinkHorizontally(tween(180)) + fadeOut(tween(90))
        ) {
            IconButton(onClick = onClick) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, L("Назад", "Back", "Orqaga"))
            }
        }
    }

    // Без базы из системных приложений доступны только проверенные из рекомендаций
    private fun isSafe(app: App, recommendedPackages: Set<String> = tips.keys): Boolean {
        if (app.pkg in locked || app.pkg.startsWith("com.android.providers.")) return false
        val base = db ?: return !app.system || app.pkg in recommendedPackages
        return base.optJSONObject(app.pkg)?.optString("removal") != "Unsafe"
    }

    @Composable
    private fun AppIcon(pkg: String, size: Int = 44) {
        // Кэш читается и ImageBitmap создаётся один раз на строку, а не при каждой рекомпозиции.
        var icon by remember(pkg) { mutableStateOf(appIconCache.get(pkg)?.asImageBitmap()) }
        LaunchedEffect(pkg) {
            if (icon == null) icon = loadCachedAppIcon(pkg)?.asImageBitmap()
        }
        val placeholder = MaterialTheme.colorScheme.surfaceContainerHighest
        Box(
            if (icon == null) Modifier.size(size.dp).clip(CircleShape).background(placeholder)
            else Modifier.size(size.dp)
        ) {
            icon?.let { Image(it, null, Modifier.fillMaxSize()) }
        }
    }

    private fun get(url: String): String {
        val c = URL(url).openConnection()
        c.setRequestProperty("User-Agent", "Mozilla/5.0 (Android) DELTrash")
        c.connectTimeout = 8000; c.readTimeout = 8000
        return c.getInputStream().bufferedReader().use { it.readText() }
    }

    // Сначала Google, при сбое MyMemory. Оба бесплатные и имеют лимиты
    private fun translatePart(text: String, to: String): String {
        val q = URLEncoder.encode(text, "UTF-8")
        return runCatching {
            val a = JSONArray(get("https://translate.googleapis.com/translate_a/single?client=gtx&sl=en&dt=t&tl=$to&q=$q"))
                .getJSONArray(0)
            (0 until a.length()).joinToString("") { a.getJSONArray(it).getString(0) }
        }.getOrElse {
            val o = JSONObject(get("https://api.mymemory.translated.net/get?langpair=en%7C$to&q=$q"))
            check(o.getInt("responseStatus") == 200)
            o.getJSONObject("responseData").getString("translatedText")
        }
    }

    private suspend fun translate(text: String, to: String) = withContext(Dispatchers.IO) {
        runCatching {
            val parts = Regex(".{1,450}(?:\\s+|$)|\\S{1,450}")
            text.lines().joinToString("\n") { line ->
                if (line.startsWith("http")) line
                else parts.findAll(line).joinToString(" ") { translatePart(it.value.trim(), to) }
            }
        }.getOrNull()
    }

    // Перевод интерфейса скачивается один раз и сохраняется на телефоне
    private suspend fun loadPack(code: String): Map<String, String> = withContext(Dispatchers.IO) {
        val file = File(filesDir, "ui_$code.json")
        val saved = runCatching { JSONObject(file.readText()) }.getOrDefault(JSONObject())
        val result = uiStrings.chunked(6).flatMap { group ->
            group.map { en -> async { en to (saved.optString(en).ifEmpty { if (autoTranslate) translate(en, code) else null }) } }.awaitAll()
        }.mapNotNull { (en, t) -> t?.let { en to it } }.toMap()
        runCatching { file.writeText(JSONObject(result).toString()) }
        result
    }
}

val uiStrings = listOf(
    "Personalization", "Information", "Language", "Appearance", "Theme and dynamic colors",
    "Frequently asked questions", "App information", "App language", "Choose the DELTrash interface language.",
    "THEME", "System default", "Follow Android settings", "Light", "Always use light theme", "Dark", "Always use dark theme",
    "COLORS", "Dynamic colors", "Colors from Android wallpaper", "Available on Android 12 and newer",
    "Customize the app's look and feel.", "Quick answers about DELTrash.", "Do I need root access?",
    "No. DELTrash uses Shizuku to run commands with Android shell privileges. Root is not required.",
    "Why is Shizuku required?", "Shizuku provides DELTrash access to system operations. Start Shizuku and grant permission to the app.",
    "Why is an app description missing?", "Descriptions come from the Universal Android Debloater database. Check your internet connection and open the app details again.",
    "Can I restore a removed app?", "DELTrash can restore system packages uninstalled for the current user. Regular user apps cannot be restored this way.",
    "Why must Shizuku be started after reboot?", "After reboot, Android wireless debugging and the Shizuku service may stop. Start Shizuku again and reopen DELTrash.",
    "About the app", "DELTrash helps manage preinstalled and system Android apps through Shizuku without root. Check what each package does before removing it: removing system components may affect your device.", "Version",
    "Shizuku required",
    "Back",
    "Wallpaper colors",
    "Basic colors",
    "Color",
    "Retry",
    "Translating…",
    "Translation failed, showing English.",
    "Automatic translation", "Text is sent to Google Translate or MyMemory",
    "About DELTrash",
    "Connect the service to manage apps.",
    "Safety database not loaded",
    "Search apps",
    "System",
    "Clear",
    "Choose app language",
    "No database",
    "Removal blocked until the database loads",
    "Safety database not loaded. Retry",
    "Xiaomi GetApps store, often shows ads",
    "Xiaomi quick apps",
    "Add-on for Xiaomi quick apps",
    "Xiaomi Yellow Pages",
    "Xiaomi bug reporting",
    "System ads on Xiaomi",
    "Xiaomi analytics",
    "Background updater for Facebook apps",
    "Facebook background services",
    "Facebook installer",
    "Status bar and navigation. Do not remove.",
    "Phone settings. Do not remove.",
    "Xiaomi launcher. Do not remove.",
    "Xiaomi Security. The system may not boot without it.",
    "Google Play services: notifications, sign-in and more.",
    "Google Play Store.",
    "YouTube. Remove if unused.",
    "Google Maps. Other apps may lose navigation without it.",
    "Xiaomi music player.",
    "Xiaomi video player.",
    "error",
    "Apps",
    "Recommended",
    "Help",
    "Settings",
    "Grant Shizuku access",
    "Start Shizuku (see Help)",
    "Search",
    "Removed",
    "Show system apps",
    "Nothing here yet",
    "Tap for details",
    "Critical",
    "Restore",
    "Delete",
    "Loading description… If nothing appears, check your connection and reopen.",
    "This package is not in the database. Search the web.",
    "Critical: removal blocked",
    "Usually safe to remove",
    "Caution: something may stop working",
    "Unverified: be careful",
    "Search the web",
    "Restore?",
    "Delete?",
    "User apps cannot be restored from here.",
    "Yes",
    "Cancel",
    "Result",
    "Done",
    "DELTrash removes apps through Shizuku, no root needed.\n\n1. Install Shizuku.\n2. Settings → About phone → tap the build number (OS version) 7 times.\n3. Developer options → enable USB debugging and Wireless debugging (Android 11+). On Xiaomi also USB debugging (Security settings).\n4. In Shizuku tap Pairing and enter the code from Wireless debugging.\n5. Tap Start and allow DELTrash. Start it again after a reboot.",
    "History",
    "What was removed and when",
    "No history yet",
    "Restored",
    "Tap to restore",
    "Cannot be restored",
    "Failed",
    "All done",
    "Favorites",
    "Add to favorites",
    "Remove from favorites",
    "Delete app", "Start Shizuku to delete apps.", "Export", "Import", "Import history?", "New entries", "Duplicates skipped",
    "Only the newest 200 entries are kept.", "History saved", "Could not save the file", "Could not read the file",
    "This is not a DELTrash history file", "History imported",
    *helpExtra.flatMap { listOf(it.titleEn, it.bodyEn) }.toTypedArray(),
    "Show more", "Collapse",
    "DELTrash AI is an AI and can make mistakes. Verify before removing anything.",
    "What is sent over the internet?", "The description database is downloaded once from GitHub. With automatic translation on, texts go to Google Translate or MyMemory. DELTrash AI sends data about the opened app and your questions to Google Gemini. These services also see your IP address.", "How do I stop data being sent?", "Turn off automatic translation in the language settings; it is off by default. Turn off AI in the DELTrash AI settings. The database download can only be stopped by blocking the app’s internet access in your phone settings.", "What is encrypted?", "Requests use HTTPS. The Gemini API key is encrypted with Android Keystore. History, favorites, profiles, AI answers and exported files are not separately encrypted.", "Is app data lost on removal?", "Yes. Restoring brings back a system app, not its old data.", "What is a cleanup profile?", "A saved list of apps. It only selects them; you confirm any removal yourself.",
    "Cleanup profiles", "These are app lists. Nothing is removed without confirmation.", "New profile", "No profiles yet. Select apps in the list and create one.", "Remove", "Select in list", "Add selected", "Rename", "Delete profile", "Profile name", "Delete profile?", "Apps stay on your phone.", "Selected", "Profiles", "Protected from removal", "Asks for an extra confirmation", "Check carefully", "Protected by you", "System app not verified as safe", "Removing these may break phone features. Continue?", "Delete anyway",
    "Cannot restore", "Restore app", "Nothing found", "By name", "By size", "By install date", "Sort", "Unavailable",
    "APK size", "Installed on", "Install source", "Type", "User app", "System app", "Status", "Installed",
    "Finished with errors",
    "Request rejected. Check the API key and model.", "Key rejected or no access.", "Model unavailable for this key. Choose another.", "Quota exceeded. Try again later.", "Model overloaded (503). Retry later or choose another.", "Server error", "Cannot reach Gemini. Check your connection.", "Empty or incomplete answer. Retry.", "I only answer questions about Android apps.", "Too many requests. Wait", "s.", "Better keep", "Research more", "Consider removing", "Add a key and choose a model: Settings → DELTrash AI.", "Explain", "Permissions", "Ask about this app or choose an action below.", "Thinking…", "Ask a question", "Send", "Checking…", "Operation failed.", "Model works.", "Model selected but not verified yet.", "Enable AI", "App data and questions are sent to Google Gemini", "Key saved", "No key", "New key", "Key accepted. Choose a model.", "Check and save", "Delete key", "Model", "All models", "Gemini key and model"
) + extraBloat.map { it.en }.distinct()
