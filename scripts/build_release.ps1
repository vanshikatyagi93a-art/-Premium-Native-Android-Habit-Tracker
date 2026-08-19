# Aura Habit Tracker - One-Click Build & Release Script
param(
    [string]$BuildType = "release"
)

Write-Host "=========================================================" -ForegroundColor Cyan
Write-Host "       Aura Habit Tracker - Automated Build Pipeline     " -ForegroundColor Cyan
Write-Host "=========================================================" -ForegroundColor Cyan

$rootDir = Split-Path -Parent $PSScriptRoot
Set-Location $rootDir

# Check keystore exists for release build
if ($BuildType -eq "release" -and -not (Test-Path "$rootDir/release.keystore")) {
    Write-Host "Release keystore not found. Generating default release keystore..." -ForegroundColor Yellow
    & "$rootDir/scripts/generate_keystore.ps1"
}

Write-Host "`nBuilding $BuildType APK via Gradle..." -ForegroundColor Cyan

if ($BuildType -eq "release") {
    .\gradlew.bat assembleRelease --stacktrace
    $apkPath = "$rootDir/app/build/outputs/apk/release/app-release.apk"
} else {
    .\gradlew.bat assembleDebug --stacktrace
    $apkPath = "$rootDir/app/build/outputs/apk/debug/app-debug.apk"
}

if (Test-Path $apkPath) {
    Write-Host "`n✔ BUILD SUCCESSFUL!" -ForegroundColor Green
    Write-Host "APK Location: $apkPath" -ForegroundColor Green
} else {
    Write-Host "`nBuild finished. Check app/build/outputs/apk/ for artifacts." -ForegroundColor Yellow
}
