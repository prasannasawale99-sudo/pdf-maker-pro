package com.pdfmakerpro.app.core.scanner

import android.graphics.Bitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.devanagari.DevanagariTextRecognizerOptions
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class OcrEngine {

    private val devanagariRecognizer by lazy {
        TextRecognition.getClient(DevanagariTextRecognizerOptions.Builder().build())
    }

    private val latinRecognizer by lazy {
        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    }

    suspend fun recognizeText(bitmap: Bitmap, isDevanagari: Boolean = true): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val image = InputImage.fromBitmap(bitmap, 0)
            val recognizer = if (isDevanagari) devanagariRecognizer else latinRecognizer
            val visionText = recognizer.process(image).await()
            visionText.text
        }
    }
}
