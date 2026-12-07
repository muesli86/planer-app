package de.planer.app.ocr

import java.time.LocalDate

/**
 * Sucht in erkanntem Text (z. B. von einem Foto einer Terminkarte) nach Datum,
 * Uhrzeit und einem passenden Titel. Das Ergebnis ist nur ein Vorschlag,
 * den man vor dem Speichern noch anpassen kann.
 */
object AppointmentParser {

    data class Result(val title: String, val date: LocalDate?, val minutes: Int?)

    private val monthNames = linkedMapOf(
        "januar" to 1, "jänner" to 1, "jan" to 1,
        "februar" to 2, "feb" to 2,
        "märz" to 3, "maerz" to 3, "marz" to 3, "mär" to 3, "mrz" to 3,
        "april" to 4, "apr" to 4,
        "mai" to 5,
        "juni" to 6, "jun" to 6,
        "juli" to 7, "jul" to 7,
        "august" to 8, "aug" to 8,
        "september" to 9, "sept" to 9, "sep" to 9,
        "oktober" to 10, "okt" to 10,
        "november" to 11, "nov" to 11,
        "dezember" to 12, "dez" to 12,
    )

    private val numericDate = Regex("""\b(\d{1,2})\s?[./]\s?(\d{1,2})\s?[./](\s?(\d{4}|\d{2})(?!\d))?""")
    private val isoDate = Regex("""\b(\d{4})-(\d{2})-(\d{2})\b""")
    private val textDate = Regex(
        """\b(\d{1,2})\.?\s*(${monthNames.keys.joinToString("|")})[a-zä]*\.?\s*(\d{4})?""",
        RegexOption.IGNORE_CASE,
    )
    private val clockTime = Regex("""\b([01]?\d|2[0-3])\s?[:.]\s?([0-5]\d)\b""")
    private val hourOnly = Regex("""\b([01]?\d|2[0-3])\s*Uhr\b""", RegexOption.IGNORE_CASE)
    private val weekday = Regex(
        """^(montag|dienstag|mittwoch|donnerstag|freitag|samstag|sonntag|mo|di|mi|do|fr|sa|so)\.?,?$""",
        RegexOption.IGNORE_CASE,
    )
    private val boringWords = setOf("termin", "datum", "uhrzeit", "zeit", "uhr", "am", "um")

    fun parse(text: String, today: LocalDate = LocalDate.now()): Result {
        var date: LocalDate? = null
        var rest = text

        fun resolve(day: Int, month: Int, yearText: String?): LocalDate? {
            var year = when {
                yearText.isNullOrBlank() -> today.year
                yearText.trim().length == 2 -> 2000 + yearText.trim().toInt()
                else -> yearText.trim().toInt()
            }
            val candidate = runCatching { LocalDate.of(year, month, day) }.getOrNull() ?: return null
            // Ohne Jahresangabe: liegt das Datum schon zurück, ist wohl nächstes Jahr gemeint.
            if (yearText.isNullOrBlank() && candidate.isBefore(today)) {
                year += 1
                return runCatching { LocalDate.of(year, month, day) }.getOrNull()
            }
            return candidate
        }

        textDate.find(text)?.let { m ->
            val month = monthNames[m.groupValues[2].lowercase()]
            if (month != null) {
                date = resolve(m.groupValues[1].toInt(), month, m.groupValues[3].ifBlank { null })
                if (date != null) rest = rest.replace(m.value, " ")
            }
        }
        if (date == null) {
            isoDate.find(text)?.let { m ->
                date = resolve(m.groupValues[3].toInt(), m.groupValues[2].toInt(), m.groupValues[1])
                if (date != null) rest = rest.replace(m.value, " ")
            }
        }
        if (date == null) {
            for (m in numericDate.findAll(text)) {
                val d = resolve(m.groupValues[1].toInt(), m.groupValues[2].toInt(), m.groupValues[4].ifBlank { null })
                if (d != null) {
                    date = d
                    rest = rest.replace(m.value, " ")
                    break
                }
            }
        }

        var minutes: Int? = null
        clockTime.find(rest)?.let { m ->
            minutes = m.groupValues[1].toInt() * 60 + m.groupValues[2].toInt()
            rest = rest.replace(m.value, " ")
        }
        if (minutes == null) {
            hourOnly.find(rest)?.let { m ->
                minutes = m.groupValues[1].toInt() * 60
                rest = rest.replace(m.value, " ")
            }
        }

        return Result(findTitle(text, rest), date, minutes)
    }

    private fun findTitle(original: String, rest: String): String {
        // "Termin: Zahnarzt Dr. Meier" -> "Zahnarzt Dr. Meier"
        Regex("""(?im)^\s*(termin|betreff|anlass|was)\s*[:\-]\s*(.{3,})$""").find(original)?.let {
            return clean(it.groupValues[2])
        }
        val candidates = rest.lines()
            .map { clean(it) }
            .filter { line ->
                line.count { it.isLetter() } >= 3 &&
                    !weekday.matches(line) &&
                    line.lowercase().split(" ").any { it.isNotBlank() && it !in boringWords }
            }
        return candidates.firstOrNull()?.take(60) ?: "Neuer Termin"
    }

    private fun clean(s: String): String =
        s.replace(Regex("""\s+"""), " ")
            .trim(' ', ',', ';', ':', '-', '–', '|')
            .replace(Regex("""^(am|um|ab)\s+""", RegexOption.IGNORE_CASE), "")
            .trim()
}
