package com.pdfmakerpro.app.ui.screens.editor

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pdfmakerpro.app.core.signature.InteractiveSignatureCanvas
import com.pdfmakerpro.app.core.signature.PathPoint
import com.pdfmakerpro.app.core.signature.exportSignatureBitmap
import com.pdfmakerpro.app.theme.*

@Composable
fun EditorScreen(
    onSaveSignedPdf: (Bitmap) -> Unit,
    onAddWatermark: (String) -> Unit,
    onProtectPdf: (String) -> Unit
) {
    var signaturePoints by remember { mutableStateOf<List<PathPoint>>(emptyList()) }
    var selectedPenColor by remember { mutableStateOf(PrimaryBlueDark) }
    var showWatermarkDialog by remember { mutableStateOf(false) }
    var showProtectDialog by remember { mutableStateOf(false) }
    var watermarkText by remember { mutableStateOf("CONFIDENTIAL") }
    var passwordText by remember { mutableStateOf("Secure@123") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Slate50)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Document Mock Preview Sheet
        Card(
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Slate200),
            modifier = Modifier.fillMaxWidth().weight(1f)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Rental_Agreement.pdf", style = MaterialTheme.typography.titleSmall, color = Slate900)
                    Surface(color = BlueTintIce, shape = RoundedCornerShape(6.dp)) {
                        Text("Page 1 of 3", style = MaterialTheme.typography.labelSmall, color = PrimaryBlue, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))

                // Document Content Preview
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Slate50)
                        .padding(12.dp)
                ) {
                    Column {
                        Text(
                            "RESIDENTIAL LEASE AGREEMENT",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = Slate800
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "This tenancy agreement is executed between Landlord and Tenant with all lawful covenants, deposit conditions, and monthly notice periods...",
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate500
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            color = AmberLight,
                            shape = RoundedCornerShape(6.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, AmberWarning.copy(alpha = 0.5f))
                        ) {
                            Text(
                                "Highlight: Refundable deposit ₹50,000/- on surrender of tenancy.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF92400E),
                                modifier = Modifier.padding(6.dp)
                            )
                        }
                    }

                    // Bottom Right Signature Stamp Target
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .border(2.dp, PrimaryBlue, RoundedCornerShape(8.dp))
                            .background(BlueTintIce)
                            .padding(8.dp)
                    ) {
                        Text("Digitally Signed: Verified", style = MaterialTheme.typography.labelSmall, color = PrimaryBlueDark)
                    }
                }
            }
        }

        // Interactive Signature Studio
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
                    Text("Interactive Digital Signature Pad", style = MaterialTheme.typography.titleSmall, color = Slate800)
                    Button(
                        onClick = {
                            val bitmap = exportSignatureBitmap(signaturePoints)
                            onSaveSignedPdf(bitmap)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text("Place on PDF", style = MaterialTheme.typography.labelSmall)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))

                // Real Interactive Drawing Canvas
                InteractiveSignatureCanvas(
                    modifier = Modifier.fillMaxWidth().height(120.dp),
                    penColor = selectedPenColor,
                    onPathUpdated = { signaturePoints = it }
                )

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ColorDot(color = PrimaryBlueDark, isSelected = selectedPenColor == PrimaryBlueDark) { selectedPenColor = PrimaryBlueDark }
                        ColorDot(color = Slate900, isSelected = selectedPenColor == Slate900) { selectedPenColor = Slate900 }
                        ColorDot(color = EmeraldSuccess, isSelected = selectedPenColor == EmeraldSuccess) { selectedPenColor = EmeraldSuccess }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = { showWatermarkDialog = true },
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text("Watermark", style = MaterialTheme.typography.labelSmall)
                        }
                        OutlinedButton(
                            onClick = { showProtectDialog = true },
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text("Lock PDF", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }

    // Watermark Dialog
    if (showWatermarkDialog) {
        AlertDialog(
            onDismissRequest = { showWatermarkDialog = false },
            title = { Text("Add PDF Watermark") },
            text = {
                OutlinedTextField(
                    value = watermarkText,
                    onValueChange = { watermarkText = it },
                    label = { Text("Watermark text") }
                )
            },
            confirmButton = {
                Button(onClick = {
                    onAddWatermark(watermarkText)
                    showWatermarkDialog = false
                }) { Text("Apply") }
            },
            dismissButton = {
                TextButton(onClick = { showWatermarkDialog = false }) { Text("Cancel") }
            }
        )
    }

    // Password Protect Dialog
    if (showProtectDialog) {
        AlertDialog(
            onDismissRequest = { showProtectDialog = false },
            title = { Text("Set AES-256 PDF Password") },
            text = {
                OutlinedTextField(
                    value = passwordText,
                    onValueChange = { passwordText = it },
                    label = { Text("Password") }
                )
            },
            confirmButton = {
                Button(onClick = {
                    onProtectPdf(passwordText)
                    showProtectDialog = false
                }) { Text("Encrypt") }
            },
            dismissButton = {
                TextButton(onClick = { showProtectDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun ColorDot(color: Color, isSelected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(24.dp)
            .border(if (isSelected) 2.dp else 0.dp, PrimaryBlue, CircleShape)
            .padding(2.dp)
            .clip(CircleShape)
            .background(color)
            .clickable { onClick() }
    )
}
