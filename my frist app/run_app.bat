@echo off
set APP_HTML=%~dp0web_app\index.html

echo ===================================================
echo     Launching PDF Maker Pro (Desktop App Mode)
echo ===================================================
echo.

if exist "C:\Program Files\Google\Chrome\Application\chrome.exe" (
    start "" "C:\Program Files\Google\Chrome\Application\chrome.exe" --app="file:///%APP_HTML%" --window-size=430,860
    exit /b
)

if exist "C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe" (
    start "" "C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe" --app="file:///%APP_HTML%" --window-size=430,860
    exit /b
)

start "" "%APP_HTML%"
