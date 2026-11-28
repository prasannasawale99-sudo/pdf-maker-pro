package com.pdfmakerpro.app.data.repository

import android.content.Context
import com.pdfmakerpro.app.data.model.PdfDocumentItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.UUID
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class PdfRepository(private val context: Context) {

    private val documentsDir = File(context.getExternalFilesDir(null), "Documents").apply {
        if (!exists()) mkdirs()
    }

    private val scansDir = File(context.getExternalFilesDir(null), "Scans").apply {
        if (!exists()) mkdirs()
    }

    private val _documents = MutableStateFlow<List<PdfDocumentItem>>(emptyList())
    val documents: StateFlow<List<PdfDocumentItem>> = _documents.asStateFlow()

    suspend fun refreshDocuments() = withContext(Dispatchers.IO) {
        val files = (documentsDir.listFiles()?.toList() ?: emptyList()) +
                    (scansDir.listFiles()?.toList() ?: emptyList())

        val pdfItems = files.filter { it.extension.equals("pdf", ignoreCase = true) }
            .sortedByDescending { it.lastModified() }
            .map { file ->
                val nameLower = file.name.lowercase()
                PdfDocumentItem(
                    id = file.absolutePath.hashCode().toString(),
                    title = file.name,
                    file = file,
                    sizeBytes = file.length(),
                    lastModified = file.lastModified(),
                    isProtected = nameLower.contains("protect") || nameLower.contains("lock"),
                    isSigned = nameLower.contains("sign"),
                    isFavorite = false,
                    tags = buildList {
                        if (nameLower.contains("invoice") || nameLower.contains("पावती")) add("Invoice")
                        if (nameLower.contains("protect")) add("AES-256")
                        if (nameLower.contains("sign")) add("E-Signed")
                    }
                )
            }
        _documents.value = pdfItems
    }

    fun getStorageUsage(): Pair<Long, Int> {
        val files = _documents.value
        val totalBytes = files.sumOf { it.sizeBytes }
        return Pair(totalBytes, files.size)
    }

    suspend fun clearCache(): Long = withContext(Dispatchers.IO) {
        val cacheDir = context.cacheDir
        var freedBytes = 0L
        cacheDir.listFiles()?.forEach {
            freedBytes += it.length()
            it.deleteRecursively()
        }
        freedBytes
    }

    suspend fun createBackupZip(): File = withContext(Dispatchers.IO) {
        val backupFile = File(context.cacheDir, "PDFMakerPro_Backup_${System.currentTimeMillis()}.zip")
        ZipOutputStream(FileOutputStream(backupFile)).use { zos ->
            _documents.value.forEach { item ->
                if (item.file.exists()) {
                    zos.putNextEntry(ZipEntry(item.file.name))
                    FileInputStream(item.file).use { fis ->
                        fis.copyTo(zos)
                    }
                    zos.closeEntry()
                }
            }
        }
        backupFile
    }

    fun getNewPdfFile(namePrefix: String): File {
        val cleanPrefix = namePrefix.replace("[^a-zA-Z0-9_-]".toRegex(), "_")
        return File(documentsDir, "${cleanPrefix}_${System.currentTimeMillis()}.pdf")
    }
}
