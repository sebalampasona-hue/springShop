@echo off
rem Avvia il PostgreSQL del progetto (porta 5433). Si ferma con ferma-database.cmd
setlocal
set "PGBIN=C:\Program Files\PostgreSQL\18\bin"
set "DB=%USERPROFILE%\springshop-db"

"%PGBIN%\pg_isready.exe" -q -h localhost -p 5433
if not errorlevel 1 (
    echo Il database e' gia' avviato.
    exit /b 0
)
rem Finestra separata: cosi' Ctrl+C su Tomcat non spegne anche il database
start "SpringShop database" /min "%PGBIN%\pg_ctl.exe" -D "%DB%\data" -l "%DB%\postgres.log" -w start

for /l %%i in (1,1,20) do (
    "%PGBIN%\pg_isready.exe" -q -h localhost -p 5433 && goto pronto
    ping -n 2 127.0.0.1 >nul
)
echo Il database non e' partito. Guarda %DB%\postgres.log
exit /b 1

:pronto
echo Database avviato sulla porta 5433.
