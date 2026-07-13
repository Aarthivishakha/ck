@echo off
setlocal
cd /d "%~dp0"
call scripts\bootstrap_python.bat
if errorlevel 1 exit /b 1
call scripts\run_ck_metrics.bat
exit /b %ERRORLEVEL%
