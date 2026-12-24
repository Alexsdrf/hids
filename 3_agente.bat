@echo off
cd /d "%~dp0"
if "%~1"=="" (
  java -cp out hids.agente.MainAgente
) else (
  java -cp out hids.agente.MainAgente %*
)
pause
