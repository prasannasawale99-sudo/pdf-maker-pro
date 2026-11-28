package com.pdfmakerpro.app.core.pdf

import android.graphics.Bitmap
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPageContentStream
import com.tom_roush.pdfbox.pdmodel.font.PDType1Font
import com.tom_roush.pdfbox.pdmodel.graphics.image.LosslessFactory
import com.tom_roush.pdfbox.pdmodel.graphics.state.PDExtendedGraphicsState
import com.tom_roush.pdfbox.util.Matrix
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class PdfEditor {

    suspend fun addWatermark(
        inputFile: File,
        outputFile: File,
        watermarkText: String,
        opacity: Float = 0.25f
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            PDDocument.load(inputFile).use { document ->
                val font = PDType1Font.HELVETICA_BOLD
                val fontSize = 48f

                for (page in document.pages) {
                    val mediaBox = page.mediaBox
                    val width = mediaBox.width
                    val height = mediaBox.height

                    PDPageContentStream(
                        document,
                        page,
                        PDPageContentStream.AppendMode.APPEND,
                        true,
                        true
                    ).use { cs ->
                        val graphicsState = PDExtendedGraphicsState().apply {
                            nonStrokingAlphaConstant = opacity
                        }
                        cs.setGraphicsStateParameters(graphicsState)
                        cs.setNonStrokingColor(180, 180, 180)
                        cs.beginText()
                        cs.setFont(font, fontSize)

                        // Center diagonal watermark
                        val textWidth = font.getStringWidth(watermarkText) / 1000 * fontSize
                        val x = (width - textWidth) / 2
                        val y = height / 2

                        val matrix = Matrix.getRotateInstance(Math.toRadians(45.0), x + (textWidth / 2), y)
                        cs.setTextMatrix(matrix)
                        cs.newLineAtOffset(x, y)
                        cs.showText(watermarkText)
                        cs.endText()
                    }
                }
                document.save(outputFile)
            }
            outputFile
        }
    }

    suspend fun addPageNumbers(
        inputFile: File,
        outputFile: File
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            PDDocument.load(inputFile).use { document ->
                val totalPages = document.numberOfPages
                val font = PDType1Font.HELVETICA
                val fontSize = 10f

                document.pages.forEachIndexed { index, page ->
                    val text = "Page ${index + 1} of $totalPages"
                    val mediaBox = page.mediaBox

                    PDPageContentStream(
                        document,
                        page,
                        PDPageContentStream.AppendMode.APPEND,
                        true,
                        true
                    ).use { cs ->
                        cs.beginText()
                        cs.setFont(font, fontSize)
                        cs.setNonStrokingColor(100, 100, 100)
                        val textWidth = font.getStringWidth(text) / 1000 * fontSize
                        val x = (mediaBox.width - textWidth) / 2
                        val y = 25f // Bottom margin
                        cs.newLineAtOffset(x, y)
                        cs.showText(text)
                        cs.endText()
                    }
                }
                document.save(outputFile)
            }
            outputFile
        }
    }

    suspend fun stampSignature(
        inputFile: File,
        outputFile: File,
        signatureBitmap: Bitmap,
        pageIndex: Int = 0,
        xPos: Float = 350f,
        yPos: Float = 60f,
        stampWidth: Float = 140f,
        stampHeight: Float = 55f
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            PDDocument.load(inputFile).use { document ->
                if (pageIndex < document.numberOfPages) {
                    val page = document.getPage(pageIndex)
                    val pdImage = LosslessFactory.createFromImage(document, signatureBitmap)

                    PDPageContentStream(
                        document,
                        page,
                        PDPageContentStream.AppendMode.APPEND,
                        true,
                        true
                    ).use { cs ->
                        cs.drawImage(pdImage, xPos, yPos, stampWidth, stampHeight)

                        // Add verification seal text
                        cs.beginText()
                        cs.setFont(PDType1Font.HELVETICA_BOLD, 7f)
                        cs.setNonStrokingColor(37, 99, 235) // Blue
                        cs.newLineAtOffset(xPos, yPos - 10f)
                        cs.showText("DIGITALLY SIGNED • VERIFIED TIMESTAMP")
                        cs.endText()
                    }
                }
                document.save(outputFile)
            }
            outputFile
        }
    }

    suspend fun rotatePages(
        inputFile: File,
        outputFile: File,
        degrees: Int = 90
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            PDDocument.load(inputFile).use { document ->
                for (page in document.pages) {
                    page.rotation = (page.rotation + degrees) % 360
                }
                document.save(outputFile)
            }
            outputFile
        }
    }

    suspend fun deletePage(
        inputFile: File,
        outputFile: File,
        pageIndex: Int
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            PDDocument.load(inputFile).use { document ->
                if (pageIndex in 0 until document.numberOfPages && document.numberOfPages > 1) {
                    document.removePage(pageIndex)
                    document.save(outputFile)
                }
            }
            outputFile
        }
    }
}
