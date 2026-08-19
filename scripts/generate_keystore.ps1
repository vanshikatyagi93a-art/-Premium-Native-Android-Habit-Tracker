# Aura Habit Tracker - PowerShell Keystore Generator
param(
    [string]$KeystorePath = "$PSScriptRoot/../release.keystore",
    [string]$Alias = "aura_release_key",
    [string]$Password = "AuraSecretKey2026!"
)

Write-Host "=========================================================" -ForegroundColor Cyan
Write-Host "   Aura Habit Tracker - Release Keystore Generator (PS)  " -ForegroundColor Cyan
Write-Host "=========================================================" -ForegroundColor Cyan

$resolvedPath = [System.IO.Path]::GetFullPath($KeystorePath)
Write-Host "Generating Keystore at: $resolvedPath" -ForegroundColor Yellow

$dname = "CN=Aura Habit Tracker, OU=Mobile, O=Aura, L=San Francisco, ST=CA, C=US"
$keytoolArgs = @(
    "-genkeypair", "-v",
    "-keystore", $resolvedPath,
    "-alias", $Alias,
    "-keyalg", "RSA",
    "-keysize", "2048",
    "-validity", "10000",
    "-storepass", $Password,
    "-keypass", $Password,
    "-dname", $dname
)

try {
    & keytool @keytoolArgs
    if ($LASTEXITCODE -eq 0) {
        Write-Host "`n✔ Keystore generated successfully!" -ForegroundColor Green
        
        $propContent = @"
RELEASE_STORE_FILE=../release.keystore
RELEASE_STORE_PASSWORD=$Password
RELEASE_KEY_ALIAS=$Alias
RELEASE_KEY_PASSWORD=$Password
"@
        Set-Content -Path "$PSScriptRoot/../keystore.properties" -Value $propContent
        Write-Host "✔ Created keystore.properties configured with release credentials." -ForegroundColor Green
    } else {
        Write-Host "`n✖ Keytool failed. Please check if JDK is installed and keytool is in PATH." -ForegroundColor Red
    }
} catch {
    Write-Host "`n✖ Error invoking keytool: $_" -ForegroundColor Red
}
