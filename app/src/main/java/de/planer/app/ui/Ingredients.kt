package de.planer.app.ui

import kotlin.math.abs
import kotlin.math.roundToInt

/** Rechnet Zutatenmengen auf eine andere Personenzahl um. */
object Ingredients {

    // Zahl am Zeilenanfang: "250", "1,5", "1.5", "1/2", "1 1/2", "½"
    private val leadingAmount = Regex("""^\s*(\d+\s+\d+/\d+|\d+/\d+|\d+(?:[.,]\d+)?|[½¼¾⅓⅔])""")
    private val unicodeFractions = mapOf("½" to 0.5, "¼" to 0.25, "¾" to 0.75, "⅓" to 1.0 / 3, "⅔" to 2.0 / 3)

    /** Zerlegt die Zutatenliste in einzelne, bereinigte Zeilen. */
    fun lines(text: String): List<String> =
        text.lines().map { it.trim().trimStart('-', '•', '*', '–').trim() }.filter { it.isNotBlank() }

    fun scale(line: String, factor: Double): String {
        if (abs(factor - 1.0) < 1e-9) return line
        val m = leadingAmount.find(line) ?: return line
        val amount = parseAmount(m.groupValues[1]) ?: return line
        return format(amount * factor) + line.substring(m.range.last + 1)
    }

    private fun parseAmount(s: String): Double? {
        unicodeFractions[s]?.let { return it }
        val t = s.trim()
        if (" " in t) {
            val (whole, frac) = t.split(Regex("""\s+"""), limit = 2)
            return (whole.toDoubleOrNull() ?: return null) + (parseAmount(frac) ?: return null)
        }
        if ("/" in t) {
            val (a, b) = t.split("/")
            val den = b.toDoubleOrNull() ?: return null
            if (den == 0.0) return null
            return (a.toDoubleOrNull() ?: return null) / den
        }
        return t.replace(',', '.').toDoubleOrNull()
    }

    fun format(value: Double): String {
        // Große Mengen (z. B. Gramm) auf glatte Werte runden, kleine auf halbe/Zehntel.
        val v = when {
            value >= 100 -> (value / 10).roundToInt() * 10.0
            value >= 10 -> value.roundToInt().toDouble()
            else -> (value * 10).roundToInt() / 10.0
        }
        if (abs(v - 0.5) < 1e-9) return "1/2"
        if (abs(v - 0.25) < 0.03) return "1/4"
        if (v == Math.floor(v)) return v.toLong().toString()
        return "%.1f".format(java.util.Locale.GERMANY, v)
    }
}
