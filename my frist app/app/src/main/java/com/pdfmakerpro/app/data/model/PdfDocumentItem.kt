package com.pdfmakerpro.app.data.model

import java.io.File

data class PdfDocumentItem(
    val id: String,
    val title: String,
    val file: File,
    val sizeBytes: Long,
    val lastModified: Long,
    val pageCount: Int = 1,
    val isProtected: Boolean = false,
    val isSigned: Boolean = false,
    val isFavorite: Boolean = false,
    val ocrTextPreview: String? = null,
    val tags: List<String> = emptyList()
) {
    val formattedSize: String
        get() {
            val kb = sizeBytes / 1024.0
            return if (kb > 1024) {
                String.format("%.1f MB", kb / 1024.0)
            } else {
                String.format("%.0f KB", kb)
            }
        }
}
