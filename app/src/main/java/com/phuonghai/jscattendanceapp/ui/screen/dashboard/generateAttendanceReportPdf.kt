package com.phuonghai.jscattendanceapp.ui.screen.dashboard

import android.content.Context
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

fun generateAttendancePdf(
    context: Context,
    records: List<AttendanceRecord>,
    reportDateMillis: Long,
    fileName: String = "AttendanceReport.pdf"
): File? {
    return try {
        val pdfDocument = PdfDocument()
        val paint = Paint()
        val titlePaint = Paint().apply { textSize = 18f; isFakeBoldText = true }
        val sdfDate = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        val sdfTime = SimpleDateFormat("HH:mm", Locale.getDefault())

        val pageWidth = 595
        val pageHeight = 842
        var yPos = 40f
        var pageNumber = 1

        var page = pdfDocument.startPage(
            PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
        )
        var canvas: Canvas = page.canvas

        // --- Title ---
        canvas.drawText("Attendance Report: ${sdfDate.format(Date(reportDateMillis))}", 150f, yPos, titlePaint)
        yPos += 40f

        // --- Table headers ---
        paint.isFakeBoldText = true
        canvas.drawText("Employee", 20f, yPos, paint)
        canvas.drawText("Status", 200f, yPos, paint)
        canvas.drawText("Time", 300f, yPos, paint)
        canvas.drawText("Note", 400f, yPos, paint)
        yPos += 25f
        paint.isFakeBoldText = false

        // --- Table rows ---
        records.forEach { record ->
            canvas.drawText(record.name ?: record.employeeId, 20f, yPos, paint)
            canvas.drawText(record.status.name, 200f, yPos, paint)
            canvas.drawText(sdfTime.format(Date(record.timestamp)), 300f, yPos, paint)
            canvas.drawText(record.note ?: "-", 400f, yPos, paint)
            yPos += 25f

            if (yPos > pageHeight - 50) { // next page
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

        // --- Save to public Downloads folder ---
        val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        if (!downloadsDir.exists()) downloadsDir.mkdirs()
        val file = File(downloadsDir, fileName)
        pdfDocument.writeTo(FileOutputStream(file))
        pdfDocument.close()

        Toast.makeText(context, "PDF saved to Downloads: ${file.absolutePath}", Toast.LENGTH_LONG).show()
        file
    } catch (e: Exception) {
        Log.e("PdfUtils", "Failed to generate PDF", e)
        Toast.makeText(context, "Failed to generate PDF", Toast.LENGTH_SHORT).show()
        null
    }
}