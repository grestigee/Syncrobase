# setup_scheduler.ps1
# Requires Run as Administrator

$TaskName = "POS_Daily_Backup"
# Update this path if you move the daily_backup.bat file!
$ScriptPath = "C:\Users\DAFI\Downloads\Aplikasi Inventaris Produk\scripts\daily_backup.bat"

# 1. Validation to ensure the batch script exists
if (-not (Test-Path $ScriptPath)) {
    Write-Host "Error: Cannot find the batch script at '$ScriptPath'" -ForegroundColor Red
    Write-Host "Please update the `$ScriptPath variable inside this PowerShell script to match the actual location." -ForegroundColor Yellow
    exit
}

# 2. Define the Action (What to execute)
# Launch cmd.exe and pass the bat file path as an argument
$Action = New-ScheduledTaskAction -Execute "cmd.exe" -Argument "/c `"$ScriptPath`""

# 3. Define the Trigger (When to execute)
# Schedule to trigger daily strictly at 02:00 AM
$Trigger = New-ScheduledTaskTrigger -Daily -At 2:00AM

# 4. Define the Principal (Who/How it executes)
# Run under the native 'SYSTEM' account with the highest privileges to ensure no permission blocks
$Principal = New-ScheduledTaskPrincipal -UserId "SYSTEM" -LogonType ServiceAccount -RunLevel Highest

# 5. Register the Task in Windows Task Scheduler
try {
    Register-ScheduledTask -TaskName $TaskName -Action $Action -Trigger $Trigger -Principal $Principal -Description "Automated Daily PostgreSQL and File System Backup for the POS System" -Force
    Write-Host "SUCCESS: Scheduled task '$TaskName' has been successfully created." -ForegroundColor Green
    Write-Host "The backup script will now execute automatically every day at 02:00 AM with SYSTEM privileges." -ForegroundColor Cyan
} catch {
    Write-Host "FAILED: Could not register the scheduled task. Ensure you are running this PowerShell instance as Administrator." -ForegroundColor Red
    Write-Host $_.Exception.Message -ForegroundColor Red
}
