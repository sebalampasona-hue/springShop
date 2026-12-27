@echo off
rem Compila archivioProdotti, lo pubblica su Tomcat 10.1 e avvia il server.
rem Si ferma con Ctrl+C. Indirizzo: http://localhost:8081/archivioProdotti
setlocal
cd /d "%~dp0"
set "JAVA_HOME=C:\Program Files\Java\jdk-21"
set "JRE_HOME="
if not defined TOMCAT_DIR set "TOMCAT_DIR=%USERPROFILE%\tomcat-10.1"
set "CATALINA_HOME=%TOMCAT_DIR%"
set "CATALINA_BASE=%TOMCAT_DIR%"

if not exist "%TOMCAT_DIR%\bin\catalina.bat" (
    echo Tomcat non trovato in %TOMCAT_DIR%
    exit /b 1
)

if not exist "src\main\resources\config.properties" (
    echo Manca src\main\resources\config.properties
    echo Copia config.properties.example con quel nome e inserisci le password.
    exit /b 1
)

call .\mvnw.cmd -q clean package
if errorlevel 1 (
    echo Compilazione fallita: Tomcat non e' stato avviato.
    exit /b 1
)

if exist "%TOMCAT_DIR%\webapps\archivioProdotti" rmdir /s /q "%TOMCAT_DIR%\webapps\archivioProdotti"
copy /y "target\archivioProdotti.war" "%TOMCAT_DIR%\webapps\" >nul
if errorlevel 1 exit /b 1

call "%TOMCAT_DIR%\bin\catalina.bat" run
