@echo off
setlocal enabledelayedexpansion

REM ============================================================================
REM Gloam Client - Release Script
REM ============================================================================

echo -----------------------------------------
echo  Gloam Client Release Helper
echo -----------------------------------------

REM Check if we're in the right directory
if not exist "build.gradle.kts" (
    echo ERROR: Run this from the gloam-client folder (where build.gradle.kts is)
    pause
    exit /b 1
)

REM Check git status
echo.
echo [1/6] Checking git status...
git status --porcelain > nul 2>&1
if errorlevel 1 (
    echo ERROR: Not a git repository or git not found
    pause
    exit /b 1
)

REM Get current branch
for /f "tokens=*" %%a in ('git branch --show-current') do set "BRANCH=%%a"
echo Current branch: %BRANCH%

REM Check for uncommitted changes
git diff --quiet --ignore-submodules HEAD 2>nul
if errorlevel 1 (
    echo WARNING: You have uncommitted changes.
    set /p COMMIT_CHANGES="Commit them now? (y/n): "
    if /i "!COMMIT_CHANGES!"=="y" (
        git add -A
        set /p COMMIT_MSG="Commit message: "
        if "!COMMIT_MSG!"=="" set "COMMIT_MSG=Release prep"
        git commit -m "!COMMIT_MSG!"
    )
)

REM Version input
echo.
echo [2/6] Version
set /p VERSION="Enter version (e.g. 26.3.1) or leave blank for auto: "
if "!VERSION!"=="" (
    for /f "tokens=*" %%a in ('date /t') do set "DATESTR=%%a"
    set "VERSION=26.3.%RANDOM%"
    echo Using auto version: !VERSION!
)

REM Build
echo.
echo [3/6] Building with Gradle...
gradlew build -x test --console=plain -Dorg.gradle.jvmargs=-Xmx6G
if errorlevel 1 (
    echo ERROR: Build failed
    pause
    exit /b 1
)

REM Check if jar was built
if not exist "build\libs\gloam-*.jar" (
    echo ERROR: No jar found in build/libs/
    pause
    exit /b 1
)

REM Commit and tag
echo.
echo [4/6] Committing release...
git add -A
git commit -m "release: v!VERSION!" > nul 2>&1
git tag "v!VERSION!"
echo Tagged v!VERSION!

REM Push
echo.
echo [5/6] Pushing to GitHub...
git push origin %BRANCH%
if errorlevel 1 (
    echo ERROR: Push failed
    pause
    exit /b 1
)
git push origin "v!VERSION!"
echo Pushed tag v!VERSION!

REM Done
echo.
echo [6/6] Complete!
echo -----------------------------------------
echo  Gloam v!VERSION! released successfully
echo  Jar: build\libs\gloam-*.jar
echo  Tag: v!VERSION!
echo -----------------------------------------
pause
