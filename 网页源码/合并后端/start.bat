@echo off
cd /d %~dp0
set ADMIN_PASSWORD=12345678
set PORT=8080
node server.js
pause
