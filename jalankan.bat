@echo off
title PeduliPangan - Sistem Evaluasi Pemborosan Makanan
echo Mengompilasi aplikasi PeduliPangan...
if not exist build mkdir build
javac -encoding UTF-8 -cp "lib/sqlite-jdbc.jar" -d build src/pedulipangan/*.java src/pedulipangan/database/*.java src/pedulipangan/model/*.java src/pedulipangan/service/*.java src/pedulipangan/view/*.java
if %errorlevel% neq 0 (
    echo Kompilasi gagal!
    pause
    exit /b %errorlevel%
)
echo Menjalankan aplikasi PeduliPangan...
java -cp "build;lib/sqlite-jdbc.jar" pedulipangan.Main
