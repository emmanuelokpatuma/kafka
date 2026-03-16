param(
  [int]$Count = 20,
  [string]$BaseUrl = "http://localhost:8081/api/webhooks/payments"
)

$statuses = @("SUCCEEDED", "SUCCEEDED", "SUCCEEDED", "FAILED")

for ($i = 1; $i -le $Count; $i++) {
  $orderNumber = 10000 + $i
  $status = $statuses[(Get-Random -Minimum 0 -Maximum $statuses.Length)]
  $providerEventId = "evt_demo_$orderNumber"

  $payload = @{
    provider = "STRIPE"
    providerEventId = $providerEventId
    transactionId = "txn_$orderNumber"
    orderId = "order-$orderNumber"
    status = $status
    currency = "USD"
    amount = 1499
    eventTimestamp = [DateTime]::UtcNow.ToString("o")
  } | ConvertTo-Json

  try {
    Invoke-RestMethod -Method Post -Uri $BaseUrl -ContentType "application/json" -Body $payload | Out-Null
    Write-Host "Sent $providerEventId"
  } catch {
    Write-Host "Failed to send $providerEventId : $($_.Exception.Message)"
  }

  Start-Sleep -Milliseconds 150
}
