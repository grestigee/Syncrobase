@echo off
title Sistem Inventaris POS Enterprise
color 0A

echo ===================================================
echo     SISTEM INVENTARIS POS ENTERPRISE (Offline)
echo ===================================================
echo.
echo Memeriksa instalasi Java...
java -version >nul 2>&1
IF %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Java tidak terdeteksi di komputer Anda!
    echo Silakan instal Java JRE 17 atau versi terbaru terlebih dahulu.
    echo Tekan tombol apa saja untuk keluar...
    pause >nul
    exit
)

echo Java terdeteksi. 
echo.
start "Server POS Enterprise" cmd /k "java -jar Aplikasi_Inventaris.jar"

echo.
echo Harap tunggu sekitar 15 detik sementara server menyala...
echo JANGAN TUTUP JENDELA HITAM SERVER YANG BARU MUNCUL!
ping 127.0.0.1 -n 16 > nul

echo.
echo Membuka browser secara otomatis...
start http://localhost:8080

