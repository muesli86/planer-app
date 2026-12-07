package de.planer.app.holidays

import de.planer.app.holidays.Bundesland.*
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

enum class Bundesland(val label: String) {
    BW("Baden-Württemberg"),
    BY("Bayern"),
    BE("Berlin"),
    BB("Brandenburg"),
    HB("Bremen"),
    HH("Hamburg"),
    HE("Hessen"),
    MV("Mecklenburg-Vorpommern"),
    NI("Niedersachsen"),
    NW("Nordrhein-Westfalen"),
    RP("Rheinland-Pfalz"),
    SL("Saarland"),
    SN("Sachsen"),
    ST("Sachsen-Anhalt"),
    SH("Schleswig-Holstein"),
    TH("Thüringen"),
}

/** Berechnet die gesetzlichen Feiertage in Deutschland, ganz ohne Internet. */
object Holidays {

    /** Ostersonntag nach der Gaußschen Osterformel (gregorianischer Kalender). */
    fun easterSunday(year: Int): LocalDate {
        val a = year % 19
        val b = year / 100
        val c = year % 100
        val d = b / 4
        val e = b % 4
        val f = (b + 8) / 25
        val g = (b - f + 1) / 3
        val h = (19 * a + b - d - g + 15) % 30
        val i = c / 4
        val k = c % 4
        val l = (32 + 2 * e + 2 * i - h - k) % 7
        val m = (a + 11 * h + 22 * l) / 451
        val month = (h + l - 7 * m + 114) / 31
        val day = ((h + l - 7 * m + 114) % 31) + 1
        return LocalDate.of(year, month, day)
    }

    fun forYear(year: Int, state: Bundesland): Map<LocalDate, String> {
        val easter = easterSunday(year)
        val result = sortedMapOf<LocalDate, String>()
        fun add(date: LocalDate, name: String, vararg states: Bundesland) {
            if (states.isEmpty() || state in states) result[date] = name
        }
        // Bundesweit
        add(LocalDate.of(year, 1, 1), "Neujahr")
        add(easter.minusDays(2), "Karfreitag")
        add(easter.plusDays(1), "Ostermontag")
        add(LocalDate.of(year, 5, 1), "Tag der Arbeit")
        add(easter.plusDays(39), "Christi Himmelfahrt")
        add(easter.plusDays(50), "Pfingstmontag")
        add(LocalDate.of(year, 10, 3), "Tag der Deutschen Einheit")
        add(LocalDate.of(year, 12, 25), "1. Weihnachtsfeiertag")
        add(LocalDate.of(year, 12, 26), "2. Weihnachtsfeiertag")

        // Je nach Bundesland
        add(LocalDate.of(year, 1, 6), "Heilige Drei Könige", BW, BY, ST)
        if (year >= 2019) add(LocalDate.of(year, 3, 8), "Internationaler Frauentag", BE)
        if (year >= 2023) add(LocalDate.of(year, 3, 8), "Internationaler Frauentag", MV)
        add(easter, "Ostersonntag", BB)
        add(easter.plusDays(49), "Pfingstsonntag", BB)
        add(easter.plusDays(60), "Fronleichnam", BW, BY, HE, NW, RP, SL)
        add(LocalDate.of(year, 8, 15), "Mariä Himmelfahrt", SL)
        add(LocalDate.of(year, 8, 15), "Mariä Himmelfahrt (in vielen Gemeinden)", BY)
        if (year >= 2019) add(LocalDate.of(year, 9, 20), "Weltkindertag", TH)
        if (year >= 2018) {
            add(LocalDate.of(year, 10, 31), "Reformationstag", BB, HB, HH, MV, NI, SN, ST, SH, TH)
        } else {
            add(LocalDate.of(year, 10, 31), "Reformationstag", BB, MV, SN, ST, TH)
        }
        add(LocalDate.of(year, 11, 1), "Allerheiligen", BW, BY, NW, RP, SL)
        // Buß- und Bettag: Mittwoch vor dem 23. November
        add(
            LocalDate.of(year, 11, 22).with(TemporalAdjusters.previousOrSame(DayOfWeek.WEDNESDAY)),
            "Buß- und Bettag", SN,
        )
        return result
    }
}
