package com.pdfmakerpro.app.core.pdf

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.tom_roush.pdfbox.cos.COSName
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.graphics.image.JPEGFactory
import com.tom_roush.pdfbox.pdmodel.graphics.image.PDImageXObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File

enum class CompressionQuality(val label: String, val jpegQuality: Int, val maxDimension: Int) {
    HIGH("Strong Compression (-70%)", 45, 1280),
    MEDIUM("Recommended (-50%)", 65, 1600),
    LOW("Light Compression (-30%)", 80, 2048)
}

class PdfOptimizer {

    suspend fun compressPdf(
        inputFile: File,
        outputFile: File,
        quality: CompressionQuality = CompressionQuality.MEDIUM
    ): Result<Pair<File, Long>> = withContext(Dispatchers.IO) {
        runCatching {
            val initialSize = inputFile.length()
            PDDocument.load(inputFile).use { document ->
                // Compress all embedded images across all pages
                for (page in document.pages) {
                    val resources = page.resources ?: continue
                    for (xName in resources.xObjectNames) {
                        if (resources.isImageXObject(xName)) {
                            val xObject = resources.getXObject(xName)
                            if (xObject is PDImageXObject) {
                                val origBitmap = xObject.image ?: continue
                                val scaledBitmap = downsampleBitmap(origBitmap, quality.maxDimension)
                                val compressedImage = JPEGFactory.createFromImage(
                                    document,
                                    scaledBitmap,
                                    quality.jpegQuality / 100f
                                )
                                resources.put(xName, compressedImage)
                            }
                        }
                    }
                }
                document.save(outputFile)
            }
            val finalSize = outputFile.length()
            val savedBytes = maxOf(0L, initialSize - finalSize)
            Pair(outputFile, savedBytes)
        }
    }

    suspend fun repairPdf(inputFile: File, outputFile: File): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            // Load in lenient mode to repair structural damages and reconstruct cross reference tables
            PDDocument.load(inputFile).use { document ->
                document.save(outputFile)
            }
            outputFile
        }
    }

    private fun downsampleBitmap(src: Bitmap, maxDim: Int): Bitmap {
        val width = src.width
        val height = src.height
        if (width <= maxDim && height <= maxDim) return src

        val ratio = minOf(maxDim.toFloat() / width, maxDim.toFloat() / height)
        val targetW = (width * ratio).toInt()
        val targetH = (height * ratio).toInt()
        return Bitmap.createScaledBitmap(src, targetW, targetH, true)
    }
}
