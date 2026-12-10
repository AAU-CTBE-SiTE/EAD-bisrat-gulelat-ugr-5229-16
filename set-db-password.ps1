# Encrypts your MySQL password, stores it in config-repo\database.yml and commits it.
param([string]$Username = "root", [securestring]$Password)

. "$PSScriptRoot\common.ps1"
.\stop-all.ps1

$secrets = "config-server\secrets.yml"
if (-not (Test-Path $secrets)) {
    $bytes = New-Object byte[] 32
    [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($bytes)
    $key = -join ($bytes | ForEach-Object { $_.ToString("x2") })
    Set-Content $secrets "encrypt:`n  key: $key" -Encoding ascii
}

if (-not $Password) { $Password = Read-Host "MySQL password for $Username" -AsSecureString }
$plain = (New-Object Net.NetworkCredential("", $Password)).Password
if (-not $plain) { throw "The password cannot be empty" }

if (-not (Test-Path config-server\target\config-server.jar)) { Build-Project }
Start-Service10 config-server
try {
    Wait-Url http://localhost:8888/encrypt/status config-server
    $cipher = Invoke-RestMethod -Method Post http://localhost:8888/encrypt `
        -ContentType "text/plain; charset=utf-8" -Body ([Text.Encoding]::UTF8.GetBytes($plain))
} finally {
    .\stop-all.ps1
}

$yml = @"
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/lab10db?createDatabaseIfNotExist=true
    username: $Username
    password: '{cipher}$cipher'
    hikari:
      maximum-pool-size: 3

"@
[IO.File]::WriteAllText("$PSScriptRoot\config-repo\database.yml", ($yml -replace "`r`n", "`n"))

git commit -q -m "Store encrypted database password" -- config-repo/database.yml
Write-Host "Saved and committed. Now run .\run-all.ps1"
