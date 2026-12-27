@echo off
REM Avvio rapido con doppio click su Windows - Wedding Planner Studio
cd /d "%~dp0\.."

echo ==========================================
echo   Wedding Planner Studio - Avvio App...
echo ==========================================
call gradlew.bat run
if %ERRORLEVEL% neq 0 (
    echo.
    echo Errore durante l'avvio. Verifica che MySQL sia attivo su localhost:3306.
    pause
)
