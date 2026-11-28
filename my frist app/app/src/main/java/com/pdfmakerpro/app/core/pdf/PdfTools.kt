package com.pdfmakerpro.app.core.pdf

import android.graphics.Bitmap
import com.tom_roush.pdfbox.multipdf.PDFMergerUtility
import com.tom_roush.pdfbox.multipdf.Splitter
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.graphics.image.PDImageXObject
import com.tom_roush.pdfbox.text.PDFTextStripper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class PdfTools {

    suspend fun mergePdfs(inputFiles: List<File>, outputFile: File): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val merger = PDFMergerUtility()
            merger.destinationFileName = outputFile.absolutePath
            inputFiles.forEach { file ->
                merger.addSource(file)
            }
            merger.mergeDocuments(true)
            outputFile
        }
    }

    suspend fun splitPdf(inputFile: File, outputDir: File): Result<List<File>> = withContext(Dispatchers.IO) {
        runCatching {
            val resultFiles = mutableListOf<File>()
            PDDocument.load(inputFile).use { document ->
                val splitter = Splitter()
                val pages = splitter.split(document)
                pages.forEachIndexed { index, doc ->
                    val pageFile = File(outputDir, "${inputFile.nameWithoutExtension}_page_${index + 1}.pdf")
                    doc.save(pageFile)
                    doc.close()
                    resultFiles.add(pageFile)
                }
            }
            resultFiles
        }
    }

    suspend fun extractText(inputFile: File): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            PDDocument.load(inputFile).use { document ->
                val stripper = PDFTextStripper()
                stripper.getText(document)
            }
        }
    }

    suspend fun extractImages(inputFile: File, outputDir: File): Result<List<File>> = withContext(Dispatchers.IO) {
        runCatching {
            val extractedFiles = mutableListOf<File>()
            PDDocument.load(inputFile).use { document ->
                var imgIndex = 1
                for (page in document.pages) {
                    val resources = page.resources ?: continue
                    for (xName in resources.xObjectNames) {
                        if (resources.isImageXObject(xName)) {
                            val xObject = resources.getXObject(xName)
                            if (xObject is PDImageXObject) {
                                val bitmap = xObject.image ?: continue
                                val imgFile = File(outputDir, "Extracted_Img_${imgIndex++}.jpg")
                                FileOutputStream(imgFile).use { fos ->
                                    bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos)
                                }
                                extractedFiles.add(imgFile)
                            }
                        }
                    }
                }
            }
            extractedFiles
        }
    }

    suspend fun comparePdfs(pdfA: File, pdfB: File): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val textA = extractText(pdfA).getOrDefault("")
            val textB = extractText(pdfB).getOrDefault("")

            val wordsA = textA.split("\\s+".toRegex()).size
            val wordsB = textB.split("\\s+".toRegex()).size
            val diffWords = Math.abs(wordsA - wordsB)

            buildString {
                append("=== PDF COMPARISON REPORT ===\n")
                append("File 1: ${pdfA.name} ($wordsA words)\n")
                append("File 2: ${pdfB.name} ($wordsB words)\n")
                append("Word Count Difference: $diffWords words\n")
                if (textA == textB) {
                    append("Result: Documents are 100% IDENTICAL in text content.")
                } else {
                    append("Result: Document contents DIFFER.")
                }
            }
        }
    }
}
