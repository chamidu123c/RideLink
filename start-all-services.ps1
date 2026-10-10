# PowerShell script to start all 4 RideLink microservices in separate windows

Write-Host "Starting RideLink Microservices Architecture..." -ForegroundColor Cyan

# 1. Account Service on port 8081
Write-Host "Launching Account Service (Port 8081)..." -ForegroundColor Yellow
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$PSScriptRoot\account-service'; .\mvnw.cmd spring-boot:run"

Start-Sleep -Seconds 3

# 2. Driver & Vehicle Service on port 8082
Write-Host "Launching Driver & Vehicle Service (Port 8082)..." -ForegroundColor Yellow
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$PSScriptRoot\driver-service'; .\mvnw.cmd spring-boot:run"

Start-Sleep -Seconds 3

# 3. Fare & Payment Service on port 8084
Write-Host "Launching Fare & Payment Service (Port 8084)..." -ForegroundColor Yellow
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$PSScriptRoot\fare-service'; .\mvnw.cmd spring-boot:run"

Start-Sleep -Seconds 3

# 4. Ride Management Service on port 8083
Write-Host "Launching Ride Management Service (Port 8083)..." -ForegroundColor Yellow
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$PSScriptRoot\ride-service'; .\mvnw.cmd spring-boot:run"

Write-Host "`nAll 4 services initiated!" -ForegroundColor Green
Write-Host "Swagger UI Dashboards:" -ForegroundColor White
Write-Host "  - Account Service:  http://localhost:8081/swagger-ui.html" -ForegroundColor Cyan
Write-Host "  - Driver Service:   http://localhost:8082/swagger-ui.html" -ForegroundColor Cyan
Write-Host "  - Ride Service:     http://localhost:8083/swagger-ui.html" -ForegroundColor Cyan
Write-Host "  - Fare Service:     http://localhost:8084/swagger-ui.html" -ForegroundColor Cyan
