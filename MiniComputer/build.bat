@echo off
setlocal
cd /d "%~dp0"
if exist out rmdir /s /q out
mkdir out
dir /s /b src\*.java > sources.txt
javac -d out @sources.txt
set STATUS=%ERRORLEVEL%
del sources.txt
if not "%STATUS%"=="0" (
  echo Build failed.
  exit /b %STATUS%
)
echo Build OK - classes written to .\out
