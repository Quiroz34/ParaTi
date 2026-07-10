$ErrorActionPreference = "Stop"

$Root = Split-Path -Parent $PSScriptRoot

Push-Location $Root
try {
    .\gradlew.bat clean
    Write-Host "Build limpiado."
}
finally {
    Pop-Location
}
