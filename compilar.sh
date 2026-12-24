#!/bin/bash
set -e
cd "$(dirname "$0")"
OUT_DIR="./out"
mkdir -p "$OUT_DIR"

javac -encoding UTF-8 -d "$OUT_DIR" \
  ./src/hids/modelo/Incidente.java \
  ./src/hids/agente/IAgente.java \
  ./src/hids/remoto/IGestorCentral.java \
  ./src/hids/servidor/GestorLogs.java \
  ./src/hids/servidor/RegistroAgentesSeguro.java \
  ./src/hids/servidor/MotorDecisionHIDS.java \
  ./src/hids/servidor/GestorCentralImpl.java \
  ./src/hids/servidor/ServidorCentral.java \
  ./src/hids/agente/AgenteImpl.java \
  ./src/hids/agente/SensorLog.java \
  ./src/hids/agente/MainAgente.java

echo "Compilacion OK en $OUT_DIR"
