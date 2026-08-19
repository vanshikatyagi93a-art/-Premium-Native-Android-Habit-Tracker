@echo off
echo =========================================================
echo   Aura Habit Tracker - Release Keystore Generator
echo =========================================================
echo.

set KEYSTORE_FILE=..\release.keystore
set KEY_ALIAS=aura_release_key
set KEY_PASS=AuraSecretKey2026!
set STORE_PASS=AuraSecretKey2026!

echo Generating keystore at %KEYSTORE_FILE%...
keytool -genkeypair -v ^
  -keystore %KEYSTORE_FILE% ^
  -alias %KEY_ALIAS% ^
  -keyalg RSA ^
  -keysize 2048 ^
  -validity 10000 ^
  -storepass %STORE_PASS% ^
  -keypass %KEY_PASS% ^
  -dname "CN=Aura Habit Tracker, OU=Mobile, O=Aura, L=San Francisco, ST=CA, C=US"

if %ERRORLEVEL% equ 0 (
    echo.
    echo Keystore successfully generated: release.keystore
    echo Store Password: %STORE_PASS%
    echo Key Alias: %KEY_ALIAS%
    echo Key Password: %KEY_PASS%
    echo.
    echo Creating keystore.properties file...
    (
        echo RELEASE_STORE_FILE=../release.keystore
        echo RELEASE_STORE_PASSWORD=%STORE_PASS%
        echo RELEASE_KEY_ALIAS=%KEY_ALIAS%
        echo RELEASE_KEY_PASSWORD=%KEY_PASS%
    ) > ..\keystore.properties
    echo keystore.properties configured successfully!
) else (
    echo.
    echo Failed to generate keystore. Make sure Java JDK keytool is in your PATH.
)
pause
