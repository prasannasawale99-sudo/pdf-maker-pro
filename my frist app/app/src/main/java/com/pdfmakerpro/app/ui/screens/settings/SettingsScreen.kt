package com.pdfmakerpro.app.ui.screens.settings

import androidx.compose.foundation.background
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
import androidx.compose.ui.unit.dp
import com.pdfmakerpro.app.R
import com.pdfmakerpro.app.theme.*

@Composable
fun SettingsScreen(
    currentLanguage: String,
    onLanguageChange: (String) -> Unit,
    isDarkTheme: Boolean,
    onToggleDarkTheme: (Boolean) -> Unit,
    onBackupData: () -> Unit
) {
    var biometricLockEnabled by remember { mutableStateOf(true) }
    var offlineStrictEnabled by remember { mutableStateOf(true) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Slate50)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 80.dp)
    ) {
        // License Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Slate200),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(PrimaryBlue),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = PureWhite)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("PDF Maker Pro License", style = MaterialTheme.typography.titleSmall, color = Slate900)
                            Text("Lifetime Offline Android APK Active", style = MaterialTheme.typography.bodySmall, color = EmeraldSuccess)
                        }
                    }
                    Surface(color = AmberWarning, shape = RoundedCornerShape(8.dp)) {
                        Text("PRO", style = MaterialTheme.typography.labelSmall, color = Slate900, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                    }
                }
            }
        }

        // Language Selector
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Slate200),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(stringResource(R.string.lang_select), style = MaterialTheme.typography.titleSmall, color = Slate800)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LanguageOption(
                            title = "English",
                            isSelected = currentLanguage == "en",
                            modifier = Modifier.weight(1f)
                        ) { onLanguageChange("en") }

                        LanguageOption(
                            title = "मराठी",
                            isSelected = currentLanguage == "mr",
                            modifier = Modifier.weight(1f)
                        ) { onLanguageChange("mr") }

                        LanguageOption(
                            title = "हिंदी",
                            isSelected = currentLanguage == "hi",
                            modifier = Modifier.weight(1f)
                        ) { onLanguageChange("hi") }
                    }
                }
            }
        }

        // Security Toggles
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Slate200),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Strict Offline Mode", style = MaterialTheme.typography.bodyMedium, color = Slate800)
                            Text("Guarantees 0 network traffic of your PDF data", style = MaterialTheme.typography.bodySmall, color = Slate500)
                        }
                        Switch(
                            checked = offlineStrictEnabled,
                            onCheckedChange = { offlineStrictEnabled = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = PureWhite, checkedTrackColor = PrimaryBlue)
                        )
                    }

                    HorizontalDivider(color = Slate100)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Biometric / Fingerprint Lock", style = MaterialTheme.typography.bodyMedium, color = Slate800)
                            Text("Protect private documents on device", style = MaterialTheme.typography.bodySmall, color = Slate500)
                        }
                        Switch(
                            checked = biometricLockEnabled,
                            onCheckedChange = { biometricLockEnabled = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = PureWhite, checkedTrackColor = PrimaryBlue)
                        )
                    }

                    HorizontalDivider(color = Slate100)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Dark Mode Theme", style = MaterialTheme.typography.bodyMedium, color = Slate800)
                            Text("OLED high-contrast night view", style = MaterialTheme.typography.bodySmall, color = Slate500)
                        }
                        Switch(
                            checked = isDarkTheme,
                            onCheckedChange = onToggleDarkTheme,
                            colors = SwitchDefaults.colors(checkedThumbColor = PureWhite, checkedTrackColor = PrimaryBlue)
                        )
                    }
                }
            }
        }

        // Backup and Restore
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Slate200),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Local Backup & Restore", style = MaterialTheme.typography.titleSmall, color = Slate800)
                        Text("Export zip package to device memory", style = MaterialTheme.typography.bodySmall, color = Slate500)
                    }
                    Button(
                        onClick = onBackupData,
                        colors = ButtonDefaults.buttonColors(containerColor = Slate100, contentColor = Slate800),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Backup", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}

@Composable
fun LanguageOption(
    title: String,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        color = if (isSelected) BlueTintIce else Slate50,
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (isSelected) PrimaryBlue else Slate200
        ),
        modifier = modifier.clickable { onClick() }
    ) {
        Box(
            modifier = Modifier.padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isSelected) PrimaryBlue else Slate700
            )
        }
    }
}
