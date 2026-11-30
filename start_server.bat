@echo off
title TradeVani AI Backend Server
echo Starting TradeVani AI backend server on http://localhost:8000 ...
cd /d "%~dp0"
set PYTHONPATH=backend
"%~dp0android\app\src\main\..\..\..\..\AppData\Local\Android\Sdk\platform-tools\adb.exe" reverse tcp:8000 tcp:8000 2>nul
"%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe" reverse tcp:8000 tcp:8000 2>nul
"%~dp0backend\.venv\Scripts\python.exe" -m uvicorn app.main:create_app --factory --host 0.0.0.0 --port 8000 --reload
pause
