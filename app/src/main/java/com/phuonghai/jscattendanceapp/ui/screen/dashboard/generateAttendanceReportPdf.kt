package com.phuonghai.jscattendanceapp.ui.screen.dashboard

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Environment
import android.util.Log
import android.widget.Toast
import androidx.core.content.FileProvider
import com.phuonghai.jscattendanceapp.data.model.AttendanceRecord
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

fun generateMonthlyAttendancePdf(
    context: Context,
    records: List<AttendanceRecord>,
    month: Int,
    year: Int,
    fileName: String = "AttendanceReport_${month + 1}_$year.pdf",
    temporary: Boolean = false   // 👈 NEW flag
): File? {
    return try {
        val pdfDocument = PdfDocument()
        val paint = Paint()
        val titlePaint = Paint().apply { textSize = 18f; isFakeBoldText = true }
        val sdfTime = SimpleDateFormat("HH:mm", Locale.getDefault())

        val pageWidth = 595
        val pageHeight = 842
        var yPos = 40f
        var pageNumber = 1

        var page = pdfDocument.startPage(
            PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
        )
        var canvas: Canvas = page.canvas

        canvas.drawText("Monthly Attendance Report - ${month + 1}/$year", 150f, yPos, titlePaint)
        yPos += 40f

        paint.isFakeBoldText = true
        canvas.drawText("Employee", 20f, yPos, paint)
        canvas.drawText("Status", 200f, yPos, paint)
        canvas.drawText("Time", 300f, yPos, paint)
        canvas.drawText("Note", 400f, yPos, paint)
        yPos += 25f
        paint.isFakeBoldText = false

        records.forEach { record ->
            canvas.drawText(record.name ?: record.employeeId, 20f, yPos, paint)
            canvas.drawText(record.status.name, 200f, yPos, paint)
            canvas.drawText(sdfTime.format(Date(record.timestamp)), 300f, yPos, paint)
            canvas.drawText(record.note ?: "-", 400f, yPos, paint)
            yPos += 25f

            if (yPos > pageHeight - 50) {
                pdfDocument.finishPage(page)
                pageNumber++
                page = pdfDocument.startPage(
                    PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                )
                canvas = page.canvas
                yPos = 40f
            }
        }
        pdfDocument.finishPage(page)

        // Save location
        val file = if (temporary) {
            File.createTempFile("attendance_preview_", ".pdf", context.cacheDir)
        } else {
            val downloads = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            if (!downloads.exists()) downloads.mkdirs()
            File(downloads, fileName)
        }

        pdfDocument.writeTo(FileOutputStream(file))
        pdfDocument.close()
        file
    } catch (e: Exception) {
        Log.e("PdfUtils", "PDF generation failed", e)
        null
    }
}