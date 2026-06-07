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

# =========================================
# START PYTHON BANK SIMULATOR
# =========================================

Start-Process powershell `
    -ArgumentList `
    "-NoExit",
    "-Command",
    @"
cd '$bankSimulator'

Write-Host ''
Write-Host 'Starting Python Bank Simulator...'

python main.py
"@

Write-Host "Bank Simulator started"

# WAIT A BIT

Start-Sleep -Seconds 3

# =========================================
# START SPRING BOOT CLIENT
# =========================================

Start-Process powershell `
    -ArgumentList `
    "-NoExit",
    "-Command",
    @"
cd '$rechargeClient'

Write-Host ''
Write-Host 'Starting Recharge Client...'

.\gradlew.bat bootRun
"@

Write-Host "Recharge Client started"

Write-Host ""
Write-Host "========================================="
Write-Host " SYSTEM READY "
Write-Host "========================================="