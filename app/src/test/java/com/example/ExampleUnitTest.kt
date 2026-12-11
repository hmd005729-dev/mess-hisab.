package com.example

import com.example.data.SampleMessData
import com.example.util.BengaliFormatters
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun bengaliDigitsAndTakaFormatting_worksCorrectly() {
        assertEquals("২০২৬", BengaliFormatters.toBengaliNumber(2026))
        assertEquals("০১", BengaliFormatters.toBengaliDayPadded(1))
        assertEquals("৳ ৩,৫০০", BengaliFormatters.formatTaka(3500.0))
        assertEquals(3500.0, BengaliFormatters.parsePositiveDouble("৩৫০০") ?: 0.0, 0.001)
    }

    @Test
    fun daysInMonth_handlesLeapYearsAndStandardMonths() {
        assertEquals(29, BengaliFormatters.daysInMonth(2024, 1)) // Feb 2024
        assertEquals(28, BengaliFormatters.daysInMonth(2026, 1)) // Feb 2026
        assertEquals(30, BengaliFormatters.daysInMonth(2026, 3)) // April
        assertEquals(31, BengaliFormatters.daysInMonth(2026, 11)) // December
    }

    @Test
    fun sampleData_hasTwoAdminsAndDisambiguatedDuplicateNames() {
        val sample = SampleMessData.defaultState()
        assertEquals(2, sample.admins.size)
        val sakibuls = sample.members.filter { it.name == "মোঃ সাকিবুল ইসলাম" }
        assertEquals(2, sakibuls.size)
        assertTrue(sakibuls[0].fatherName != sakibuls[1].fatherName)
    }
}
