Write-Host ""
Write-Host "========================================="
Write-Host " STOPPING RECHARGE SYSTEM "
Write-Host "========================================="
Write-Host ""

Get-CimInstance Win32_Process |
Where-Object {

    $_.Name -eq "java.exe" -and
    (
        $_.CommandLine -like "*bank-simulator*" -or
        $_.CommandLine -like "*demo-recharge-client*"
    )

} | ForEach-Object {

    Stop-Process -Id $_.ProcessId -Force

    Write-Host "Stopped process:" $_.ProcessId
}

Write-Host ""
Write-Host "========================================="
Write-Host " SYSTEM STOPPED "
Write-Host "========================================="