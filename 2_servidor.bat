@echo off
cd /d "%~dp0"
if "%~2"=="" (
  java -cp out hids.servidor.ServidorCentral localhost 1099
) else (
  java -cp out hids.servidor.ServidorCentral %*
)
pause
