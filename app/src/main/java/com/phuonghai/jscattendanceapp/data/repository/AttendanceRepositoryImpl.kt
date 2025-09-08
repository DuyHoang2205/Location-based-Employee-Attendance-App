package com.phuonghai.jscattendanceapp.data.repository

import com.phuonghai.jscattendanceapp.data.local.AttendanceDao
import com.phuonghai.jscattendanceapp.data.local.AttendanceEntity
import com.phuonghai.jscattendanceapp.data.model.AttendanceRecord
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class AttendanceRepositoryImpl @Inject constructor(
    private val dao: AttendanceDao
) : AttendanceRepository {


    override suspend fun insertRecord(record: AttendanceRecord) {
        dao.insertRecord(
            AttendanceEntity(
                id = record.id,
                employeeId = record.employeeId,
                timestamp = record.timestamp,
                latitude = record.latitude,
                longitude = record.longitude,
                accuracyM = record.accuracyM,
                status = record.status,
                note = record.note
            )
        )
    }

    override fun getAllRecords(): Flow<List<AttendanceRecord>> {
        return dao.getAllRecords().map { list ->
            list.map {
                AttendanceRecord(
                    id = it.id,
                    employeeId = it.employeeId,
                    timestamp = it.timestamp,
                    latitude = it.latitude,
                    longitude = it.longitude,
                    accuracyM = it.accuracyM,
                    status = it.status,
                    note = it.note
                )
            }
        }
    }

    override suspend fun clearAll() {
        dao.clearAll()
    }
}
