package com.pdfmakerpro.app.core.pdf

import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.encryption.AccessPermission
import com.tom_roush.pdfbox.pdmodel.encryption.StandardProtectionPolicy
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class PdfSecurityManager {

    suspend fun protectWithPassword(
        inputFile: File,
        outputFile: File,
        userPassword: String,
        ownerPassword: String = userPassword + "_admin",
        allowPrinting: Boolean = true
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            PDDocument.load(inputFile).use { document ->
                val accessPermission = AccessPermission().apply {
                    setCanPrint(allowPrinting)
                    setCanExtractContent(false)
                    setCanModify(false)
                }

                val protectionPolicy = StandardProtectionPolicy(
                    ownerPassword,
                    userPassword,
                    accessPermission
                ).apply {
                    encryptionKeyLength = 128
                    preferAES = true
                }

                document.protect(protectionPolicy)
                document.save(outputFile)
            }
            outputFile
        }
    }

    suspend fun unlockPassword(
        inputFile: File,
        outputFile: File,
        password: String
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            PDDocument.load(inputFile, password).use { document ->
                if (document.isEncrypted) {
                    document.isAllSecurityToBeRemoved = true
                }
                document.save(outputFile)
            }
            outputFile
        }
    }

    suspend fun isPdfEncrypted(file: File): Boolean = withContext(Dispatchers.IO) {
        try {
            PDDocument.load(file).use { it.isEncrypted }
        } catch (e: Exception) {
            true // If it throws password required exception
        }
    }
}
