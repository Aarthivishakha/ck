@echo off
setlocal EnableExtensions
cd /d "%~dp0.."

set "PYTHONHOME="
set "PYTHONPATH="

set "PY="
if exist "%CD%\.tools\python312\python.exe" set "PY=%CD%\.tools\python312\python.exe"
if not defined PY if exist "%CD%\.tools\python\python.exe" set "PY=%CD%\.tools\python\python.exe"

if not defined PY (
  where py >nul 2>&1 && (
    for /f "delims=" %%I in ('py -3 -c "import sys; print(sys.executable)" 2^>nul') do set "PY=%%I"
  )
)

if not defined PY (
  where python >nul 2>&1 && (
    for /f "delims=" %%I in ('where python') do (
      if not defined PY set "PY=%%I"
    )
  )
)

if not defined PY (
  echo ERROR: No working Python found.
  echo Run:  scripts\bootstrap_python.bat
  exit /b 1
)

"%PY%" -c "import encodings" >nul 2>&1
if errorlevel 1 (
  echo ERROR: Python at "%PY%" is broken ^(missing encodings^).
  echo Run:  scripts\bootstrap_python.bat
  exit /b 1
)

echo Using Python: %PY%
"%PY%" ck_metrics\compute_cyclomatic_metrics.py --root "%CD%" --require-100
if errorlevel 1 exit /b 1

echo.
echo ---- metric report summary ----
"%PY%" -c "import json; d=json.load(open(r'reports\ck_metrics.json',encoding='utf-8')); print('all_metrics_100=', d['all_metrics_100']); [print(f\"{m['score']:6.2f}  {m['metric']}\") for m in d['metrics']]"
exit /b 0
