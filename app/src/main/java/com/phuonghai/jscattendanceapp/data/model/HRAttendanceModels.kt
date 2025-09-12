//package com.phuonghai.jscattendanceapp.data.model
//
///**
// * Model data for HR attendance.
// * These are UI-agnostic/domain classes you can store/fetch and pass to screens.
// */
//
//enum class AttendanceStatus { PRESENT, ABSENT, LATE, ON_LEAVE }
//
///** Minimal reference to an employee (expand later if you add more user fields). */
//data class EmployeeRef(
//    val id: String,            // uid (Firestore) or employee code
//    val name: String,
//    val departmentId: String? = null
//)
//
///** Check-in/out timestamps for a day (nullable when missing). */
//data class TimeRange(
//    val checkInMillis: Long? = null,
//    val checkOutMillis: Long? = null
//)
//
///** A per-employee attendance record for a specific day. */
//data class HRAttendanceRecord(
//    val dateMillis: Long,
//    val employee: EmployeeRef,
//    val statuS: AttendanceStatus,
//    val timeRange: TimeRange = TimeRange(),
//    val overtimeMinutes: Int = 0,
//    val notes: String? = null
//)
//
///** One row in a daily HR report (aggregated % and OT hours for the employee). */
//data class HRAttendanceRow(
//    val employee: EmployeeRef,
//    val presentPercent: Int,
//    val absentPercent: Int,
//    val latePercent: Int,
//    val overtimeHours: Int
//)
//
///** Summary row for the daily HR report. */
//data class HRReportSummary(
//    val totalEmployees: Int,
//    val presentAvg: Int,
//    val absentAvg: Int,
//    val lateAvg: Int,
//    val overtimeTotalHours: Int
//)
//
///** A complete daily HR report (rows + summary). */
//data class HRDailyReport(
//    val dateMillis: Long,
//    val employees: List<HRAttendanceRow>,
//    val summary: HRReportSummary
//)
//
//
///** Compute a summary from rows (useful when you only build rows and want the footer). */
//fun List<HRAttendanceRow>.summary(): HRReportSummary {
//    if (isEmpty()) return HRReportSummary(0, 0, 0, 0, 0)
//    val total = size
//    val presentAvg = sumOf { it.presentPercent } / total
//    val absentAvg = sumOf { it.absentPercent } / total
//    val lateAvg = sumOf { it.latePercent } / total
//    val otTotal = sumOf { it.overtimeHours }
//    return HRReportSummary(
//        totalEmployees = total,
//        presentAvg = presentAvg,
//        absentAvg = absentAvg,
//        lateAvg = lateAvg,
//        overtimeTotalHours = otTotal
//    )
//}
