package de.planer.app

import de.planer.app.ocr.AppointmentParser
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class AppointmentParserTest {
    private val today = LocalDate.of(2026, 12, 7)

    @Test fun dentistCard() {
        val r = AppointmentParser.parse(
            """
            Zahnarztpraxis Dr. Müller
            Ihr nächster Termin:
            Mittwoch, 14.01.2027
            um 10:30 Uhr
            Tel. 0211 / 123456
            """.trimIndent(), today,
        )
        assertEquals(LocalDate.of(2027, 1, 14), r.date)
        assertEquals(10 * 60 + 30, r.minutes)
        assertEquals("Zahnarztpraxis Dr. Müller", r.title)
    }

    @Test fun textMonthWithoutYear() {
        val r = AppointmentParser.parse("Elternabend\nDienstag, 3. März, 19 Uhr", today)
        assertEquals(LocalDate.of(2027, 3, 3), r.date)
        assertEquals(19 * 60, r.minutes)
        assertEquals("Elternabend", r.title)
    }

    @Test fun shortYearAndLabel() {
        val r = AppointmentParser.parse("Termin: Friseur Lisa\n20.12.26 14.15", today)
        assertEquals(LocalDate.of(2026, 12, 20), r.date)
        assertEquals(14 * 60 + 15, r.minutes)
        assertEquals("Friseur Lisa", r.title)
    }

    @Test fun nothingFound() {
        val r = AppointmentParser.parse("Hallo Welt", today)
        assertEquals(null, r.date)
        assertEquals(null, r.minutes)
        assertEquals("Hallo Welt", r.title)
    }
}
