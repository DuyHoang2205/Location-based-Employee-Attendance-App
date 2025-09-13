//package com.phuonghai.jscattendanceapp.ui.screen.dashboard
//
//import java.util.Calendar
//
//data class AttendanceSummary(
//    val dateMillis: Long,
//    val presentRate: Int,
//    val absentRate: Int,
//    val lateRate: Int
//)
//
//interface AttendanceRepository {
//    suspend fun fetchSummary(dateMillis: Long): AttendanceSummary
//}
//
//class FakeAttendanceRepository : AttendanceRepository {
//    override suspend fun fetchSummary(dateMillis: Long): AttendanceSummary {
//        kotlinx.coroutines.delay(300)
//
//
//        val cal = Calendar.getInstance().apply { timeInMillis = dateMillis }
//        val d = cal.get(Calendar.DAY_OF_MONTH)
//        val present = 88 + (d % 8)          // 88..95
//        val absent  = 3 + (d % 4)           // 3..6
//        val late    = 8 + (d % 7)           // 8..14
//
//        return AttendanceSummary(
//            dateMillis = dateMillis,
//            presentRate = present,
//            absentRate = absent,
//            lateRate = late
//        )
//    }
//}