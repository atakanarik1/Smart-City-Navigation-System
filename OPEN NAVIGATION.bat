@echo off
setlocal
cd /d "%~dp0"
where javac >nul 2>nul
if errorlevel 1 (
  echo Java JDK 17 or later is required. Please install a JDK and try again.
  pause
  exit /b 1
)
if not exist out mkdir out
javac --release 17 -encoding UTF-8 -cp "lib\algs4.jar" -d out src\city\*.java
if errorlevel 1 (
  echo Compilation failed. See the message above.
  pause
  exit /b 1
)
start "" javaw -cp "out;lib\algs4.jar" city.CityViewer
exit /b 0
