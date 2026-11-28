package com.pdfmakerpro.app.core.ai

data class DocumentSummary(
    val title: String,
    val documentType: String,
    val keyPoints: List<String>,
    val detectedAmounts: List<String>,
    val detectedDates: List<String>
)

class PdfSummarizer {

    fun generateSummary(rawText: String, languageCode: String = "en"): DocumentSummary {
        val cleanText = rawText.trim()
        val lines = cleanText.split("\n").filter { it.isNotBlank() }

        // Regex patterns for amounts and dates
        val amountRegex = "(₹|INR|Rs\\.?|\\$)\\s?[0-9,]+(\\.[0-9]{2})?".toRegex(RegexOption.IGNORE_CASE)
        val dateRegex = "\\b(\\d{1,2}[/-]\\d{1,2}[/-]\\d{2,4}|\\d{1,2}\\s+(Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|Sep|Oct|Nov|Dec)[a-z]*\\s+\\d{2,4})\\b".toRegex(RegexOption.IGNORE_CASE)

        val amounts = amountRegex.findAll(cleanText).map { it.value }.distinct().take(5).toList()
        val dates = dateRegex.findAll(cleanText).map { it.value }.distinct().take(5).toList()

        val isInvoice = cleanText.contains("invoice", ignoreCase = true) || cleanText.contains("पावती") || cleanText.contains("चालान")
        val isAgreement = cleanText.contains("agreement", ignoreCase = true) || cleanText.contains("करार") || cleanText.contains("लीज")
        val isIdentity = cleanText.contains("aadhaar", ignoreCase = true) || cleanText.contains("pan", ignoreCase = true) || cleanText.contains("भारत सरकार")

        val docType = when {
            isInvoice -> if (languageCode == "mr") "खरेदी / कर पावती (Tax Invoice)" else if (languageCode == "hi") "चालान / बिल (Invoice)" else "Tax Invoice / Bill"
            isAgreement -> if (languageCode == "mr") "कायदेशीर करारनामा (Legal Agreement)" else if (languageCode == "hi") "कानूनी समझौता (Agreement)" else "Legal Agreement / Contract"
            isIdentity -> if (languageCode == "mr") "ओळखपत्र दस्तऐवज (Govt ID)" else if (languageCode == "hi") "पहचान पत्र (Govt ID)" else "Government Identity Card"
            else -> if (languageCode == "mr") "सामान्य दस्तऐवज (Document)" else if (languageCode == "hi") "सामान्य दस्तावेज़" else "General Document"
        }

        val keyPoints = mutableListOf<String>()
        when (languageCode) {
            "mr" -> {
                keyPoints.add("दस्तऐवज प्रकार: $docType")
                if (amounts.isNotEmpty()) keyPoints.add("ओळखलेली एकूण रक्कम: ${amounts.joinToString(", ")}")
                if (dates.isNotEmpty()) keyPoints.add("संबंधित तारखा: ${dates.joinToString(", ")}")
                keyPoints.add("एकूण शब्द संख्या: ${cleanText.split("\\s+".toRegex()).size} शब्द")
            }
            "hi" -> {
                keyPoints.add("दस्तावेज़ प्रकार: $docType")
                if (amounts.isNotEmpty()) keyPoints.add("पहचानी गई राशि: ${amounts.joinToString(", ")}")
                if (dates.isNotEmpty()) keyPoints.add("महत्वपूर्ण तिथियां: ${dates.joinToString(", ")}")
                keyPoints.add("कुल शब्द संख्या: ${cleanText.split("\\s+".toRegex()).size} शब्द")
            }
            else -> {
                keyPoints.add("Document Category: $docType")
                if (amounts.isNotEmpty()) keyPoints.add("Detected Financial Figures: ${amounts.joinToString(", ")}")
                if (dates.isNotEmpty()) keyPoints.add("Identified Dates/Tenure: ${dates.joinToString(", ")}")
                keyPoints.add("Word count analysis: ${cleanText.split("\\s+".toRegex()).size} total words parsed.")
            }
        }

        // Add top 2 meaningful sentences
        val sentences = cleanText.split("[.!?\n]+".toRegex()).map { it.trim() }.filter { it.length > 25 }
        sentences.take(2).forEach { s ->
            keyPoints.add(if (languageCode == "mr") "महत्त्वाचा मुद्दा: $s" else if (languageCode == "hi") "मुख्य बिंदु: $s" else "Key excerpt: $s")
        }

        return DocumentSummary(
            title = if (lines.isNotEmpty()) lines[0].take(40) else "PDF Summary",
            documentType = docType,
            keyPoints = keyPoints,
            detectedAmounts = amounts,
            detectedDates = dates
        )
    }
}
