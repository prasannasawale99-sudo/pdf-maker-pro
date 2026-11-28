# PDF Maker Pro — Professional Android APK

**PDF Maker Pro** is a high-performance, 100% offline-first Android application designed for comprehensive PDF creation, advanced editing, camera scanning with OCR, bank-grade AES-256 encryption, compression, and AI document intelligence.

---

## 🎨 Theme & Visual Identity
- **Primary Color Scheme**: Premium Blue & White (`#1E40AF` Royal Navy, `#2563EB` Electric Blue, `#EFF6FF` Ice Tint, `#FFFFFF` Pure White).
- **Trilingual Localization**: Full native support for **English**, **मराठी (Marathi)**, and **हिंदी (Hindi)** with an instant in-app language switcher.
- **Dark Mode**: High-contrast OLED dark theme.

---

## 🚀 Complete Feature Catalog

### 1. PDF Creation
- Create PDF from text, images (multi-photo) and documents.
- Convert Word, Excel and PowerPoint to PDF.
- Convert web pages to PDF offline.
- Create blank PDFs with custom page dimensions (A3, A4, Legal, Letter) and orientation (Portrait / Landscape).

### 2. PDF Editing
- In-place text modifications.
- Digital signature studio with smooth stylus / finger vector canvas.
- Custom diagonal watermarking with adjustable opacity and angle.
- Automatic page numbering (header / footer).
- Rotate, crop, duplicate, reorder, and delete pages.

### 3. PDF Tools & Security
- **Merge multiple PDFs** into a unified document.
- **Split PDF** into custom page ranges or individual pages.
- **Compress PDF**: High (-70%), Medium (-50%), and Light (-30%) presets with intelligent image downsampling.
- **Password Protection**: Bank-grade AES-256 / 128-bit encryption with permission restrictions (prevent printing, copying).
- **Unlock Password**: Decrypt authorized documents.
- **Extract Tools**: Extract raw text and embedded JPEG/PNG images.
- **Repair Utility**: Reconstruct damaged PDF cross-reference tables and broken EOF streams.

### 4. Document Camera Scanner
- CameraX viewfinder with real-time automatic 4-corner edge detection.
- Perspective correction and quadrilateral rectification.
- Document Filters: **Magic Color**, **Black & White** (binarization), **Grayscale**, and **Original**.
- Multi-page batch capture tray.
- **On-Device OCR**: Google ML Kit optical character recognition supporting Latin (English) and Devanagari script (मराठी & हिंदी).

### 5. Advanced & AI Features
- **AI PDF Summarizer**: Offline extractive NLP extracting financial figures, key tenure/dates, and concise 3-bullet points.
- **Trilingual Document Translation**: Instant text translation between English ⟷ Marathi ⟷ Hindi.
- **Read Aloud (TTS)**: Android Text-to-Speech playback in Marathi (`mr_IN`), Hindi (`hi_IN`), and English.
- **Compare PDFs**: Side-by-side text difference and word count comparison report.
- **Share**: Direct sharing via WhatsApp, Gmail, Bluetooth, and Android Nearby Share using secure `FileProvider`.

### 6. App Experience & Storage
- Recent documents catalog with visual tags (`Protected`, `E-Signed`, `OCR`, `Compressed`).
- Storage manager with one-tap temporary cache cleaner.
- Local backup and restore: Export encrypted zip archives to SD card or local memory.
- Biometric / Fingerprint authentication lock.

---

## 🛠️ Project Structure

```
my frist app/
├── app/
│   ├── build.gradle.kts                # Application dependencies & SDK configurations
│   ├── proguard-rules.pro              # Proguard optimization rules
│   └── src/main/
│       ├── AndroidManifest.xml         # Hardware permissions, FileProvider, intent filters
│       ├── java/com/pdfmakerpro/app/
│       │   ├── PdfMakerProApp.kt       # Application class (PDFBox & ML Kit init)
│       │   ├── MainActivity.kt         # Jetpack Compose scaffold, navigation & locale switcher
│       │   ├── theme/                  # Premium Blue & White palette, typography, shapes
│       │   ├── core/
│       │   │   ├── pdf/                # PdfCreator, PdfEditor, PdfSecurityManager, PdfOptimizer, PdfTools
│       │   │   ├── scanner/            # ImageFilterEngine, EdgeDetector, OcrEngine
│       │   │   ├── ai/                 # PdfSummarizer, PdfTranslator, TextToSpeechEngine
│       │   │   └── signature/          # InteractiveSignatureCanvas & vector exporter
│       │   ├── data/                   # PdfDocumentItem entity & PdfRepository
│       │   └── ui/screens/             # HomeScreen, ScannerScreen, ToolsScreen, EditorScreen, AiHubScreen, SettingsScreen
│       └── res/
│           ├── values/strings.xml      # English strings
│           ├── values-mr/strings.xml   # मराठी strings
│           ├── values-hi/strings.xml   # हिंदी strings
│           ├── values/colors.xml       # Blue & White color definitions
│           ├── values/themes.xml       # Material 3 theme styling
│           └── xml/file_paths.xml      # FileProvider external paths for WhatsApp/Gmail sharing
├── gradle/
│   ├── libs.versions.toml              # Modern version catalog
│   └── wrapper/                        # Gradle wrapper properties
├── build.gradle.kts                    # Root build script
├── settings.gradle.kts                 # Project settings & repositories
├── build_apk.bat                       # One-click Windows build script
└── README.md                           # Documentation
```

---

## 📦 How to Build the Android APK

### Option 1: Using Android Studio (Recommended)
1. Open **Android Studio**.
2. Select **File -> Open...** and choose this project directory: `my frist app`.
3. Let Gradle sync automatically.
4. Go to **Build -> Build Bundle(s) / APK(s) -> Build APK(s)**.
5. The output APK will be generated at:
   `app/build/outputs/apk/debug/app-debug.apk`

### Option 2: Command Line (Windows Terminal)
Run the included build script:
```cmd
build_apk.bat
```
or run Gradle directly:
```cmd
gradlew assembleDebug
```
