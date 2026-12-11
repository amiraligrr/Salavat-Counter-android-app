package ir.amiraligrr.salavatcounter.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class DateTimeUtilsTest {
    @Test
    fun `jalali conversion handles known Nowruz dates`() {
        assertEquals(JalaliDate(1403, 1, 1), gregorianToJalali(2024, 3, 20))
        assertEquals(JalaliDate(1402, 1, 1), gregorianToJalali(2023, 3, 21))
        assertEquals(JalaliDate(1403, 12, 30), gregorianToJalali(2025, 3, 20))
    }

    @Test
    fun `epoch day converts to jalali`() {
        val epoch = LocalDate.of(2024, 3, 20).toEpochDay()
        assertEquals(JalaliDate(1403, 1, 1), epochDayToJalali(epoch))
    }

    @Test
    fun `persian digit conversion is reversible for numbers`() {
        assertEquals("۱۲۳۴۵۶۷۸۹۰", toPersianDigits("1234567890"))
        assertEquals("1234567890", normalizeDigits("۱۲۳۴۵۶۷۸۹۰"))
        assertEquals("1234567890", normalizeDigits("١٢٣٤٥٦٧٨٩٠"))
    }

    @Test
    fun `localized int parser accepts separators and both digit scripts`() {
        assertEquals(1234, parseLocalizedInt("۱٬۲۳۴"))
        assertEquals(1234, parseLocalizedInt("1,234"))
        assertEquals(1234, parseLocalizedInt("١٢٣٤"))
        assertNull(parseLocalizedInt(""))
        assertNull(parseLocalizedInt("abc"))
        assertNull(parseLocalizedInt("1.5"))
    }

    @Test
    fun `week start respects persian saturday and english monday`() {
        // 2024-03-20 is a Wednesday.
        val epoch = LocalDate.of(2024, 3, 20).toEpochDay()
        val saturday = startOfWeekEpochDay(epoch, persian = true)
        val monday = startOfWeekEpochDay(epoch, persian = false)
        assertEquals(LocalDate.of(2024, 3, 16).toEpochDay(), saturday)
        assertEquals(LocalDate.of(2024, 3, 18).toEpochDay(), monday)
    }
}
