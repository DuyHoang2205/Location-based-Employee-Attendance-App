package com.phuonghai.jscattendanceapp.model

import com.phuonghai.jscattendanceapp.data.model.AttendanceRecord
import com.phuonghai.jscattendanceapp.data.model.Status
import org.junit.Assert.*
import org.junit.Test

class AttendanceRecordTest {

    @Test
    fun `default status is CHECK_IN`() {
        val record = AttendanceRecord(employeeId = "E01")
        assertEquals(Status.CHECK_IN, record.status)
    }

    @Test
    fun `default localId is zero`() {
        val record = AttendanceRecord(employeeId = "E02")
        assertEquals(0, record.localId)
    }

    @Test
    fun `default isSynced is false`() {
        val record = AttendanceRecord(employeeId = "E03")
        assertFalse(record.isSynced)
    }

    @Test
    fun `custom note is stored correctly`() {
        val record = AttendanceRecord(
            employeeId = "E04",
            note = "Arrived late"
        )
        assertEquals("Arrived late", record.note)
    }

    @Test
    fun `timestamp auto initialized`() {
        val before = System.currentTimeMillis()
        val record = AttendanceRecord(employeeId = "E05")
        val after = System.currentTimeMillis()
        assertTrue(record.timestamp in before..after)
    }

    @Test
    fun `can override default status`() {
        val record = AttendanceRecord(employeeId = "E06", status = Status.CHECK_OUT)
        assertEquals(Status.CHECK_OUT, record.status)
    }
}
