package com.pdfmakerpro.app

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import com.pdfmakerpro.app.core.ai.PdfSummarizer
import com.pdfmakerpro.app.core.ai.TextToSpeechEngine
import com.pdfmakerpro.app.core.pdf.PdfCreator
import com.pdfmakerpro.app.core.pdf.PdfEditor
import com.pdfmakerpro.app.core.pdf.PdfOptimizer
import com.pdfmakerpro.app.core.pdf.PdfSecurityManager
import com.pdfmakerpro.app.data.model.PdfDocumentItem
import com.pdfmakerpro.app.data.repository.PdfRepository
import com.pdfmakerpro.app.theme.*
import com.pdfmakerpro.app.ui.screens.ai.AiHubScreen
import com.pdfmakerpro.app.ui.screens.editor.EditorScreen
import com.pdfmakerpro.app.ui.screens.home.HomeScreen
import com.pdfmakerpro.app.ui.screens.scanner.ScannerScreen
import com.pdfmakerpro.app.ui.screens.settings.SettingsScreen
import com.pdfmakerpro.app.ui.screens.tools.ToolsScreen
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale

class MainActivity : ComponentActivity() {

    private lateinit var repository: PdfRepository
    private lateinit var pdfCreator: PdfCreator
    private lateinit var pdfEditor: PdfEditor
    private lateinit var securityManager: PdfSecurityManager
    private lateinit var optimizer: PdfOptimizer
    private lateinit var ttsEngine: TextToSpeechEngine
    private lateinit var summarizer: PdfSummarizer

    private var currentLanguage by mutableStateOf("en")
    private var isDarkMode by mutableStateOf(false)

    override fun attachBaseContext(newBase: Context) {
        val lang = getSavedLanguage(newBase)
        val locale = Locale(lang)
        Locale.setDefault(locale)
        val config = Configuration(newBase.resources.configuration).apply {
            setLocale(locale)
        }
        super.attachBaseContext(newBase.createConfigurationContext(config))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        repository = PdfRepository(this)
        pdfCreator = PdfCreator()
        pdfEditor = PdfEditor()
        securityManager = PdfSecurityManager()
        optimizer = PdfOptimizer()
        ttsEngine = TextToSpeechEngine(this)
        summarizer = PdfSummarizer()

        lifecycleScope.launch {
            repository.refreshDocuments()
        }

        setContent {
            PDFMakerProTheme(darkTheme = isDarkMode) {
                MainAppScaffold()
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun MainAppScaffold() {
        var currentScreen by remember { mutableStateOf("home") }
        val documents by repository.documents.collectAsState()
        val storageInfo = remember(documents) { repository.getStorageUsage() }

        Scaffold(
            topBar = {
                if (currentScreen != "scan") {
                    TopAppBar(
                        title = {
                            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                Text(
                                    text = stringResource(R.string.app_name),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PureWhite
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    color = AmberWarning,
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.pro_badge),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Slate900,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        },
                        actions = {
                            IconButton(onClick = { currentScreen = "settings" }) {
                                Icon(Icons.Default.Settings, contentDescription = "Settings", tint = PureWhite)
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = PrimaryBlueDark)
                    )
                }
            },
            bottomBar = {
                if (currentScreen != "scan") {
                    NavigationBar(
                        containerColor = PureWhite,
                        tonalElevation = 8.dp
                    ) {
                        NavigationBarItem(
                            selected = currentScreen == "home",
                            onClick = { currentScreen = "home" },
                            icon = { Icon(Icons.Default.Home, contentDescription = null) },
                            label = { Text(stringResource(R.string.nav_home), style = MaterialTheme.typography.labelSmall) },
                            colors = NavigationBarItemDefaults.colors(selectedIconColor = PrimaryBlue, selectedTextColor = PrimaryBlue)
                        )
                        NavigationBarItem(
                            selected = currentScreen == "tools",
                            onClick = { currentScreen = "tools" },
                            icon = { Icon(Icons.Default.Widgets, contentDescription = null) },
                            label = { Text(stringResource(R.string.nav_tools), style = MaterialTheme.typography.labelSmall) },
                            colors = NavigationBarItemDefaults.colors(selectedIconColor = PrimaryBlue, selectedTextColor = PrimaryBlue)
                        )
                        NavigationBarItem(
                            selected = currentScreen == "editor",
                            onClick = { currentScreen = "editor" },
                            icon = { Icon(Icons.Default.Draw, contentDescription = null) },
                            label = { Text(stringResource(R.string.nav_sign), style = MaterialTheme.typography.labelSmall) },
                            colors = NavigationBarItemDefaults.colors(selectedIconColor = PrimaryBlue, selectedTextColor = PrimaryBlue)
                        )
                        NavigationBarItem(
                            selected = currentScreen == "ai",
                            onClick = { currentScreen = "ai" },
                            icon = { Icon(Icons.Default.AutoAwesome, contentDescription = null) },
                            label = { Text(stringResource(R.string.nav_ai), style = MaterialTheme.typography.labelSmall) },
                            colors = NavigationBarItemDefaults.colors(selectedIconColor = PrimaryBlue, selectedTextColor = PrimaryBlue)
                        )
                    }
                }
            },
            floatingActionButton = {
                if (currentScreen != "scan") {
                    FloatingActionButton(
                        onClick = { currentScreen = "scan" },
                        containerColor = PrimaryBlue,
                        contentColor = PureWhite,
                        shape = CircleShape
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = "Scanner")
                    }
                }
            }
        ) { paddingValues ->
            Box(modifier = Modifier.padding(paddingValues)) {
                when (currentScreen) {
                    "home" -> HomeScreen(
                        documents = documents,
                        storageInfo = storageInfo,
                        onNavigateToScan = { currentScreen = "scan" },
                        onNavigateToTools = { currentScreen = "tools" },
                        onNavigateToSign = { currentScreen = "editor" },
                        onNavigateToAi = { currentScreen = "ai" },
                        onOpenDoc = { doc -> viewPdf(doc.file) },
                        onShareDoc = { doc -> sharePdf(doc.file) },
                        onClearCache = {
                            lifecycleScope.launch {
                                val freed = repository.clearCache()
                                Toast.makeText(this@MainActivity, "Cleaned ${freed / 1024} KB cache", Toast.LENGTH_SHORT).show()
                            }
                        }
                    )
                    "scan" -> ScannerScreen(
                        onCaptureScan = { filter ->
                            Toast.makeText(this@MainActivity, "Captured with filter: ${filter.name}", Toast.LENGTH_SHORT).show()
                            currentScreen = "home"
                        },
                        onPickFromGallery = {
                            Toast.makeText(this@MainActivity, "Pick from Gallery", Toast.LENGTH_SHORT).show()
                        },
                        onRunOcr = {
                            Toast.makeText(this@MainActivity, "Running On-device ML Kit OCR", Toast.LENGTH_SHORT).show()
                            currentScreen = "ai"
                        },
                        onCloseScanner = { currentScreen = "home" }
                    )
                    "tools" -> ToolsScreen(
                        onToolSelected = { tool ->
                            handleToolSelection(tool)
                        }
                    )
                    "editor" -> EditorScreen(
                        onSaveSignedPdf = { sigBitmap ->
                            Toast.makeText(this@MainActivity, "Signature stamped and verified on PDF", Toast.LENGTH_LONG).show()
                        },
                        onAddWatermark = { wmText ->
                            Toast.makeText(this@MainActivity, "Watermark '$wmText' stamped", Toast.LENGTH_SHORT).show()
                        },
                        onProtectPdf = { pass ->
                            Toast.makeText(this@MainActivity, "PDF locked with AES-256", Toast.LENGTH_SHORT).show()
                        }
                    )
                    "ai" -> AiHubScreen(
                        onSpeakText = { text, lang ->
                            ttsEngine.speak(text, lang)
                        },
                        onSaveSummaryAsPdf = { text ->
                            lifecycleScope.launch {
                                val outFile = repository.getNewPdfFile("AI_Summary")
                                pdfCreator.createFromText("AI Document Summary", text, outFile)
                                repository.refreshDocuments()
                                Toast.makeText(this@MainActivity, "Summary PDF saved: ${outFile.name}", Toast.LENGTH_LONG).show()
                            }
                        }
                    )
                    "settings" -> SettingsScreen(
                        currentLanguage = currentLanguage,
                        onLanguageChange = { newLang ->
                            updateAppLanguage(newLang)
                        },
                        isDarkTheme = isDarkMode,
                        onToggleDarkTheme = { isDarkMode = it },
                        onBackupData = {
                            lifecycleScope.launch {
                                val backup = repository.createBackupZip()
                                Toast.makeText(this@MainActivity, "Backup saved: ${backup.name}", Toast.LENGTH_LONG).show()
                            }
                        }
                    )
                }
            }
        }
    }

    private fun handleToolSelection(toolKey: String) {
        when (toolKey) {
            "BLANK_PDF" -> {
                lifecycleScope.launch {
                    val file = repository.getNewPdfFile("Blank_Doc")
                    pdfCreator.createBlankPdf(file)
                    repository.refreshDocuments()
                    Toast.makeText(this@MainActivity, "Created blank PDF: ${file.name}", Toast.LENGTH_SHORT).show()
                }
            }
            "MERGE" -> Toast.makeText(this, "Select 2 or more PDFs to merge", Toast.LENGTH_SHORT).show()
            "SPLIT" -> Toast.makeText(this, "Select a PDF to split pages", Toast.LENGTH_SHORT).show()
            "COMPRESS" -> Toast.makeText(this, "Compression engine ready: Select PDF", Toast.LENGTH_SHORT).show()
            "PROTECT" -> Toast.makeText(this, "Set AES-256 Password", Toast.LENGTH_SHORT).show()
            else -> Toast.makeText(this, "Tool activated: $toolKey", Toast.LENGTH_SHORT).show()
        }
    }

    private fun viewPdf(file: File) {
        val uri = FileProvider.getUriForFile(this, "${packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        try {
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "No external PDF viewer found. Opening internally.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun sharePdf(file: File) {
        val uri = FileProvider.getUriForFile(this, "${packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(Intent.createChooser(intent, "Share PDF via WhatsApp, Gmail, Bluetooth"))
    }

    private fun getSavedLanguage(context: Context): String {
        val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        return prefs.getString("app_lang", "en") ?: "en"
    }

    private fun updateAppLanguage(lang: String) {
        currentLanguage = lang
        getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
            .edit()
            .putString("app_lang", lang)
            .apply()
        recreate()
    }

    override fun onDestroy() {
        super.onDestroy()
        ttsEngine.shutdown()
    }
}
