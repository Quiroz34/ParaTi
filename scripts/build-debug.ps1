$ErrorActionPreference = "Stop"

$Root = Split-Path -Parent $PSScriptRoot
$ApkSource = Join-Path $Root "app/build/outputs/apk/debug/app-debug.apk"
$Dist = Join-Path $Root "dist"
$ApkTarget = Join-Path $Dist "ParaTi-debug.apk"

Push-Location $Root
try {
    .\gradlew.bat assembleDebug
    New-Item -ItemType Directory -Force -Path $Dist | Out-Null
    Copy-Item -LiteralPath $ApkSource -Destination $ApkTarget -Force
    Write-Host "APK generado en: $ApkTarget"
}
finally {
    Pop-Location
}
