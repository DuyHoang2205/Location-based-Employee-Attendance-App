//package com.phuonghai.jscattendanceapp.utils
//
//import com.phuonghai.jscattendanceapp.data.local.AttendanceDao
//import com.phuonghai.jscattendanceapp.data.model.AttendanceRecord
//import com.phuonghai.jscattendanceapp.data.model.Status
//import java.util.Calendar
//
//object AttendanceHelper {
//
//    /**
//     * Attempts to check in or check out for a given employee.
//     * Returns true if successful, false if already checked in/out today.
//     */
//    suspend fun markAttendance(
//        dao: AttendanceDao,
//        employeeId: String,
//        type: Status
//    ): Boolean {
//        val now = System.currentTimeMillis()
//
//        // Start and end of today
//        val startOfDay = Calendar.getInstance().apply {
//            timeInMillis = now
//            set(Calendar.HOUR_OF_DAY, 0)
//            set(Calendar.MINUTE, 0)
//            set(Calendar.SECOND, 0)
//            set(Calendar.MILLISECOND, 0)
//        }.timeInMillis
//
//        val endOfDay = Calendar.getInstance().apply {
//            timeInMillis = startOfDay
//            set(Calendar.HOUR_OF_DAY, 23)
//            set(Calendar.MINUTE, 59)
//            set(Calendar.SECOND, 59)
//            set(Calendar.MILLISECOND, 999)
//        }.timeInMillis
//
//        // Check if this type already exists today
//        val existing = dao.getRecordsForEmployeeBetween(employeeId, startOfDay, endOfDay)
//            .firstOrNull { it.status == type }
//
//        if (existing != null) {
//            return false // Already checked in/out today
//        }
//
//        // Create new record
//        val record = AttendanceRecord(
//            employeeId = employeeId,
//            status = type,
//            timestamp = now,
//            isSynced = false
//        )
//
//        dao.insertRecord(record)
//        return true
//    }
//}