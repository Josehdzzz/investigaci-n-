1..20 | ForEach-Object {

    # Random userId
    $userId = Get-Random `
        -Minimum 100000 `
        -Maximum 999999

    # Random phone
    $phoneNumber = Get-Random `
        -Minimum 60000000 `
        -Maximum 89999999

    # Random amount
    $amount = Get-Random `
        -Minimum 100000 `
        -Maximum 1000000

    Start-Job {

        param($userId, $phoneNumber, $amount)

        $response = Invoke-RestMethod `
            -Uri "http://localhost:8080/api/recharges" `
            -Method POST `
            -ContentType "application/json" `
            -Body "{
                `"userId`": $userId,
                `"phoneNumber`": `"$phoneNumber`",
                `"amount`": $amount
            }"

        Write-Host ""
        Write-Host "Recharge Created"
        Write-Host "Transaction ID:" `
            $response.transactionId
        Write-Host "Status:" `
            $response.status

    } -ArgumentList `
        $userId,
        $phoneNumber,
        $amount
}