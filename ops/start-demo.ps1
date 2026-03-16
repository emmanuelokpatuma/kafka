param(
  [switch]$SkipTests,
  [switch]$NoBrowser
)

$ErrorActionPreference = "Continue"

Write-Host "[1/5] Checking Docker engine..."
docker info 2>$null | Out-Null
if ($LASTEXITCODE -ne 0) {
  Write-Error "Docker engine is not running. Start Docker Desktop and re-run."
  exit 1
}

if (-not $SkipTests) {
  Write-Host "[2/5] Running tests (mvn test)..."
  mvn test
  if ($LASTEXITCODE -ne 0) {
    Write-Error "Tests failed. Fix tests before running demo."
    exit 1
  }
} else {
  Write-Host "[2/5] Skipping tests as requested."
}

Write-Host "[3/5] Starting containers (docker compose up -d --build)..."
docker compose up -d --build
if ($LASTEXITCODE -ne 0) {
  Write-Error "docker compose up failed."
  exit 1
}

Write-Host "[4/5] Waiting for payment-service to be ready (up to 30 s)..."
$maxWait = 30
$ready = $false
for ($i = 1; $i -le $maxWait; $i++) {
  try {
    $health = Invoke-RestMethod -Method Get -Uri "http://localhost:8000/health" -TimeoutSec 2
    if ($health.status -eq "ok") { $ready = $true; break }
  } catch {}
  Write-Host "  Waiting... ($i / $maxWait)"
  Start-Sleep -Seconds 1
}

if (-not $ready) {
  Write-Warning "payment-service not yet healthy - open http://localhost:8089 to monitor Kafka topics manually."
} else {
  Write-Host "[4/5] Sending one sample payment event..."
  $payload = @{
    userId = "script-demo-user"
    cart = @(
      @{ name = "Arc Runner Sneaker"; price = 129.9 },
      @{ name = "Orbit Sport Cap"; price = 29.5 }
    )
  } | ConvertTo-Json -Depth 5
  try {
    Invoke-RestMethod -Method Post -Uri "http://localhost:8000/payment-service" -ContentType "application/json" -Body $payload | Out-Null
    Write-Host "  Event sent! Watch the chain in Kafka UI."
  } catch {
    Write-Warning "Could not send demo event: $_"
  }
}

Write-Host ""
Write-Host "[5/5] Demo is live. Open these URLs in your browser:"
Write-Host "  Storefront UI  ->  http://localhost:3000"
Write-Host "  Operations UI  ->  http://localhost:8080"
Write-Host "  Kafka UI       ->  http://localhost:8089"
Write-Host "  Kibana         ->  http://localhost:5601"
Write-Host ""

if (-not $NoBrowser) {
  Write-Host "Opening browser tabs..."
  Start-Process "http://localhost:3000"
  Start-Process "http://localhost:8080"
  Start-Process "http://localhost:8089"
}
