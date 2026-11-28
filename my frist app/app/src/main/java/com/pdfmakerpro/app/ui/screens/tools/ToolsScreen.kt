package com.pdfmakerpro.app.ui.screens.tools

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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pdfmakerpro.app.R
import com.pdfmakerpro.app.theme.*

@Composable
fun ToolsScreen(
    onToolSelected: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Slate50)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 80.dp)
    ) {
        // Search Header
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search 28+ PDF Tools...", style = MaterialTheme.typography.bodyMedium) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Slate500) },
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = PureWhite,
                    unfocusedContainerColor = PureWhite,
                    focusedBorderColor = PrimaryBlue,
                    unfocusedBorderColor = Slate200
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Category 1: PDF Creation
        item {
            CategorySection(
                title = stringResource(R.string.cat_create),
                icon = Icons.Default.AddCircle,
                accentColor = PrimaryBlue
            ) {
                ToolGridItem(icon = Icons.Default.TextFields, label = "Text to PDF") { onToolSelected("TEXT_TO_PDF") }
                ToolGridItem(icon = Icons.Default.AddPhotoAlternate, label = "Photos to PDF") { onToolSelected("IMG_TO_PDF") }
                ToolGridItem(icon = Icons.Default.Description, label = "Office to PDF") { onToolSelected("OFFICE_TO_PDF") }
                ToolGridItem(icon = Icons.Default.Language, label = "Web to PDF") { onToolSelected("WEB_TO_PDF") }
                ToolGridItem(icon = Icons.Default.NoteAdd, label = "Blank Canvas") { onToolSelected("BLANK_PDF") }
                ToolGridItem(icon = Icons.Default.AspectRatio, label = "Custom Sizes") { onToolSelected("CUSTOM_SIZES") }
            }
        }

        // Category 2: PDF Editing
        item {
            CategorySection(
                title = stringResource(R.string.cat_edit),
                icon = Icons.Default.Edit,
                accentColor = EmeraldSuccess
            ) {
                ToolGridItem(icon = Icons.Default.Draw, label = "Digital Sign") { onToolSelected("DIGITAL_SIGN") }
                ToolGridItem(icon = Icons.Default.BrandingWatermark, label = "Watermark") { onToolSelected("WATERMARK") }
                ToolGridItem(icon = Icons.Default.FormatListNumbered, label = "Page Numbers") { onToolSelected("PAGE_NUMBERS") }
                ToolGridItem(icon = Icons.Default.FormatColorFill, label = "Annotate & Draw") { onToolSelected("ANNOTATE") }
                ToolGridItem(icon = Icons.Default.RotateRight, label = "Rotate & Order") { onToolSelected("ROTATE") }
                ToolGridItem(icon = Icons.Default.DeleteSweep, label = "Delete Pages") { onToolSelected("DELETE_PAGES") }
            }
        }

        // Category 3: PDF Security & File Tools
        item {
            CategorySection(
                title = stringResource(R.string.cat_tools),
                icon = Icons.Default.Shield,
                accentColor = AmberWarning
            ) {
                ToolGridItem(icon = Icons.Default.CallMerge, label = "Merge PDFs") { onToolSelected("MERGE") }
                ToolGridItem(icon = Icons.Default.CallSplit, label = "Split PDF") { onToolSelected("SPLIT") }
                ToolGridItem(icon = Icons.Default.Compress, label = "Compress Size") { onToolSelected("COMPRESS") }
                ToolGridItem(icon = Icons.Default.Lock, label = "Protect Pass") { onToolSelected("PROTECT") }
                ToolGridItem(icon = Icons.Default.LockOpen, label = "Unlock PDF") { onToolSelected("UNLOCK") }
                ToolGridItem(icon = Icons.Default.Build, label = "Repair Damaged") { onToolSelected("REPAIR") }
            }
        }

        // Category 4: AI & Advanced Tools
        item {
            CategorySection(
                title = stringResource(R.string.cat_ai),
                icon = Icons.Default.AutoAwesome,
                accentColor = PurpleOcr
            ) {
                ToolGridItem(icon = Icons.Default.Summarize, label = "AI Summarizer") { onToolSelected("AI_SUMMARY") }
                ToolGridItem(icon = Icons.Default.Translate, label = "Translate PDF") { onToolSelected("TRANSLATE") }
                ToolGridItem(icon = Icons.Default.RecordVoiceOver, label = "Read Aloud (TTS)") { onToolSelected("TTS") }
                ToolGridItem(icon = Icons.Default.Compare, label = "Compare PDFs") { onToolSelected("COMPARE") }
                ToolGridItem(icon = Icons.Default.QrCodeScanner, label = "QR / Barcode") { onToolSelected("QR_SCAN") }
                ToolGridItem(icon = Icons.Default.Search, label = "Deep Search") { onToolSelected("SEARCH") }
            }
        }
    }
}

@Composable
fun CategorySection(
    title: String,
    icon: ImageVector,
    accentColor: Color,
    content: @Composable RowScope.() -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Slate200),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(accentColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(16.dp))
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(title, style = MaterialTheme.typography.titleSmall, color = Slate800)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                content = content
            )
        }
    }
}

@Composable
fun ToolGridItem(icon: ImageVector, label: String, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable { onClick() }
            .padding(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Slate50)
                .border(1.dp, Slate200, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Slate700,
            maxLines = 1
        )
    }
}
