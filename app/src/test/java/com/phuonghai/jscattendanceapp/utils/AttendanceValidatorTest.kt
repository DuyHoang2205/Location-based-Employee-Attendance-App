package com.phuonghai.jscattendanceapp.utils

import com.phuonghai.jscattendanceapp.utils.AttendanceValidator
import org.junit.Assert.*
import org.junit.Test

class AttendanceValidatorTest {

    @Test
    fun `employeeId validation works`() {
        assertTrue(AttendanceValidator.isValidEmployeeId("EMP123"))
        assertFalse(AttendanceValidator.isValidEmployeeId(""))
        assertFalse(AttendanceValidator.isValidEmployeeId("  ")) // whitespace
        assertFalse(AttendanceValidator.isValidEmployeeId("AB")) // too short
    }

    @Test
    fun `coordinate validation works`() {
        assertTrue(AttendanceValidator.isValidCoordinates(10.77, 106.62))
        assertFalse(AttendanceValidator.isValidCoordinates(100.0, 200.0)) // both invalid
        assertFalse(AttendanceValidator.isValidCoordinates(-91.0, 0.0))   // lat too low
        assertFalse(AttendanceValidator.isValidCoordinates(0.0, 181.0))   // lng too high
    }

    @Test
    fun `accuracy validation works`() {
        assertTrue(AttendanceValidator.isValidAccuracy(5.0f))
        assertTrue(AttendanceValidator.isValidAccuracy(0.0f))   // edge case
        assertFalse(AttendanceValidator.isValidAccuracy(-1.0f)) // invalid
    }

    @Test
    fun `timestamp formatted correctly`() {
        val timestamp = 1_725_000_000_000 // example epoch ms
        val formatted = AttendanceValidator.formatTimestamp(timestamp)
        assertTrue(formatted.matches(Regex("\\d{4}-\\d{2}-\\d{2}.*")))
    }
}
