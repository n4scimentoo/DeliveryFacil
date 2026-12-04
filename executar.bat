@echo off
cd /d "%~dp0"
if not exist bin mkdir bin
dir /s /b src\*.java > fontes.txt
javac -encoding UTF-8 -d bin @fontes.txt
if errorlevel 1 (
  del fontes.txt
  pause
  exit /b 1
)
del fontes.txt
chcp 65001 >nul
java -Dfile.encoding=UTF-8 -cp bin deliveryfacil.app.Main
pause
