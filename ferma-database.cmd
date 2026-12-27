@echo off
rem Ferma solo il PostgreSQL del progetto (porta 5433)
"C:\Program Files\PostgreSQL\18\bin\pg_ctl.exe" -D "%USERPROFILE%\springshop-db\data" -m fast stop
