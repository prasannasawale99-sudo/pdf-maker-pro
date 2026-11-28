@echo off
echo ========================================================
echo       PDF Maker Pro - Android APK Build Assistant
echo ========================================================
echo.
echo [1/3] Checking Java and Android SDK environment...
if defined ANDROID_HOME (
    echo [OK] ANDROID_HOME is set: %ANDROID_HOME%
) else (
    echo [INFO] ANDROID_HOME not set globally. Ensure Android Studio or SDK is installed.
)

if defined JAVA_HOME (
    echo [OK] JAVA_HOME is set: %JAVA_HOME%
) else (
    echo [INFO] Defaulting to system java...
)

echo.
echo [2/3] Building PDF Maker Pro Android APK...
echo Running Gradle build: assembleDebug ...
call gradlew.bat assembleDebug

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ========================================================
    echo [SUCCESS] APK Built successfully!
    echo Location: app\build\outputs\apk\debug\app-debug.apk
    echo ========================================================
) else (
    echo.
    echo [NOTE] To build directly inside Android Studio:
    echo 1. Open Android Studio
    echo 2. File - Open - Select this folder: %CD%
    echo 3. Click 'Build' - 'Build Bundle(s) / APK(s)' - 'Build APK(s)'
)

pause
