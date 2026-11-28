package com.pdfmakerpro.app.core.pdf

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.pdf.PdfDocument
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

enum class PageFormat(val widthPoints: Int, val heightPoints: Int) {
    A4(595, 842),
    LETTER(612, 792),
    LEGAL(612, 1008),
    A3(842, 1191)
}

enum class Orientation {
    PORTRAIT,
    LANDSCAPE
}

class PdfCreator {

    suspend fun createFromImages(
        bitmaps: List<Bitmap>,
        outputFile: File,
        format: PageFormat = PageFormat.A4,
        orientation: Orientation = Orientation.PORTRAIT
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val pdfDoc = PdfDocument()
            val pageWidth = if (orientation == Orientation.PORTRAIT) format.widthPoints else format.heightPoints
            val pageHeight = if (orientation == Orientation.PORTRAIT) format.heightPoints else format.widthPoints

            bitmaps.forEachIndexed { index, bitmap ->
                val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, index + 1).create()
                val page = pdfDoc.startPage(pageInfo)
                val canvas: Canvas = page.canvas

                // Draw background white
                canvas.drawColor(Color.WHITE)

                // Calculate aspect ratio fit
                val scale = minOf(
                    pageWidth.toFloat() / bitmap.width.toFloat(),
                    pageHeight.toFloat() / bitmap.height.toFloat()
                )
                val destWidth = (bitmap.width * scale).toInt()
                val destHeight = (bitmap.height * scale).toInt()
                val left = (pageWidth - destWidth) / 2
                val top = (pageHeight - destHeight) / 2

                val destRect = Rect(left, top, left + destWidth, top + destHeight)
                canvas.drawBitmap(bitmap, null, destRect, Paint(Paint.FILTER_BITMAP_FLAG))

                pdfDoc.finishPage(page)
            }

            FileOutputStream(outputFile).use { fos ->
                pdfDoc.writeTo(fos)
            }
            pdfDoc.close()
            outputFile
        }
    }

    suspend fun createFromText(
        title: String,
        content: String,
        outputFile: File,
        format: PageFormat = PageFormat.A4
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val pdfDoc = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(format.widthPoints, format.heightPoints, 1).create()
            val page = pdfDoc.startPage(pageInfo)
            val canvas = page.canvas

            canvas.drawColor(Color.WHITE)

            // Header Paint
            val titlePaint = Paint().apply {
                color = Color.rgb(30, 64, 175) // Primary Blue Dark
                textSize = 20f
                isFakeBoldText = true
                isAntiAlias = true
            }

            // Body Paint
            val textPaint = Paint().apply {
                color = Color.rgb(15, 23, 42) // Slate 900
                textSize = 12f
                isAntiAlias = true
            }

            val margin = 40f
            var yPos = margin + 30f

            canvas.drawText(title, margin, yPos, titlePaint)
            yPos += 30f

            // Draw line divider
            val linePaint = Paint().apply {
                color = Color.rgb(226, 232, 240)
                strokeWidth = 2f
            }
            canvas.drawLine(margin, yPos, format.widthPoints - margin, yPos, linePaint)
            yPos += 25f

            // Multi-line word wrapping
            val maxWidth = format.widthPoints - (margin * 2)
            val lines = content.split("\n")
            for (line in lines) {
                if (line.isEmpty()) {
                    yPos += 14f
                    continue
                }
                val words = line.split(" ")
                var currentLine = ""
                for (word in words) {
                    val testLine = if (currentLine.isEmpty()) word else "$currentLine $word"
                    if (textPaint.measureText(testLine) < maxWidth) {
                        currentLine = testLine
                    } else {
                        canvas.drawText(currentLine, margin, yPos, textPaint)
                        yPos += 18f
                        currentLine = word
                    }
                }
                if (currentLine.isNotEmpty()) {
                    canvas.drawText(currentLine, margin, yPos, textPaint)
                    yPos += 18f
                }
            }

            pdfDoc.finishPage(page)
            FileOutputStream(outputFile).use { fos ->
                pdfDoc.writeTo(fos)
            }
            pdfDoc.close()
            outputFile
        }
    }

    suspend fun createBlankPdf(
        outputFile: File,
        format: PageFormat = PageFormat.A4,
        pageCount: Int = 1
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val pdfDoc = PdfDocument()
            for (i in 1..pageCount) {
                val pageInfo = PdfDocument.PageInfo.Builder(format.widthPoints, format.heightPoints, i).create()
                val page = pdfDoc.startPage(pageInfo)
                page.canvas.drawColor(Color.WHITE)
                pdfDoc.finishPage(page)
            }
            FileOutputStream(outputFile).use { fos ->
                pdfDoc.writeTo(fos)
            }
            pdfDoc.close()
            outputFile
        }
    }
}
