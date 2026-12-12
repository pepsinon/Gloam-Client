@echo off
setlocal enabledelayedexpansion

echo ========================================
echo  Gloam Client - Local Build
echo ========================================

REM Check we're in the right folder
if not exist "build.gradle.kts" (
    echo ERROR: Run this from the gloam-client folder
    pause
    exit /b 1
)

echo.
echo [1/2] Building Gloam Client...
gradlew build -x test --console=plain -Dorg.gradle.jvmargs=-Xmx6G

if errorlevel 1 (
    echo.
    echo ERROR: Build failed
    pause
    exit /b 1
)

REM Find the built jar
for %%f in (build\libs\gloam-*.jar) do set "JAR=%%f"

if exist "%JAR%" (
    echo.
    echo ========================================
    echo  Build successful!
    echo  Jar: %JAR%
    echo ========================================
) else (
    echo.
    echo WARNING: Build ran but no jar found in build\libs\
)

pause
