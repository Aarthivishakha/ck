@echo off
setlocal EnableExtensions
cd /d "%~dp0.."

set "TOOLS=%CD%\.tools"
set "PYDIR=%TOOLS%\python312"
set "PYEXE=%PYDIR%\python.exe"

if exist "%PYEXE%" (
  "%PYEXE%" -c "import encodings" >nul 2>&1
  if not errorlevel 1 (
    echo Python already ready: %PYEXE%
    exit /b 0
  )
)

where curl >nul 2>&1
if errorlevel 1 (
  echo ERROR: curl.exe is required to download portable Python.
  exit /b 1
)

set "VER=3.12.8"
set "ZIP=%TOOLS%\python-embed-%VER%-amd64.zip"
set "URL=https://www.python.org/ftp/python/%VER%/python-%VER%-embed-amd64.zip"

mkdir "%TOOLS%" >nul 2>&1
echo Downloading portable CPython %VER% ...
curl.exe -L --fail --retry 3 -o "%ZIP%" "%URL%"
if errorlevel 1 (
  echo ERROR: download failed
  exit /b 1
)

if exist "%PYDIR%" rmdir /s /q "%PYDIR%"
mkdir "%PYDIR%"
tar -xf "%ZIP%" -C "%PYDIR%"
if errorlevel 1 (
  powershell -NoProfile -Command "Expand-Archive -LiteralPath '%ZIP%' -DestinationPath '%PYDIR%' -Force"
)

for %%F in ("%PYDIR%\python*._pth") do (
  powershell -NoProfile -Command "(Get-Content -LiteralPath '%%~F') -replace '#import site','import site' | Set-Content -LiteralPath '%%~F'"
)

"%PYEXE%" -c "import encodings,sys; print('bootstrapped', sys.version)"
if errorlevel 1 (
  echo ERROR: portable Python failed to start
  exit /b 1
)

echo Ready: %PYEXE%
exit /b 0
