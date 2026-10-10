# Run unit and integration tests across all 4 microservices
$services = @("account-service", "driver-service", "ride-service", "fare-service")
$failed = 0

Write-Host "=====================================================" -ForegroundColor Cyan
Write-Host "  RideLink Microservices - Running Full Test Suite   " -ForegroundColor Cyan
Write-Host "=====================================================" -ForegroundColor Cyan

foreach ($service in $services) {
    Write-Host "`n--> Testing $service..." -ForegroundColor Yellow
    Push-Location $service
    try {
        $result = & .\mvnw.cmd test -DskipTests=false
        if ($LASTEXITCODE -eq 0) {
            Write-Host " [PASS] $service tests succeeded!" -ForegroundColor Green
        } else {
            Write-Host " [FAIL] $service tests failed!" -ForegroundColor Red
            $failed++
        }
    } finally {
        Pop-Location
    }
}

Write-Host "`n=====================================================" -ForegroundColor Cyan
if ($failed -eq 0) {
    Write-Host " ALL SERVICES PASSED TESTS SUCCESSFULLY! (0 failures)" -ForegroundColor Green
} else {
    Write-Host " $failed SERVICE(S) FAILED TESTS." -ForegroundColor Red
    exit 1
}
Write-Host "=====================================================" -ForegroundColor Cyan
