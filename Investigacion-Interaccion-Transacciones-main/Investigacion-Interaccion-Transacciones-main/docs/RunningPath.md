# This is the running path to correctly start the project

## Running the project 
Prerequisites 
- Java 21
- Python
- Maven 
- Redis
- Postgre
- Docker Destop 

### How to start the system in docker
Contenerize using docker 
````shell
docker compose up -d 
````
- Redis dashboard: 
    "http://redis-recharge:6379"


- Postgre: 
    "http://recharge-client-postgres:5432/recharge_client_db"
    - Credentials: 
        - user: postgres
        - password: postgres

- Bank Simulator: 
    "http://bank-simulator:9090"

- Recharge Client: 
    "http://demo-recharge-client:8080"

### How to run the local scripts
#### PowerShell
Go to: 
````shell
demo-scripts/
````
You could use a Test for masive concurrent transactions 
Run: 
````shell
.\create-recharges-flow.ps1
````
````shell
1..20 | ForEach-Object {

    $userId = Get-Random -Minimum 100000 -Maximum 999999
    $phone = Get-Random -Minimum 60000000 -Maximum 89999999
    $amount = Get-Random -Minimum 100000 -Maximum 1000000

    Start-Job {

        param($userId, $phone, $amount)

        Invoke-RestMethod `
            -Uri "http://localhost:8080/api/recharges" `
            -Method POST `
            -ContentType "application/json" `
            -Body "{
                `"userId`": $userId,
                `"phoneNumber`": `"$phone`",
                `"amount`": $amount
            }"

    } -ArgumentList $userId, $phone, $amount
}
````
Monitoring script: 
````shell
.\monitor-transactions.ps1
````
````shell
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
````

#### The monitoring transactions 
The monitoring scripts to observe live transaction updates displays this key data: 
- Transaction ID
- Status
- Retry count
- Amount 
- Live updates with color indicators
