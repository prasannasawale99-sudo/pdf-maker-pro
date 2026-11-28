package com.pdfmakerpro.app.core.ai

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

class TextToSpeechEngine(context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var isReady = false

    init {
        tts = TextToSpeech(context.applicationContext, this)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            isReady = true
            tts?.language = Locale.ENGLISH
        }
    }

    fun speak(text: String, languageCode: String = "en") {
        if (!isReady || tts == null) return

        val locale = when (languageCode) {
            "mr" -> Locale("mr", "IN")
            "hi" -> Locale("hi", "IN")
            else -> Locale.ENGLISH
        }

        tts?.language = locale
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "PDF_READ_ALOUD")
    }

    fun stop() {
        tts?.stop()
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
