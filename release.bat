@echo off
setlocal enabledelayedexpansion

echo ========================================
echo  Gloam Client - Release Helper
echo ========================================
echo This script tags and pushes a release.
echo CI will build the jar and create the GitHub Release automatically.
echo ========================================

set "GLOAM_DIR=%~dp0"

if not exist "%GLOAM_DIR%\build.gradle" (
    echo ERROR: Run this from the gloam-client folder
    pause
    exit /b 1
)

cd /d "%GLOAM_DIR%"

REM Check git status
echo.
echo [1/4] Checking git status...
git status --porcelain > nul 2>&1
if errorlevel 1 (
    echo ERROR: Not a git repository or git not found
    pause
    exit /b 1
)

REM Commit any changes
git diff --quiet --ignore-submodules HEAD 2>nul
if errorlevel 1 (
    echo Committing changes...
    git add -A
    git commit -m "release prep" > nul 2>&1
)

REM Version input
echo.
echo [2/4] Version
set /p VERSION="Enter version (e.g. 1.0.1), blank = next patch: "
if "!VERSION!"=="" (
    for /f "delims=" %%V in ('powershell -NoProfile -Command "$v=(Select-String -Path gradle.properties -Pattern '^version=').Line.Split('=')[1]; $last=(git tag --list 'v1.0.*' ^| ForEach-Object { [int]($_ -replace '^v1\.0\.','') } ^| Measure-Object -Maximum).Maximum; if(-not $last){$last=[int]($v.Split('.')[2])}; '1.0.' + ($last+1)"') do set "VERSION=%%V"
)
echo Using version: !VERSION!

REM What's new
echo.
echo [3/4] Release notes
set /p WHATSNEW="What's new? (enter to skip): "

REM Tag
echo.
echo [4/4] Tagging v%VERSION%...
git add -A
if not "!WHATSNEW!"=="" (
    git commit -m "release: v%VERSION%" -m "!WHATSNEW!" > nul 2>&1
    git tag -a "v%VERSION%" -m "!WHATSNEW!"
) else (
    git commit -m "release: v%VERSION%" > nul 2>&1
    git tag "v%VERSION%"
)

REM Push
echo.
echo Pushing tag and commits to GitHub...
git push origin main
if errorlevel 1 (
    echo ERROR: Push failed
    pause
    exit /b 1
)
git push origin "v%VERSION%"
if errorlevel 1 (
    echo ERROR: Tag push failed
    pause
    exit /b 1
)

echo.
echo Done! Tag v%VERSION% pushed.
echo CI will now build the jar and create the GitHub Release.
echo Check: https://github.com/pepsinon/Gloam-Client/actions
pause
