@echo off
setlocal

set "DEVICE=%~1"
if "%DEVICE%"=="" set "DEVICE=emulator-5554"

set "ADB=%LOCALAPPDATA%\Android\sdk\platform-tools\adb.exe"
if not exist "%ADB%" set "ADB=adb"

echo Preparing Android emulator %DEVICE%...
"%ADB%" -s "%DEVICE%" wait-for-device || exit /b 1

rem Wake the emulator and dismiss the lock screen before Flutter tries to attach.
"%ADB%" -s "%DEVICE%" shell input keyevent 224 >nul 2>nul
"%ADB%" -s "%DEVICE%" shell wm dismiss-keyguard >nul 2>nul
"%ADB%" -s "%DEVICE%" shell input keyevent 82 >nul 2>nul

rem Keep the display awake while plugged in so the debugger does not lose focus.
"%ADB%" -s "%DEVICE%" shell settings put global stay_on_while_plugged_in 7 >nul 2>nul
"%ADB%" -s "%DEVICE%" shell svc power stayon true >nul 2>nul

echo Emulator %DEVICE% is awake and unlocked.
exit /b 0
