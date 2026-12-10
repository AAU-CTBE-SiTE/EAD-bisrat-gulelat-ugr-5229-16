. "$PSScriptRoot\common.ps1"

if (-not (Select-String config-repo\database.yml -Pattern '{cipher}' -SimpleMatch -Quiet)) {
    .\set-db-password.ps1
}
.\stop-all.ps1
# Fresh clone of the config repository on every start
Remove-Item "$env:TEMP\lab10-config-repo" -Recurse -Force -ErrorAction SilentlyContinue

$ollama = "$env:LOCALAPPDATA\Programs\Ollama\ollama.exe"
if (-not (Test-Path $ollama)) { $ollama = "ollama" }
try { Invoke-RestMethod http://localhost:11434 -TimeoutSec 3 | Out-Null }
catch {
    Start-Process $ollama -ArgumentList serve -WindowStyle Hidden
    Wait-Url http://localhost:11434 ollama
}
$model = (Select-String config-repo\ai-service.yml -Pattern 'model:\s*(\S+)').Matches[0].Groups[1].Value
if (-not ((Invoke-RestMethod http://localhost:11434/api/tags).models.name -contains $model)) {
    & $ollama pull $model
}

Write-Host "Building..."
Build-Project

Write-Host "Starting config server and Eureka..."
Start-Service10 config-server
Wait-Url http://localhost:8888/api-gateway/default config-server
Start-Service10 eureka-server
Wait-Url http://localhost:8761 eureka-server

Write-Host "Starting services..."
"customer-service", "product-service", "order-service", "ai-service", "api-gateway" |
    ForEach-Object { Start-Service10 $_ }

# The gateway can route to a service only after Eureka has listed it
Wait-Url http://localhost:8080/api/customers customer-service
Wait-Url http://localhost:8080/api/products product-service
Wait-Url http://localhost:8080/api/orders order-service
Wait-Url "http://localhost:8080/api/ai/ask?question=customer%200" ai-service
Write-Host "Ready. Gateway: http://localhost:8080   Eureka: http://localhost:8761"
