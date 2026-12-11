@echo off
cd /d "%~dp0.."
echo ConnectX LAN server on TCP 5158 (Ctrl+C to stop)
java -jar target\connectx-1.0.0-shaded.jar server 5158 0.0.0.0
pause
