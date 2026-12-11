@echo off
cd /d "%~dp0.."
set /p SERVER_IP=Enter the host computer Wi-Fi IPv4 address:
if "%SERVER_IP%"=="" exit /b 1
echo Connecting to ConnectX at %SERVER_IP%:5158
java -jar target\connectx-1.0.0-shaded.jar %SERVER_IP% 5158
pause
