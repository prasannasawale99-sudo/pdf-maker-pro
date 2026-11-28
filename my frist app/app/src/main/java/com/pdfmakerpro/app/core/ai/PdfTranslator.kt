package com.pdfmakerpro.app.core.ai

class PdfTranslator {

    // Common translation terms dictionary between English, Marathi, Hindi
    private val dictionaryEnToMr = mapOf(
        "agreement" to "करारनामा",
        "tax invoice" to "कर पावती",
        "invoice" to "पावती",
        "tenant" to "भाडेकरू",
        "landlord" to "घरमालक",
        "deposit" to "अनामत रक्कम",
        "rent" to "भाडे",
        "signature" to "स्वाक्षरी",
        "date" to "तारीख",
        "terms and conditions" to "अटी व शर्ती",
        "payment" to "देयक रक्कम",
        "total amount" to "एकूण रक्कम",
        "valid" to "वैध",
        "notice" to "सूचना",
        "month" to "महिना",
        "year" to "वर्ष",
        "name" to "नाव",
        "address" to "पत्ता",
        "government" to "शासन / सरकार",
        "confidential" to "गोपनीय",
        "approved" to "मंजूर",
        "verified" to "पडताळणीकृत"
    )

    private val dictionaryEnToHi = mapOf(
        "agreement" to "समझौता",
        "tax invoice" to "कर चालान",
        "invoice" to "चालान / बिल",
        "tenant" to "किराएदार",
        "landlord" to "मकान मालिक",
        "deposit" to "जमा राशि",
        "rent" to "किराया",
        "signature" to "हस्ताक्षर",
        "date" to "तारीख / दिनांक",
        "terms and conditions" to "नियम एवं शर्तें",
        "payment" to "भुगतान",
        "total amount" to "कुल राशि",
        "valid" to "वैध",
        "notice" to "सूचना",
        "month" to "महीना",
        "year" to "वर्ष",
        "name" to "नाम",
        "address" to "पता",
        "government" to "सरकार",
        "confidential" to "गोपनीय",
        "approved" to "स्वीकृत",
        "verified" to "सत्यापित"
    )

    fun translateDocument(
        inputEnglishText: String,
        targetLanguageCode: String
    ): String {
        if (targetLanguageCode == "en") return inputEnglishText

        val dict = if (targetLanguageCode == "mr") dictionaryEnToMr else dictionaryEnToHi
        var translated = inputEnglishText

        // Replace known terms case-insensitively
        dict.forEach { (en, target) ->
            val regex = "\\b(?i)$en\\b".toRegex()
            translated = translated.replace(regex, target)
        }

        return translated
    }
}
