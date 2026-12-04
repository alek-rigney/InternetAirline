@echo off
setlocal
set "CATALINA_HOME=C:\apache-tomcat-11.0.29"

if not exist "%CATALINA_HOME%\bin\shutdown.bat" (
    echo [ERROR] Tomcat not found at %CATALINA_HOME%
    pause
    exit /b 1
)

echo Stopping Apache Tomcat...
call "%CATALINA_HOME%\bin\shutdown.bat"
echo Tomcat shutdown signal sent.
pause
