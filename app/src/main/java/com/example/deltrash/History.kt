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

private const val HistoryLimit = 200

fun readHistory(file: File): List<HistoryItem> = runCatching {
    val array = JSONArray(file.readText())
    (0 until array.length()).map {
        val o = array.getJSONObject(it)
        HistoryItem(o.getString("pkg"), o.getString("name"), o.getBoolean("restored"), o.getBoolean("system"), o.getLong("time"))
    }
}.getOrDefault(emptyList())

/** Новые записи сверху; файл заменяется целиком, чтобы не остаться обрезанным. */
fun appendHistory(file: File, items: List<HistoryItem>): List<HistoryItem> {
    val all = (items + readHistory(file)).take(HistoryLimit)
    runCatching {
        val array = JSONArray()
        all.forEach {
            array.put(JSONObject().put("pkg", it.pkg).put("name", it.name).put("restored", it.restored)
                .put("system", it.system).put("time", it.time))
        }
        val temp = File(file.path + ".tmp")
        temp.writeText(array.toString())
        check(temp.renameTo(file))
    }
    return all
}
