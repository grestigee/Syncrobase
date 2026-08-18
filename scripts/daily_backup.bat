@echo off
setlocal

:: ========================================
:: 1. Configuration Block
:: ========================================
:: Change these paths and credentials according to your production environment!
set "BACKUP_DIR=C:\app\backups"
set "UPLOADS_DIR=C:\Users\DAFI\Downloads\Aplikasi Inventaris Produk\uploads"
set "DB_NAME=pos_inventory"
set "DB_USER=postgres"
set "PGPASSWORD=your_secure_password"
set "PG_DUMP_EXE=C:\Program Files\PostgreSQL\15\bin\pg_dump.exe"

:: Create backup directory if it does not exist
if not exist "%BACKUP_DIR%" mkdir "%BACKUP_DIR%"

:: ========================================
:: 2. Timestamping (YYYY-MM-DD_HH-MM)
:: ========================================
:: Using wmic to safely get a locale-independent datetime string
for /f "tokens=2 delims==" %%I in ('wmic os get localdatetime /value') do set datetime=%%I
set "YYYY=%datetime:~0,4%"
set "MM=%datetime:~4,2%"
set "DD=%datetime:~6,2%"
set "HH=%datetime:~8,2%"
set "MIN=%datetime:~10,2%"
set "TIMESTAMP=%YYYY%-%MM%-%DD%_%HH%-%MIN%"

:: ========================================
:: 3. Database Backup (pg_dump Custom Format)
:: ========================================
echo [%TIMESTAMP%] Starting Database Backup...
set "DB_BACKUP_FILE=%BACKUP_DIR%\%DB_NAME%_%TIMESTAMP%.dump"
"%PG_DUMP_EXE%" -U "%DB_USER%" -d "%DB_NAME%" -F c -f "%DB_BACKUP_FILE%"
if %errorlevel% neq 0 (
    echo Error during database backup!
) else (
    echo Database backup successful: %DB_BACKUP_FILE%
)

:: ========================================
:: 4. Filesystem Backup (Uploads zip)
:: ========================================
echo [%TIMESTAMP%] Starting Uploads Directory Backup...
set "UPLOADS_BACKUP_FILE=%BACKUP_DIR%\uploads_%TIMESTAMP%.zip"

:: Ensure the uploads directory actually exists before trying to compress it
if exist "%UPLOADS_DIR%" (
    :: Using native Windows tar to create a zip file
    tar -a -c -f "%UPLOADS_BACKUP_FILE%" -C "%UPLOADS_DIR%" *
    if %errorlevel% neq 0 (
        echo Error during filesystem backup!
    ) else (
        echo Filesystem backup successful: %UPLOADS_BACKUP_FILE%
    )
) else (
    echo Warning: Uploads directory "%UPLOADS_DIR%" does not exist. Skipping filesystem backup.
)

:: ========================================
:: 5. Retention Policy (Delete older than 30 days)
:: ========================================
echo [%TIMESTAMP%] Applying Retention Policy (Deleting backups older than 30 days)...
ForFiles /P "%BACKUP_DIR%" /M *.dump /D -30 /C "cmd /c del @file" 2>nul
ForFiles /P "%BACKUP_DIR%" /M *.zip /D -30 /C "cmd /c del @file" 2>nul
echo Retention policy applied successfully.

echo [%TIMESTAMP%] Daily Backup Process Completed!
endlocal
