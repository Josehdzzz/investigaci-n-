Write-Host ""
Write-Host "========================================="
Write-Host " STARTING RECHARGE SYSTEM "
Write-Host "========================================="
Write-Host ""

# ROOT DIRECTORY

$root =
    Split-Path $PSScriptRoot -Parent

# PROJECT PATHS

$bankSimulator =
    Join-Path $root "bank-simulator"

$rechargeClient =
    Join-Path $root "demo-recharge-client"

# START BANK SIMULATOR

Start-Process powershell `
    -ArgumentList `
    "-NoExit",
    "-Command",
    "cd '$bankSimulator'; .\gradlew.bat run"

Write-Host "Bank Simulator started"

# WAIT A BIT

Start-Sleep -Seconds 5

# START RECHARGE CLIENT

Start-Process powershell `
    -ArgumentList `
    "-NoExit",
    "-Command",
    "cd '$rechargeClient'; .\gradlew.bat bootRun"

Write-Host "Recharge Client started"

Write-Host ""
Write-Host "========================================="
Write-Host " SYSTEM READY "
Write-Host "========================================="