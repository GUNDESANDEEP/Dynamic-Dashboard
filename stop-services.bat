@echo off
echo ========================================================
echo   Stopping Dashboard Builder Services...
echo ========================================================

echo Stopping Backend and Frontend processes...
taskkill /F /FI "WINDOWTITLE eq Dashboard-Backend*" >nul 2>&1
taskkill /F /FI "WINDOWTITLE eq Dashboard-Frontend*" >nul 2>&1

echo Services stopped.
pause
