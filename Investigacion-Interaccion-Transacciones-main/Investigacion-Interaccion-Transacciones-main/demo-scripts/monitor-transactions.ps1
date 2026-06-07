while ($true) {

    Clear-Host

    $transactions = Invoke-RestMethod `
        -Uri "http://localhost:8080/api/recharges" `
        -Method GET

    Write-Host ""
    Write-Host "==============================================================="
    Write-Host "                LIVE TRANSACTION MONITOR"
    Write-Host "==============================================================="
    Write-Host ""

    $header = "{0,-40} {1,-15} {2,-10} {3,-12}" -f `
        "TRANSACTION ID",
        "STATUS",
        "RETRIES",
        "AMOUNT"

    Write-Host $header -ForegroundColor Cyan

    Write-Host (
        "-" * 85
    )

    # Assume all transactions finished
    $allFinished = $true

    foreach ($tx in $transactions) {

        $line = "{0,-40} {1,-15} {2,-10} {3,-12}" -f `
            $tx.transactionId,
            $tx.status,
            $tx.retryCount,
            $tx.amount

        switch ($tx.status) {

            "CONFIRMED" {

                Write-Host `
                    $line `
                    -ForegroundColor Green
            }

            "FAILED" {

                Write-Host `
                    $line `
                    -ForegroundColor Red
            }

            "PROCESSING" {

                $allFinished = $false

                Write-Host `
                    $line `
                    -ForegroundColor Yellow
            }

            "PENDING" {

                $allFinished = $false

                Write-Host `
                    $line `
                    -ForegroundColor DarkYellow
            }

            default {

                $allFinished = $false

                Write-Host `
                    $line `
                    -ForegroundColor White
            }
        }
    }

    # CHECK IF EVERYTHING FINISHED

    if ($allFinished) {

        Write-Host ""
        Write-Host "==============================================================="
        Write-Host `
            " ALL TRANSACTIONS FINISHED " `
            -ForegroundColor Cyan

        Write-Host "==============================================================="
        Write-Host ""

        # SUMMARY

        $confirmed =
            ($transactions |
                Where-Object {
                    $_.status -eq "CONFIRMED"
                }).Count

        $failed =
            ($transactions |
                Where-Object {
                    $_.status -eq "FAILED"
                }).Count

        Write-Host `
            "Confirmed Transactions: $confirmed" `
            -ForegroundColor Green

        Write-Host `
            "Failed Transactions: $failed" `
            -ForegroundColor Red

        Write-Host ""

        break
    }

    Start-Sleep -Seconds 1
}