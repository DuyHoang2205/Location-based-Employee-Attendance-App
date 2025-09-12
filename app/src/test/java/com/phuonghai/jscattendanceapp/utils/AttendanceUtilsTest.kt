package com.phuonghai.jscattendanceapp.utils

import org.junit.Assert.*
import org.junit.Test

class AttendanceUtilsTest {

    @Test
    fun `formatStatus returns correct labels`() {
        assertEquals("Checked In", AttendanceUtils.formatStatus("CHECK_IN"))
        assertEquals("Checked Out", AttendanceUtils.formatStatus("CHECK_OUT"))
        assertEquals("Unknown", AttendanceUtils.formatStatus("INVALID"))
    }

    @Test
    fun `calculateWorkDuration works`() {
        val checkIn = 1_725_000_000_000
        val checkOut = checkIn + 3_600_000 // +1 hour

        val duration = AttendanceUtils.calculateWorkDuration(checkIn, checkOut)

        assertEquals(3_600_000, duration)
    }

    @Test
    fun `calculateWorkDuration returns zero when invalid`() {
        val checkIn = 1_725_000_000_000
        val checkOut = checkIn - 1000 // before check-in

        val duration = AttendanceUtils.calculateWorkDuration(checkIn, checkOut)

        assertEquals(0, duration)
    }
}
