@echo off
echo ========================================================
echo   Stopping Dashboard Builder Services...
echo ========================================================

set SCRIPT_DIR=%~dp0
set PG_DIR=%SCRIPT_DIR%pgsql

echo Stopping PostgreSQL...
"%PG_DIR%\bin\pg_ctl.exe" -D "%PG_DIR%\data" stop >nul 2>&1

echo Stopping Backend and Frontend processes...
taskkill /F /IM "postgres.exe" >nul 2>&1
taskkill /F /FI "WINDOWTITLE eq Dashboard-Backend*" >nul 2>&1
taskkill /F /FI "WINDOWTITLE eq Dashboard-Frontend*" >nul 2>&1

echo Services stopped.
pause

