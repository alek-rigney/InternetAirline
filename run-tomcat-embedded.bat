@echo off
set "DB_MODE=embedded"
echo ========================================================
echo  Launching in Embedded Database Mode
echo  (Zero-Configuration, no MySQL required)
echo ========================================================
echo.
call "%~dp0run-tomcat.bat"
