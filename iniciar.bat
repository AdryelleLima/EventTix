@echo off
setlocal enabledelayedexpansion
cd /d "%~dp0"
set "CP=EventTix Codigo\recursos\tomcat\*;EventTix Codigo\recursos\libs\*;EventTix Codigo\db\*"
if exist out rmdir /s /q out
mkdir out
for /r "EventTix Codigo" %%f in (*.java) do (
  set "p=%%f"
  set "p=!p:\=/!"
  echo "!p!">>out\fontes.txt
)
javac -encoding UTF-8 -d out -cp "%CP%" @out\fontes.txt || exit /b 1
java -cp "out;%CP%" servidor.ServidorEventTix
