package de.planer.app

import de.planer.app.holidays.Bundesland
import de.planer.app.holidays.Holidays
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class HolidaysTest {
    @Test fun easterDates() {
        assertEquals(LocalDate.of(2024, 3, 31), Holidays.easterSunday(2024))
        assertEquals(LocalDate.of(2025, 4, 20), Holidays.easterSunday(2025))
        assertEquals(LocalDate.of(2026, 4, 5), Holidays.easterSunday(2026))
        assertEquals(LocalDate.of(2027, 3, 28), Holidays.easterSunday(2027))
    }

    @Test fun nationalHolidayCount() {
        // Hamburg hat 10 Feiertage (9 bundesweit + Reformationstag)
        assertEquals(10, Holidays.forYear(2026, Bundesland.HH).size)
        // Bayern: 9 + Hl. Drei Könige, Fronleichnam, Mariä Himmelfahrt, Allerheiligen
        assertEquals(13, Holidays.forYear(2026, Bundesland.BY).size)
    }

    @Test fun stateSpecific() {
        val nw = Holidays.forYear(2026, Bundesland.NW)
        assertTrue(LocalDate.of(2026, 6, 4) in nw) // Fronleichnam 2026
        assertTrue(LocalDate.of(2026, 11, 1) in nw)
        assertFalse(LocalDate.of(2026, 10, 31) in nw)
        val sn = Holidays.forYear(2026, Bundesland.SN)
        assertEquals("Buß- und Bettag", sn[LocalDate.of(2026, 11, 18)])
        assertEquals("Buß- und Bettag", Holidays.forYear(2025, Bundesland.SN)[LocalDate.of(2025, 11, 19)])
        assertTrue(LocalDate.of(2026, 3, 8) in Holidays.forYear(2026, Bundesland.BE))
        assertTrue(LocalDate.of(2026, 9, 20) in Holidays.forYear(2026, Bundesland.TH))
    }
}
