Write-Host ""
Write-Host "========================================="
Write-Host " STOPPING RECHARGE SYSTEM "
Write-Host "========================================="
Write-Host ""

# =========================================
# STOP JAVA PROCESS
# =========================================

Get-CimInstance Win32_Process |
Where-Object {

    $_.Name -eq "java.exe" -and
    $_.CommandLine -like "*demo-recharge-client*"

} | ForEach-Object {

    Stop-Process -Id $_.ProcessId -Force

    Write-Host "Stopped Java process:" $_.ProcessId
}

# =========================================
# STOP PYTHON PROCESS
# =========================================

Get-CimInstance Win32_Process |
Where-Object {

    $_.Name -eq "python.exe" -and
    $_.CommandLine -like "*bank-simulator*"

} | ForEach-Object {

    Stop-Process -Id $_.ProcessId -Force

    Write-Host "Stopped Python process:" $_.ProcessId
}

Write-Host ""
Write-Host "========================================="
Write-Host " SYSTEM STOPPED "
Write-Host "========================================="