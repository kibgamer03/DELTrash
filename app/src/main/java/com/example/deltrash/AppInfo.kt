package com.example.deltrash

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import android.text.format.Formatter
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.io.File
import java.text.DateFormat
import java.util.Date
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Размер установочных файлов (без данных и кэша). 0, если недоступен. */
fun apkSize(info: ApplicationInfo): Long = runCatching {
    (listOfNotNull(info.sourceDir) + info.splitSourceDirs.orEmpty()).sumOf { File(it).length() }
}.getOrDefault(0L)

private data class Details(val version: String?, val uid: Int?, val source: String?)

@Suppress("DEPRECATION")
private fun readDetails(context: Context, pkg: String): Details {
    val pm = context.packageManager
    val info = runCatching { pm.getPackageInfo(pkg, PackageManager.MATCH_UNINSTALLED_PACKAGES) }.getOrNull()
    val source = runCatching {
        if (Build.VERSION.SDK_INT >= 30) pm.getInstallSourceInfo(pkg).installingPackageName
        else pm.getInstallerPackageName(pkg)
    }.getOrNull()
    return Details(info?.versionName, info?.applicationInfo?.uid, source)
}

@Composable
fun AppInfoBlock(app: App) {
    val context = LocalContext.current
    val details by produceState<Details?>(null, app.pkg) {
        value = withContext(Dispatchers.IO) { readDetails(context, app.pkg) }
    }
    val unknown = L("Недоступно", "Unavailable", "Mavjud emas")
    val rows = listOf(
        L("Версия", "Version", "Versiya") to (details?.version ?: unknown),
        "UID" to (details?.uid?.toString() ?: unknown),
        L("Размер APK", "APK size", "APK hajmi") to
            (if (app.size > 0) Formatter.formatShortFileSize(context, app.size) else unknown),
        L("Дата установки", "Installed on", "O‘rnatilgan sana") to
            (if (app.installed > 0) DateFormat.getDateInstance().format(Date(app.installed)) else unknown),
        L("Источник установки", "Install source", "O‘rnatish manbasi") to (details?.source ?: unknown),
        L("Тип", "Type", "Turi") to
            (if (app.system) L("Системное", "System app", "Tizim ilovasi") else L("Пользовательское", "User app", "Foydalanuvchi ilovasi")),
        L("Статус", "Status", "Holati") to
            (if (app.removed) L("Удалено", "Removed", "O‘chirildi") else L("Установлено", "Installed", "O‘rnatilgan"))
    )
    Surface(
        modifier = Modifier.fillMaxWidth().appear(1),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            rows.forEach { (label, value) ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(value, Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.End)
                }
            }
        }
    }
}
