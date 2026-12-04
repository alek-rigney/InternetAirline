@echo off
setlocal
set "CATALINA_HOME=C:\apache-tomcat-11.0.29"

if not exist "%CATALINA_HOME%\bin\startup.bat" (
    echo [ERROR] Tomcat not found at %CATALINA_HOME%
    pause
    exit /b 1
)

echo =====================================================
echo  Deploying and Launching The Internet Airline
echo =====================================================

echo.
echo [1/3] Packaging WAR with Maven...
call .\mvnw.cmd package -DskipTests
if %ERRORLEVEL% neq 0 (
    echo [ERROR] Maven build failed.
    pause
    exit /b %ERRORLEVEL%
)

echo.
echo [2/3] Preparing Tomcat deployment...
call "%CATALINA_HOME%\bin\shutdown.bat" 2>nul
timeout /t 2 /nobreak >nul

if exist "%CATALINA_HOME%\webapps\internet-airline" (
    rmdir /s /q "%CATALINA_HOME%\webapps\internet-airline" 2>nul
)
copy /y "target\internet-airline.war" "%CATALINA_HOME%\webapps\internet-airline.war" >nul
if %ERRORLEVEL% neq 0 (
    echo [ERROR] Failed to copy WAR file to Tomcat webapps. Please close any running Tomcat window and retry.
    pause
    exit /b %ERRORLEVEL%
)

echo.
echo [3/3] Starting Tomcat...
call "%CATALINA_HOME%\bin\startup.bat"

echo.
echo =====================================================
echo  Tomcat has been launched in a separate window!
echo.
echo  Website URL: http://localhost:8080/internet-airline/
echo =====================================================
echo.
pause
