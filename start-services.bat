@echo off
echo ========================================================
echo   Starting Dynamic Data Dashboard Builder Platform
echo   (Supabase PostgreSQL + Spring Boot + React Vite)
echo ========================================================

set SCRIPT_DIR=%~dp0

echo [1/2] Starting Spring Boot Backend (Port 8085) connected to Supabase...
cd /d "%SCRIPT_DIR%backend"
start "Dashboard-Backend" cmd /c ".\mvnw.cmd spring-boot:run"
timeout /t 5 /nobreak >nul

echo [2/2] Starting React Frontend (Port 5173)...
cd /d "%SCRIPT_DIR%frontend"
start "Dashboard-Frontend" cmd /c "npm run dev -- --host"

echo ========================================================
echo   All services launched!
echo   Database: Supabase PostgreSQL (ap-south-1)
echo   Frontend: http://localhost:5173
echo   Backend:  http://localhost:8085
echo   Swagger:  http://localhost:8085/swagger-ui.html
echo ========================================================
pause
