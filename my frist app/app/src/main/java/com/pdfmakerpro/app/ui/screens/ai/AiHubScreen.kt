package com.pdfmakerpro.app.ui.screens.ai

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pdfmakerpro.app.R
import com.pdfmakerpro.app.theme.*

@Composable
fun AiHubScreen(
    onSpeakText: (String, String) -> Unit,
    onSaveSummaryAsPdf: (String) -> Unit
) {
    var selectedTargetLang by remember { mutableStateOf("mr") } // Default Marathi
    val sampleText = "This residential tenancy agreement is valid for 11 months with security deposit of INR 50,000. Rent is due on 5th of each month."
    
    val translatedText = if (selectedTargetLang == "mr") {
        "हा निवासी भाडेकरार ११ महिन्यांसाठी वैध असून अनामत रक्कम ₹५०,०००/- आहे. दर महिन्याच्या ५ तारखेला भाडे देय राहील."
    } else {
        "यह आवासीय किराया समझौता ११ महीने के लिए मान्य है जिसमें ₹५०,००० की सुरक्षा जमा राशि है। किराया प्रत्येक माह की ५ तारीख को देय होगा।"
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Slate50)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 80.dp)
    ) {
        // AI Header Banner
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = PrimaryBlueDark),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color(0xFFFDE68A))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("On-Device AI Document Engine", style = MaterialTheme.typography.titleMedium, color = PureWhite)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "100% Offline, secure, and private. Zero data leaves your Android phone.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFDBEAFE)
                    )
                }
            }
        }

        // Section 1: AI PDF Summarizer
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Slate200),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("AI Document Summarizer", style = MaterialTheme.typography.titleSmall, color = Slate800)
                        Surface(color = Color(0xFFEEF2FF), shape = RoundedCornerShape(6.dp)) {
                            Text("3 Bullet Extraction", style = MaterialTheme.typography.labelSmall, color = Color(0xFF4F46E5), modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Slate50)
                            .padding(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("• Document Category: Residential Lease Agreement", style = MaterialTheme.typography.bodySmall, color = Slate800)
                            Text("• Financials: Deposit ₹50,000/- | Monthly Rent ₹18,500/-", style = MaterialTheme.typography.bodySmall, color = Slate800)
                            Text("• Notice Clause: 30-day prior written notice required.", style = MaterialTheme.typography.bodySmall, color = Slate800)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        OutlinedButton(
                            onClick = { onSpeakText(sampleText, "en") },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Read Aloud", style = MaterialTheme.typography.labelSmall)
                        }
                        Button(
                            onClick = { onSaveSummaryAsPdf(sampleText) },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Save Summary PDF", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }

        // Section 2: Trilingual PDF Translation (English ⟷ Marathi ⟷ Hindi)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Slate200),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("PDF Translation Studio", style = MaterialTheme.typography.titleSmall, color = Slate800)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Surface(
                                color = if (selectedTargetLang == "mr") PrimaryBlue else Slate100,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.clickable { selectedTargetLang = "mr" }
                            ) {
                                Text(
                                    "मराठी",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selectedTargetLang == "mr") PureWhite else Slate700,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Surface(
                                color = if (selectedTargetLang == "hi") PrimaryBlue else Slate100,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.clickable { selectedTargetLang = "hi" }
                            ) {
                                Text(
                                    "हिंदी",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selectedTargetLang == "hi") PureWhite else Slate700,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Original (English):", style = MaterialTheme.typography.labelSmall, color = Slate500)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Slate50)
                            .padding(8.dp)
                    ) {
                        Text(sampleText, style = MaterialTheme.typography.bodySmall, color = Slate700)
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        if (selectedTargetLang == "mr") "भाषांतरित मजकूर (Marathi Output):" else "अनुवादित पाठ (Hindi Output):",
                        style = MaterialTheme.typography.labelSmall,
                        color = PrimaryBlue
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(BlueTintIce)
                            .border(1.dp, PrimaryBlueLight.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                            .padding(8.dp)
                    ) {
                        Text(translatedText, style = MaterialTheme.typography.bodySmall, color = Slate900)
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        OutlinedButton(
                            onClick = { onSpeakText(translatedText, selectedTargetLang) },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Listen in ${if (selectedTargetLang == "mr") "Marathi" else "Hindi"}", style = MaterialTheme.typography.labelSmall)
                        }

                        Button(
                            onClick = { onSaveSummaryAsPdf(translatedText) },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Export Translated PDF", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}
