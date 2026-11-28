package com.pdfmakerpro.app

import android.app.Application
import android.content.Context
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader

class PdfMakerProApp : Application() {

    override fun onCreate() {
        super.onCreate()
        instance = this
        // Initialize PDFBox for Android
        try {
            PDFBoxResourceLoader.init(applicationContext)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    companion object {
        lateinit var instance: PdfMakerProApp
            private set

        fun getAppContext(): Context = instance.applicationContext
    }
}
