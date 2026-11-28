package com.pdfmakerpro.app.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pdfmakerpro.app.R
import com.pdfmakerpro.app.data.model.PdfDocumentItem
import com.pdfmakerpro.app.theme.*

@Composable
fun HomeScreen(
    documents: List<PdfDocumentItem>,
    storageInfo: Pair<Long, Int>,
    onNavigateToScan: () -> Unit,
    onNavigateToTools: () -> Unit,
    onNavigateToSign: () -> Unit,
    onNavigateToAi: () -> Unit,
    onOpenDoc: (PdfDocumentItem) -> Unit,
    onShareDoc: (PdfDocumentItem) -> Unit,
    onClearCache: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Slate50)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 80.dp)
    ) {
        // AI Document Quick Banner
        item {
            AiBanner(onExploreAi = onNavigateToAi, onFastCompress = onNavigateToTools)
        }

        // Essential Actions 4-Grid
        item {
            Text(
                text = stringResource(R.string.quick_actions),
                style = MaterialTheme.typography.titleSmall,
                color = Slate700,
                modifier = Modifier.padding(bottom = 6.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickActionCard(
                    icon = Icons.Default.CameraAlt,
                    title = stringResource(R.string.action_cam_scan),
                    subtitle = "Auto OCR",
                    containerColor = BlueTintIce,
                    iconColor = PrimaryBlue,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToScan
                )
                QuickActionCard(
                    icon = Icons.Default.AddPhotoAlternate,
                    title = stringResource(R.string.action_img_to_pdf),
                    subtitle = "Multi-Photo",
                    containerColor = Color(0xFFEEF2FF),
                    iconColor = Color(0xFF4F46E5),
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToTools
                )
                QuickActionCard(
                    icon = Icons.Default.Draw,
                    title = stringResource(R.string.action_sign),
                    subtitle = "Digital",
                    containerColor = EmeraldLight,
                    iconColor = EmeraldSuccess,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToSign
                )
                QuickActionCard(
                    icon = Icons.Default.Lock,
                    title = stringResource(R.string.action_protect),
                    subtitle = "AES-256",
                    containerColor = AmberLight,
                    iconColor = AmberWarning,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToTools
                )
            }
        }

        // Popular Tools Strip
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Slate200),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "POPULAR PDF TOOLS",
                            style = MaterialTheme.typography.labelSmall,
                            color = Slate500,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = stringResource(R.string.view_all_tools),
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = PrimaryBlue,
                            modifier = Modifier.clickable { onNavigateToTools() }
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ToolChip(icon = Icons.Default.CallMerge, label = "Merge") { onNavigateToTools() }
                        ToolChip(icon = Icons.Default.CallSplit, label = "Split") { onNavigateToTools() }
                        ToolChip(icon = Icons.Default.Compress, label = "Compress") { onNavigateToTools() }
                        ToolChip(icon = Icons.Default.Description, label = "Word/Excel") { onNavigateToTools() }
                        ToolChip(icon = Icons.Default.TextFields, label = "OCR Text") { onNavigateToTools() }
                    }
                }
            }
        }

        // Recent Documents Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.recent_docs),
                    style = MaterialTheme.typography.titleSmall,
                    color = Slate700
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Folder, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.file_manager),
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = PrimaryBlue
                    )
                }
            }
        }

        // Recent Documents List
        if (documents.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Slate200),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(40.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No PDFs Created Yet",
                            style = MaterialTheme.typography.titleSmall,
                            color = Slate800
                        )
                        Text(
                            text = "Tap Cam Scan or Img to PDF to create your first document",
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate500
                        )
                    }
                }
            }
        } else {
            items(documents) { doc ->
                DocumentRowItem(
                    doc = doc,
                    onClick = { onOpenDoc(doc) },
                    onShare = { onShareDoc(doc) }
                )
            }
        }

        // Storage Usage & Optimization Card
        item {
            val (totalBytes, count) = storageInfo
            val usedMb = String.format("%.1f MB", totalBytes / (1024.0 * 1024.0))
            Card(
                colors = CardDefaults.cardColors(containerColor = Slate900),
                shape = RoundedCornerShape(16.dp),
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
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF1E293B)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Storage, contentDescription = null, tint = PrimaryBlueLight)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Local PDF Storage", style = MaterialTheme.typography.titleSmall, color = PureWhite)
                            Text("$count files • $usedMb used", style = MaterialTheme.typography.bodySmall, color = Slate500)
                        }
                    }
                    Button(
                        onClick = onClearCache,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text("Clean Cache", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}

@Composable
fun AiBanner(onExploreAi: () -> Unit, onFastCompress: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(PrimaryBlueDark, Color(0xFF4338CA), PrimaryBlue)
                )
            )
            .padding(16.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "AI DOCUMENT HUB",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFFDE68A),
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Summarize & Translate PDFs Instantly",
                        style = MaterialTheme.typography.titleMedium,
                        color = PureWhite
                    )
                    Text(
                        text = "Extract summaries or translate into Marathi & Hindi 100% locally.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFDBEAFE)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0x33FFFFFF)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color(0xFFFDE68A))
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onExploreAi,
                    colors = ButtonDefaults.buttonColors(containerColor = PureWhite, contentColor = PrimaryBlueDark),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.FlashOn, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Open AI Tools", style = MaterialTheme.typography.labelSmall)
                }
                OutlinedButton(
                    onClick = onFastCompress,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PureWhite),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x66FFFFFF)),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text("Compress PDF", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Composable
fun QuickActionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    containerColor: Color,
    iconColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BlueTintIce)
    ) {
        Column(
            modifier = Modifier.padding(10.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(containerColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(title, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = Slate800)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = Slate500)
        }
    }
}

@Composable
fun ToolChip(icon: ImageVector, label: String, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.clickable { onClick() },
        color = Slate50,
        shape = RoundedCornerShape(10.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Slate200)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(label, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium), color = Slate700)
        }
    }
}

@Composable
fun DocumentRowItem(
    doc: PdfDocumentItem,
    onClick: () -> Unit,
    onShare: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Slate200)
    ) {
        Row(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (doc.isProtected) AmberLight else BlueTintIce),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (doc.isProtected) Icons.Default.Lock else Icons.Default.PictureAsPdf,
                        contentDescription = null,
                        tint = if (doc.isProtected) AmberWarning else PrimaryBlue
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = doc.title,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = Slate900,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(doc.formattedSize, style = MaterialTheme.typography.bodySmall, color = Slate500)
                        if (doc.isProtected) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(color = AmberLight, shape = RoundedCornerShape(4.dp)) {
                                Text("Protected", style = MaterialTheme.typography.labelSmall, color = AmberWarning, modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp))
                            }
                        }
                        if (doc.isSigned) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(color = EmeraldLight, shape = RoundedCornerShape(4.dp)) {
                                Text("Signed", style = MaterialTheme.typography.labelSmall, color = EmeraldSuccess, modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp))
                            }
                        }
                    }
                }
            }

            IconButton(onClick = onShare) {
                Icon(Icons.Default.Share, contentDescription = "Share", tint = Slate500)
            }
        }
    }
}
