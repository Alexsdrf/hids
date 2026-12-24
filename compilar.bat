@echo off
set OUT=%~dp0out
if not exist "%OUT%" mkdir "%OUT%"
cd /d "%~dp0"

javac -encoding UTF-8 -d "%OUT%" "%~dp0src\hids\modelo\Incidente.java" "%~dp0src\hids\agente\IAgente.java" "%~dp0src\hids\remoto\IGestorCentral.java" "%~dp0src\hids\servidor\GestorLogs.java" "%~dp0src\hids\servidor\RegistroAgentesSeguro.java" "%~dp0src\hids\servidor\MotorDecisionHIDS.java" "%~dp0src\hids\servidor\GestorCentralImpl.java" "%~dp0src\hids\servidor\ServidorCentral.java" "%~dp0src\hids\agente\AgenteImpl.java" "%~dp0src\hids\agente\SensorLog.java" "%~dp0src\hids\agente\MainAgente.java"

if errorlevel 1 exit /b 1
echo Compilacion OK en %OUT%
