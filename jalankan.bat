@echo off
setlocal
cd /d "%~dp0"
title PeduliPangan - Sistem Evaluasi Pemborosan Makanan

:: Mode Live Auto-Reload: jalankan.bat live (atau watch / dev)
if /I "%~1"=="live" goto :LIVE_MODE
if /I "%~1"=="watch" goto :LIVE_MODE
if /I "%~1"=="dev" goto :LIVE_MODE

:: Mode Pengujian Otomatis: jalankan.bat test
if /I "%~1"=="test" goto :TEST_MODE

:: Mode Normal (Kompilasi bersih + tutup jendela lama jika masih terbuka + jalankan versi terbaru)
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0scripts\live_reload.ps1" -Mode once
if %errorlevel% neq 0 (
    echo.
    echo Kompilasi gagal! Silakan periksa pesan kesalahan di atas.
    pause
    exit /b %errorlevel%
)

echo Menjalankan aplikasi PeduliPangan...
start "" javaw -cp "build;lib/sqlite-jdbc.jar" pedulipangan.Main
exit /b 0

:LIVE_MODE
title PeduliPangan - Live Reload (Auto-Update UI ^& Fitur)
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0scripts\live_reload.ps1" -Mode watch
exit /b %errorlevel%

:TEST_MODE
title PeduliPangan - Pengujian Sistem Otomatis
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0scripts\live_reload.ps1" -Mode test
if %errorlevel% neq 0 pause
exit /b %errorlevel%
