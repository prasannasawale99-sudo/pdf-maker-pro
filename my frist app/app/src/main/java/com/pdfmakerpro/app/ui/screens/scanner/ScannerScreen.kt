package com.pdfmakerpro.app.ui.screens.scanner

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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pdfmakerpro.app.R
import com.pdfmakerpro.app.core.scanner.ScanFilter
import com.pdfmakerpro.app.theme.*

@Composable
fun ScannerScreen(
    onCaptureScan: (ScanFilter) -> Unit,
    onPickFromGallery: () -> Unit,
    onRunOcr: () -> Unit,
    onCloseScanner: () -> Unit
) {
    var selectedFilter by remember { mutableStateOf(ScanFilter.MAGIC_COLOR) }
    var pageBatchCount by remember { mutableStateOf(3) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Slate900)
    ) {
        // Mock Camera Viewfinder View with Laser & Auto-Edge Box
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 60.dp, bottom = 140.dp, start = 20.dp, end = 20.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFF1E293B)),
            contentAlignment = Alignment.Center
        ) {
            // Simulated Paper Document with Auto Edge Detection Bounds
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .fillMaxHeight(0.82f)
                    .border(2.dp, PrimaryBlue, RoundedCornerShape(12.dp))
                    .background(PureWhite.copy(alpha = 0.95f))
                    .padding(16.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(color = PrimaryBlue, shape = RoundedCornerShape(6.dp)) {
                            Text(
                                "Auto-Edge: 99%",
                                style = MaterialTheme.typography.labelSmall,
                                color = PureWhite,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Icon(Icons.Default.CropFree, contentDescription = null, tint = PrimaryBlue)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Box(modifier = Modifier.fillMaxWidth(0.5f).height(12.dp).background(Slate200, RoundedCornerShape(4.dp)))
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(modifier = Modifier.fillMaxWidth(0.85f).height(8.dp).background(Slate100, RoundedCornerShape(4.dp)))
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(modifier = Modifier.fillMaxWidth(0.7f).height(8.dp).background(Slate100, RoundedCornerShape(4.dp)))
                }
            }

            // Realtime filter selector bar inside viewfinder
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 16.dp)
                    .background(Color(0xCC000000), RoundedCornerShape(20.dp))
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                FilterTab(
                    label = stringResource(R.string.filter_magic_color),
                    isSelected = selectedFilter == ScanFilter.MAGIC_COLOR
                ) { selectedFilter = ScanFilter.MAGIC_COLOR }

                FilterTab(
                    label = stringResource(R.string.filter_bw),
                    isSelected = selectedFilter == ScanFilter.BLACK_AND_WHITE
                ) { selectedFilter = ScanFilter.BLACK_AND_WHITE }

                FilterTab(
                    label = stringResource(R.string.filter_grayscale),
                    isSelected = selectedFilter == ScanFilter.GRAYSCALE
                ) { selectedFilter = ScanFilter.GRAYSCALE }

                FilterTab(
                    label = stringResource(R.string.filter_original),
                    isSelected = selectedFilter == ScanFilter.ORIGINAL
                ) { selectedFilter = ScanFilter.ORIGINAL }
            }
        }

        // Top Controls Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onCloseScanner,
                modifier = Modifier.background(Color(0x66000000), CircleShape)
            ) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = PureWhite)
            }

            Surface(
                color = Color(0x66000000),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.FlashAuto, contentDescription = null, tint = AmberWarning, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Auto Flash", style = MaterialTheme.typography.bodySmall, color = PureWhite)
                }
            }
        }

        // Bottom Shutter Controls
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(Color.Black.copy(alpha = 0.85f))
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Gallery import
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable { onPickFromGallery() }
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF334155)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = PureWhite)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Gallery", style = MaterialTheme.typography.labelSmall, color = Slate200)
                }

                // Shutter Button
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .border(4.dp, PureWhite, CircleShape)
                        .padding(6.dp)
                        .clip(CircleShape)
                        .background(PrimaryBlue)
                        .clickable {
                            pageBatchCount++
                            onCaptureScan(selectedFilter)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.CameraAlt, contentDescription = "Capture", tint = PureWhite, modifier = Modifier.size(28.dp))
                }

                // OCR & Batch Tray
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable { onRunOcr() }
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(PurpleLight)
                            .border(1.dp, PurpleOcr, RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.TextFields, contentDescription = null, tint = PurpleOcr)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("OCR Text ($pageBatchCount)", style = MaterialTheme.typography.labelSmall, color = PurpleOcr)
                }
            }
        }
    }
}

@Composable
fun FilterTab(label: String, isSelected: Boolean, onClick: () -> Unit) {
    Surface(
        color = if (isSelected) PrimaryBlue else Color.Transparent,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.clickable { onClick() }
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = PureWhite,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
