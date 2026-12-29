package com.example.deltrash

import java.io.File
import org.json.JSONArray
import org.json.JSONObject

data class HistoryItem(val pkg: String, val name: String, val restored: Boolean, val system: Boolean, val time: Long)

data class OpResult(val app: App, val ok: Boolean, val message: String)

/** Разбирает отчёт вида «пакет: вывод» и сверяет каждый пакет с фактическим списком после операции. */
fun parseResults(report: String, chosen: List<App>, after: List<App>, restore: Boolean): List<OpResult> {
    val messages = LinkedHashMap<App, StringBuilder>()
    var current: StringBuilder? = null
    report.lineSequence().forEach { line ->
        val app = chosen.firstOrNull { line.startsWith(it.pkg + ": ") }
        if (app != null) current = StringBuilder(line.substring(app.pkg.length + 2)).also { messages[app] = it }
        else current?.append('\n')?.append(line)
    }
    val state = after.associateBy { it.pkg }
    return messages.map { (app, message) ->
        val now = state[app.pkg]
        val ok = if (restore) now != null && !now.removed else now == null || now.removed
        OpResult(app, ok, message.toString().trim())
    }
}

const val HistoryLimit = 200

private val PackageName = Regex("[A-Za-z0-9_]+(\\.[A-Za-z0-9_]+)*")

/** null, если это не история DELTrash: ни одна сомнительная запись не принимается. */
fun parseHistory(text: String): List<HistoryItem>? = runCatching {
    val array = JSONArray(text)
    (0 until array.length()).map {
        val o = array.getJSONObject(it)
        val item = HistoryItem(o.getString("pkg"), o.getString("name"), o.getBoolean("restored"), o.getBoolean("system"), o.getLong("time"))
        require(PackageName.matches(item.pkg) && item.time > 0)
        item
    }
}.getOrNull()

fun readHistory(file: File): List<HistoryItem> = runCatching { parseHistory(file.readText()) }.getOrNull().orEmpty()

private val HistoryItem.key get() = Triple(pkg, restored, time)

/** Только записи, которых ещё нет в истории. */
fun newEntries(current: List<HistoryItem>, incoming: List<HistoryItem>): List<HistoryItem> {
    val known = current.mapTo(HashSet()) { it.key }
    return incoming.filter { known.add(it.key) }
}

fun historyJson(items: List<HistoryItem>): String {
    val array = JSONArray()
    items.forEach {
        array.put(JSONObject().put("pkg", it.pkg).put("name", it.name).put("restored", it.restored)
            .put("system", it.system).put("time", it.time))
    }
    return array.toString()
}

// Повреждённый файл сначала откладываем в сторону, чтобы запись его не уничтожила.
private fun writeHistory(file: File, items: List<HistoryItem>): Boolean = runCatching {
    if (file.exists() && parseHistory(file.readText()) == null)
        file.copyTo(File(file.path + ".bad-" + System.currentTimeMillis()))
    val temp = File(file.path + ".tmp")
    temp.writeText(historyJson(items))
    check(temp.renameTo(file))
}.isSuccess

/** Импорт меняет только журнал. null, если сохранить не удалось. */
@Synchronized
fun mergeHistory(file: File, incoming: List<HistoryItem>): List<HistoryItem>? {
    val current = readHistory(file)
    val all = (current + newEntries(current, incoming)).sortedByDescending { it.time }.take(HistoryLimit)
    return if (writeHistory(file, all)) all else null
}

/** Новые записи сверху; файл заменяется целиком, чтобы не остаться обрезанным. */
@Synchronized
fun appendHistory(file: File, items: List<HistoryItem>): List<HistoryItem> {
    val all = (items + readHistory(file)).take(HistoryLimit)
    writeHistory(file, all)
    return all
}
