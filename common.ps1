$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot

$jdk17 = Get-ChildItem "C:\Program Files\Eclipse Adoptium\jdk-17*" -ErrorAction SilentlyContinue | Select-Object -First 1
if ($jdk17) { $env:JAVA_HOME = $jdk17.FullName }
$java = if ($env:JAVA_HOME) { "$env:JAVA_HOME\bin\java.exe" } else { "java" }

function Build-Project {
    .\mvnw.cmd -q -DskipTests package
    if ($LASTEXITCODE -ne 0) { throw "Build failed" }
}

function Start-Service10($name) {
    New-Item -ItemType Directory -Force logs | Out-Null
    $process = Start-Process $java -ArgumentList "-Xmx200m", "-jar", "$name\target\$name.jar" `
        -WorkingDirectory $PSScriptRoot -WindowStyle Hidden -PassThru `
        -RedirectStandardOutput "logs\$name.log" -RedirectStandardError "logs\$name.err.log"
    Add-Content logs\pids.txt $process.Id
}

function Wait-Url($url, $name) {
    foreach ($i in 1..90) {
        try { Invoke-RestMethod $url -TimeoutSec 5 | Out-Null; return } catch { Start-Sleep 2 }
    }
    throw "$name did not start. See logs\$name.log"
}
