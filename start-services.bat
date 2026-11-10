@echo off
echo ========================================================
echo   Starting Dynamic Data Dashboard Builder Platform
echo   (PostgreSQL 16 + Spring Boot + React Vite)
echo ========================================================

set SCRIPT_DIR=%~dp0
set PG_DIR=%SCRIPT_DIR%pgsql

echo [1/3] Starting PostgreSQL 16 server...
start /B "" "%PG_DIR%\bin\postgres.exe" -D "%PG_DIR%\data"
timeout /t 3 /nobreak >nul

echo [2/3] Starting Spring Boot Backend (Port 8085)...
cd "%SCRIPT_DIR%backend"
start "Dashboard-Backend" cmd /c ".\mvnw.cmd spring-boot:run"
timeout /t 5 /nobreak >nul

echo [3/3] Starting React Frontend (Port 5173)...
cd "%SCRIPT_DIR%frontend"
start "Dashboard-Frontend" cmd /c "npm run dev -- --host"

echo ========================================================
echo   All services launched!
echo   Frontend: http://localhost:5173
echo   Backend:  http://localhost:8085
echo   Swagger:  http://localhost:8085/swagger-ui.html
echo ========================================================
pause

