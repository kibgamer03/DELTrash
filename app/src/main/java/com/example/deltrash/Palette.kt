package com.example.deltrash

import kotlin.math.*

// Палитры Material You из одного «зерна»: тон = L* (CIELAB), поэтому контраст ролей предсказуем.
// Чистый Kotlin без зависимостей; значения — ARGB.

enum class PaletteStyle(
    val primary: Double, val secondary: Double, val tertiary: Double, val neutral: Double,
    val primaryShift: Double, val tertiaryShift: Double
) {
    TonalSpot(40.0, 16.0, 28.0, 4.0, 0.0, 60.0),
    Neutral(12.0, 8.0, 16.0, 2.0, 0.0, 30.0),
    Vibrant(64.0, 28.0, 40.0, 7.0, 0.0, 45.0),
    Expressive(44.0, 24.0, 36.0, 7.0, -70.0, 60.0)
}

/** Готовые цвета вкладки «Основные»; нулевой образец — фирменная палитра приложения. */
val basicSeeds = intArrayOf(
    0xFF3B5BA9.toInt(), 0xFF00796B.toInt(), 0xFF3F7D20.toInt(), 0xFF8A6D00.toInt(),
    0xFFB35900.toInt(), 0xFFB3261E.toInt(), 0xFFB0276B.toInt(), 0xFF7B4FA8.toInt(),
    0xFF5B5BD6.toInt(), 0xFF00658E.toInt(), 0xFF006874.toInt(), 0xFF6D5E4F.toInt()
)

private fun linear(c: Int): Double {
    val v = c / 255.0
    return if (v <= 0.04045) v / 12.92 else ((v + 0.055) / 1.055).pow(2.4)
}

private fun labF(t: Double) = if (t > 0.008856) Math.cbrt(t) else 7.787 * t + 16.0 / 116.0
private fun labInverse(f: Double) = if (f * f * f > 0.008856) f * f * f else (f - 16.0 / 116.0) / 7.787

/** Угол оттенка цвета в плоскости a*b*, градусы. */
fun hueOf(argb: Int): Double {
    val r = linear(argb shr 16 and 255)
    val g = linear(argb shr 8 and 255)
    val b = linear(argb and 255)
    val x = labF((0.4124 * r + 0.3576 * g + 0.1805 * b) / 0.95047)
    val y = labF(0.2126 * r + 0.7152 * g + 0.0722 * b)
    val z = labF((0.0193 * r + 0.1192 * g + 0.9505 * b) / 1.08883)
    return Math.toDegrees(atan2(200 * (y - z), 500 * (x - y)))
}

private fun encode(v: Double): Int {
    val s = if (v <= 0.0031308) 12.92 * v else 1.055 * v.pow(1 / 2.4) - 0.055
    return (s.coerceIn(0.0, 1.0) * 255).roundToInt()
}

/** Цвет заданного тона; если насыщенность не помещается в sRGB, она уменьшается. */
fun tone(hue: Double, chroma: Double, tone: Int): Int {
    val fy = (tone + 16) / 116.0
    fun rgb(c: Double): DoubleArray {
        val h = Math.toRadians(hue)
        val x = 0.95047 * labInverse(fy + c * cos(h) / 500)
        val y = labInverse(fy)
        val z = 1.08883 * labInverse(fy - c * sin(h) / 200)
        return doubleArrayOf(
            3.2406 * x - 1.5372 * y - 0.4986 * z,
            -0.9689 * x + 1.8758 * y + 0.0415 * z,
            0.0557 * x - 0.2040 * y + 1.0570 * z
        )
    }
    var best = rgb(chroma)
    if (best.any { it < -0.001 || it > 1.001 }) {
        var low = 0.0
        var high = chroma
        repeat(12) {
            val mid = (low + high) / 2
            if (rgb(mid).any { it < -0.001 || it > 1.001 }) high = mid else low = mid
        }
        best = rgb(low)
    }
    return (0xFF shl 24) or (encode(best[0]) shl 16) or (encode(best[1]) shl 8) or encode(best[2])
}
